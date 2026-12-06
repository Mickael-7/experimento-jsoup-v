"""Verifica cada resposta: extração, integração, ramo próprio, compilação, testes, métricas e classificação.

Uso: python 05_verificar.py [n_workers]

Para cada dados/respostas/<modelo>/<alvo>/<prompt>_r<k>.json grava:
  dados/logs/integracao/<...>/<prompt>_r<k>.{codigo.java,integracao.tsv,java}
  dados/logs/solucoes/<...>/<prompt>_r<k>.log.gz          saída completa do Maven (compilação e testes)
  dados/metricas/<...>/<prompt>_r<k>.json                 métricas antes e depois (método e classe)
  dados/classificacao/automatica/<...>/<prompt>_r<k>.json classificação automática

Regras de classificação (fixadas antes da execução):
  insegura/integracao  resposta truncada (stop_type=limit), sem código, sintaxe inválida,
                       método-alvo ausente ou assinatura alterada
  insegura/compilacao  falha de compilação ou do animal-sniffer (API posterior ao Java 8)
  insegura/testes      qualquer falha ou erro na suíte (excluídos os testes instáveis da linha de base),
                       inclusive a suíte que não termina em 30 minutos (detalhe tempo_esgotado)
  sem_efeito           compila e passa, mas não reduz nenhuma métrica em alerta, ou os métodos criados
                       recebem novo alerta de método
  bem_sucedida         compila e passa, reduz ao menos uma métrica em alerta do método original e
                       nenhum método criado recebe alerta de método
  A inspeção manual (06) pode depois reclassificar uma solução aprovada como insegura/inspecao.
  Soluções que reduzem uma métrica e aumentam outra recebem a marca 'misto'; as que aumentam a soma
  das métricas da classe recebem 'piora_classe'. As marcas não mudam a classe, mas são relatadas.
"""
import csv
import glob
import gzip
import json
import os
import queue
import re
import shutil
import signal
import subprocess
import sys
import tempfile
import threading
from concurrent.futures import ThreadPoolExecutor

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ambiente as A

RAIZ = A.RAIZ
FERR = A.FERR
JSOUP = A.JSOUP
MVN = A.MVN
PMD = A.PMD
REFATOOL = A.REFATOOL
CONFIG = A.CONFIG
DADOS = A.DADOS
# Pasta (relativa a dados/) com o testes_instaveis.txt da linha de base da máquina que verifica.
LINHA_DE_BASE = os.environ.get("LINHA_DE_BASE", os.path.join("logs", "linha_de_base"))
TEMPO_MAX_MVN = 1800
BASE = "b85c4ab23020632871216a3be9925e99bdead540"
# Identidade fixa para os commits das soluções (a máquina pode não ter user.name/user.email).
GIT_ID = ["-c", "user.name=experimento", "-c", "user.email=experimento@localhost"]
LIMIARES = {"cc": 10, "cog": 15, "ncss": 60}
REGRA_COL = {"CyclomaticComplexity": "cc", "CognitiveComplexity": "cog", "NcssCount": "ncss"}


def run(cmd, cwd=None, timeout=None):
    return subprocess.run(cmd, cwd=cwd, capture_output=True, text=True, encoding="utf-8", errors="replace",
                          timeout=timeout)


def git(args, wt):
    p = run(["git"] + args, cwd=wt)
    if p.returncode != 0:
        raise RuntimeError(f"git {' '.join(args)} falhou em {wt}: {p.stderr.strip()[-500:]}")
    return p


def run_mvn(args, cwd, timeout):
    """Executa o Maven; no tempo-limite encerra a árvore inteira (Maven e JVMs de teste bifurcadas).
    Devolve (log, esgotou_tempo)."""
    if A.WINDOWS:
        proc = subprocess.Popen([MVN] + args, cwd=cwd, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
    else:
        proc = subprocess.Popen([MVN] + args, cwd=cwd, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                                start_new_session=True)
    try:
        out, _ = proc.communicate(timeout=timeout)
        esgotou = False
    except subprocess.TimeoutExpired:
        if A.WINDOWS:
            subprocess.run(["taskkill", "/T", "/F", "/PID", str(proc.pid)], capture_output=True)
        else:
            os.killpg(proc.pid, signal.SIGKILL)
        out, _ = proc.communicate()
        esgotou = True
    return out.decode("utf-8", errors="replace"), esgotou


def gravar_json(caminho, obj):
    tmp = caminho + ".tmp"
    with open(tmp, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=1)
    os.replace(tmp, caminho)


# ------------------------------------------------------------------ extração

FENCE = re.compile(r"```[ \t]*([A-Za-z0-9_+-]*)[^\n]*\n(.*?)(?:```|\Z)", re.S)


def extrair(texto):
    """Retorna (codigo, modo). Remove o bloco <think> do Qwen3 e as marcações Markdown."""
    t = re.sub(r"<think>.*?</think>", "", texto or "", flags=re.S).strip()
    blocos = [(lang.lower(), corpo) for lang, corpo in FENCE.findall(t)]
    java = [c for l, c in blocos if l in ("java", "")]
    if java:
        return "\n\n".join(c.strip("\n") for c in java), f"blocos_markdown:{len(java)}"
    if blocos:
        return "", "blocos_sem_java"
    return t, "texto_integral"


# ------------------------------------------------------------------ métricas com o PMD

def pmd_csv(ruleset, caminho):
    with tempfile.NamedTemporaryFile(suffix=".csv", delete=False) as f:
        saida = f.name
    run([PMD, "check", "-d", caminho, "-R", os.path.join(CONFIG, ruleset), "-f", "csv", "--no-cache",
         "--no-progress", "-r", saida])
    linhas = list(csv.DictReader(open(saida, encoding="utf-8")))
    os.remove(saida)
    return linhas


def metodos_do_arquivo(caminho):
    d = tempfile.mkdtemp()
    shutil.copy(caminho, d)
    out = os.path.join(d, "m.tsv")
    run(["java", "-jar", REFATOOL, "metodos", d, out])
    ms = list(csv.DictReader(open(out, encoding="utf-8"), delimiter="\t"))
    shutil.rmtree(d, ignore_errors=True)
    return ms


def medir_arquivo(caminho):
    """Métricas de todos os métodos do arquivo e alertas de projeto (limiares padrão, incluindo GodClass)."""
    ms = metodos_do_arquivo(caminho)
    for m in ms:
        m.update({"cc": None, "cog": None, "ncss": None, "alertas": []})

    def localizar(linha):
        c = [m for m in ms if int(m["linha_inicio"]) <= linha <= int(m["linha_nome"])]
        return c[0] if len(c) == 1 else None

    padrao = {"cc": r"cyclomatic complexity of (\d+)", "cog": r"cognitive complexity of (\d+)",
              "ncss": r"NCSS line count of (\d+)"}
    for r in pmd_csv("pmd_limiar1.xml", caminho):
        m = localizar(int(r["Line"]))
        col = REGRA_COL[r["Rule"]]
        if m is not None:
            m[col] = int(re.search(padrao[col], r["Description"]).group(1))
    for m in ms:
        if m["cc"] is not None and m["cog"] is None:
            m["cog"] = 0  # complexidade cognitiva 0 não gera alerta nem com limiar 1
    alertas_classe = []
    for r in pmd_csv("pmd_selecao.xml", caminho):
        alertas_classe.append(r["Rule"])
        if r["Rule"] in REGRA_COL:
            m = localizar(int(r["Line"]))
            if m is not None:
                m["alertas"].append(r["Rule"])
    return ms, alertas_classe


def resumo_classe(ms, alertas):
    com = [m for m in ms if m["cc"] is not None]
    return {"soma_cc": sum(m["cc"] for m in com), "soma_cog": sum(m["cog"] for m in com),
            "soma_ncss": sum(m["ncss"] or 0 for m in com), "n_metodos": len(ms),
            "alertas_projeto": len(alertas), "alertas_por_regra": {k: alertas.count(k) for k in sorted(set(alertas))}}


_cache_original = {}
_trava_cache = threading.Lock()


def medir_original(arquivo_rel):
    with _trava_cache:
        if arquivo_rel not in _cache_original:
            _cache_original[arquivo_rel] = medir_arquivo(os.path.join(JSOUP, "src", "main", "java", arquivo_rel))
        return _cache_original[arquivo_rel]


# ------------------------------------------------------------------ compilação e testes

def analisar_log(log):
    if "BUILD SUCCESS" in log:
        return "aprovada", {}
    m = re.findall(r"Tests run: (\d+), Failures: (\d+), Errors: (\d+), Skipped: (\d+)", log)
    if "COMPILATION ERROR" in log or "Compilation failure" in log:
        return "compilacao", {"erros": re.findall(r"\[ERROR\] ((?:[A-Za-z]:)?[/\\][^\n]+\.java:\[\d+,\d+\][^\n]*)", log)}
    if "animal-sniffer" in log and "Undefined reference" in log:
        return "compilacao", {"erros": re.findall(r"\[ERROR\] ([^\n]*Undefined reference[^\n]*)", log),
                              "java8_api": True}
    if m:
        falhos = re.findall(r"\[ERROR\]\s+([\w.$]+[.#]\w+)(?::\d+)?\s", log)
        return "testes", {"resumo": m[-1], "testes_falhos": sorted(set(falhos))}
    return "outro", {"cauda": log[-3000:]}


def testes_instaveis():
    arq = os.path.join(DADOS, LINHA_DE_BASE, "testes_instaveis.txt")
    return set(l.strip() for l in open(arq, encoding="utf-8") if l.strip()) if os.path.exists(arq) else set()


# ------------------------------------------------------------------ processamento de uma resposta

def caminhos(arq_resp):
    rel = os.path.relpath(arq_resp, os.path.join(DADOS, "respostas"))[:-len(".json")]
    return rel, {k: os.path.join(DADOS, sub, rel) for k, sub in
                 [("integ", "logs/integracao"), ("log", "logs/solucoes"), ("met", "metricas"),
                  ("cls", "classificacao/automatica")]}


def processar(arq_resp, wt, alvos, instaveis):
    rel, c = caminhos(arq_resp)
    for p in c.values():
        os.makedirs(os.path.dirname(p), exist_ok=True)
    r = json.load(open(arq_resp, encoding="utf-8"))
    a = alvos[r["alvo"]]
    cls = {"id": r["id"], "modelo": r["modelo"], "alvo": r["alvo"], "prompt": r["prompt"],
           "repeticao": r["repeticao"], "semente": r["semente"], "stop_type": r["stop_type"],
           "tokens_prompt": r["tokens_prompt"], "tokens_resposta": r["tokens_resposta"], "marcas": []}

    def fim(classe, motivo, **extra):
        cls.update(classe=classe, motivo=motivo, **extra)
        gravar_json(c["cls"] + ".json", cls)
        return cls

    codigo, modo = extrair(r["resposta"])
    cls["extracao"] = modo
    open(c["integ"] + ".codigo.java", "w", encoding="utf-8", newline="\n").write(codigo)
    if r["stop_type"] == "limit" or r.get("truncado") or r.get("finish_reason") == "length":
        return fim("insegura", "integracao", detalhe="truncada")
    if not codigo.strip():
        return fim("insegura", "integracao", detalhe="sem_codigo")

    original = os.path.join(JSOUP, "src", "main", "java", a["arquivo"])
    integrado = c["integ"] + ".java"
    rel_int = c["integ"] + ".integracao.tsv"
    p = run(["java", "-jar", REFATOOL, "integrar", original, a["linha_inicio"], c["integ"] + ".codigo.java",
             integrado, rel_int])
    relat = [l.split("\t") for l in open(rel_int, encoding="utf-8").read().splitlines()] if os.path.exists(rel_int) else []
    info = {l[0]: l[1:] for l in relat}
    novos = [l[1] for l in relat if l[0] == "novo"]
    cls["integracao"] = {"metodos_novos": len(novos), "novos": novos,
                         "membros_existentes_ignorados": int(info.get("membros_existentes_ignorados", ["0"])[0]),
                         "forma_resposta": info.get("forma_resposta", [""])[0]}
    if p.returncode != 0:
        return fim("insegura", "integracao", detalhe=info.get("resultado", ["", p.stderr[-300:]])[1])

    # Ramo próprio na cópia de trabalho do worker.
    ramo = "sol/" + re.sub(r"[^A-Za-z0-9._/-]", "_", rel.replace("\\", "/"))
    git(["checkout", "-q", "-f", "-B", ramo, BASE], wt)
    git(["clean", "-q", "-fdx", "-e", "target/"], wt)
    shutil.copy(integrado, os.path.join(wt, "src", "main", "java", a["arquivo"]))
    # --allow-empty: a resposta pode reproduzir o método original sem nenhuma mudança.
    git(GIT_ID + ["commit", "-q", "--allow-empty", "-am", f"solução {r['id']}"], wt)
    cls["ramo"] = ramo
    cls["commit"] = git(["rev-parse", "HEAD"], wt).stdout.strip()

    log, esgotou = run_mvn(["-B", "-o", "test"], wt, TEMPO_MAX_MVN)
    with gzip.open(c["log"] + ".log.gz", "wt", encoding="utf-8") as f:
        f.write(log)
    if esgotou:
        return fim("insegura", "testes", detalhe=f"tempo_esgotado_{TEMPO_MAX_MVN}s")
    etapa, det = analisar_log(log)
    if etapa == "testes" and instaveis and set(det["testes_falhos"]) <= instaveis:
        etapa = "aprovada"; cls["marcas"].append("so_testes_instaveis_falharam")
    if etapa != "aprovada":
        return fim("insegura", etapa if etapa != "outro" else "compilacao", detalhe=det)

    # Métricas antes e depois.
    ms_o, al_o = medir_original(a["arquivo"])
    ms_n, al_n = medir_arquivo(integrado)
    cont = a["conteiner"]
    alvo_o = next(m for m in ms_o if m["linha_inicio"] == a["linha_inicio"])
    sig = info["alvo"][0].split("#", 1)[1]

    def assin(m): return f"{m['nome']}({m['parametros']})"
    alvo_n = [m for m in ms_n if m["conteiner"] == cont and assin(m) == sig]
    criados = [m for m in ms_n if m["conteiner"] == cont and assin(m) in novos]
    if len(alvo_n) != 1:
        return fim("insegura", "integracao", detalhe="alvo_nao_localizado_apos_integracao")
    alvo_n = alvo_n[0]
    met = {"metodo_antes": {k: alvo_o[k] for k in ("cc", "cog", "ncss")},
           "metodo_depois": {k: alvo_n[k] for k in ("cc", "cog", "ncss")},
           "criados": [{"assinatura": assin(m), "cc": m["cc"], "cog": m["cog"], "ncss": m["ncss"],
                        "alertas": m["alertas"]} for m in criados],
           "classe_antes": resumo_classe(ms_o, al_o), "classe_depois": resumo_classe(ms_n, al_n)}
    gravar_json(c["met"] + ".json", met)

    em_alerta = [col for col, flag in (("cc", "alerta_cc"), ("cog", "alerta_cog"), ("ncss", "alerta_ncss"))
                 if a[flag] == "1"]
    antes, depois = met["metodo_antes"], met["metodo_depois"]
    reduz = [k for k in em_alerta if depois[k] < antes[k]]
    aumenta = [k for k in ("cc", "cog", "ncss") if depois[k] > antes[k]]
    novo_alerta = any(m["alertas"] for m in met["criados"])
    if reduz and aumenta:
        cls["marcas"].append("misto")
    ca, cd = met["classe_antes"], met["classe_depois"]
    if any(cd[k] > ca[k] for k in ("soma_cc", "soma_cog", "soma_ncss")):
        cls["marcas"].append("piora_classe")
    if novo_alerta:
        cls["marcas"].append("novo_alerta_em_metodo_criado")
    cls["metricas"] = met
    if reduz and not novo_alerta:
        return fim("bem_sucedida", "", reduz=reduz)
    return fim("sem_efeito", "", reduz=reduz)


def preparar_worktrees(n):
    """Cópias de trabalho do jsoup (git worktree), uma por worker, em $FERRAMENTAS/wt/w<i>."""
    run(["git", "worktree", "prune"], cwd=JSOUP)
    wts = []
    for i in range(1, n + 1):
        wt = os.path.join(A.WORKTREES, f"w{i}")
        if not os.path.exists(os.path.join(wt, ".git")):
            if os.path.exists(wt):
                shutil.rmtree(wt)
            p = run(["git", "worktree", "add", "-q", "--detach", wt, BASE], cwd=JSOUP)
            if p.returncode != 0:
                sys.exit(f"git worktree add falhou: {p.stderr.strip()}")
        wts.append(wt)
    return wts


def main():
    n = int(sys.argv[1]) if len(sys.argv) > 1 else 4
    faltam = A.ausentes()
    if faltam:
        sys.exit("ferramentas ausentes:\n  " + "\n  ".join(faltam))
    alvos = {a["alvo"]: a for a in csv.DictReader(open(os.path.join(DADOS, "alvos", "alvos.csv"), encoding="utf-8"))}
    instaveis = testes_instaveis()
    pendentes = []
    for arq in sorted(glob.glob(os.path.join(DADOS, "respostas", "*", "*", "*.json"))):
        if not os.path.exists(caminhos(arq)[1]["cls"] + ".json"):
            pendentes.append(arq)
    print(f"pendentes: {len(pendentes)}", flush=True)
    wts = queue.Queue()
    for wt in preparar_worktrees(n):
        wts.put(wt)

    def tarefa(arq):
        wt = wts.get()
        try:
            c = processar(arq, wt, alvos, instaveis)
            print(f"{c['id']}: {c['classe']} {c.get('motivo', '')}", flush=True)
        except Exception as e:  # registra e segue; o arquivo de classificação não é gravado e será refeito
            print(f"ERRO {arq}: {e!r}", flush=True)
        finally:
            wts.put(wt)

    with ThreadPoolExecutor(n) as ex:
        list(ex.map(tarefa, pendentes))


if __name__ == "__main__":
    main()
