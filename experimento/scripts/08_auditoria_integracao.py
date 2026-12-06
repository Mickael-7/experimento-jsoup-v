"""Auditoria do script de integração (pedido 7 do revisor).

Verifica, de forma independente do JavaParser usado na integração, se as falhas atribuídas à
integração são dos modelos e não do script, e se as integrações bem-sucedidas inseriram fielmente o
método produzido pelo modelo.

Uso: python 08_auditoria_integracao.py [pasta_dados]   (padrão: experimento/dados)
Requer javac no PATH (usado só como analisador sintático; nada é compilado contra o jsoup).

Saídas em <dados>/classificacao/auditoria_integracao/:
  falhas_integracao.tsv   uma linha por resposta classificada como insegura/integracao, com a causa
                          verificada de forma independente
  fidelidade.tsv          uma linha por resposta integrada: o corpo do método-alvo integrado é
                          idêntico (sem comentários e espaços) a algum candidato da resposta?
  resumo.txt              contagens por modelo e prompt
"""
import collections
import csv
import glob
import json
import os
import re
import subprocess
import sys
import tempfile

DADOS = os.path.abspath(sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(__file__), "..", "dados"))
SAIDA = os.path.join(DADOS, "classificacao", "auditoria_integracao")

ERRO_SINTAXE = re.compile(r"expected|illegal start|reached end of file|not a statement|unclosed|orphaned|"
                          r"without if|illegal character|enum constant")


def ler_json(caminho):
    with open(caminho, encoding="utf-8") as f:
        return json.load(f)


def ler(caminho):
    with open(caminho, encoding="utf-8") as f:
        return f.read()


def norm(s):
    s = re.sub(r"/\*.*?\*/", "", s, flags=re.S)
    s = re.sub(r"//[^\n]*", "", s)
    return re.sub(r"\s+", "", s)


def n_params(params):
    sem_gen = params
    while re.search(r"<[^<>]*>", sem_gen):
        sem_gen = re.sub(r"<[^<>]*>", "", sem_gen)
    return len([p for p in sem_gen.split(",") if p.strip()])


def corpos(cod, nome, n):
    """Corpos ({...}) de todas as declarações de `nome` com n parâmetros."""
    out = []
    for m in re.finditer(r"\b" + re.escape(nome) + r"\s*\(([^)]*)\)\s*(?:throws[^{;]*)?\{", cod):
        if n_params(m.group(1)) != n:
            continue
        i = m.end() - 1
        prof = 0
        for j in range(i, len(cod)):
            if cod[j] == "{":
                prof += 1
            elif cod[j] == "}":
                prof -= 1
                if prof == 0:
                    out.append(cod[i:j + 1])
                    break
    return out


def javac_sintaxe(cod):
    """Primeiro erro sintático do javac (ou '' se o código é sintaticamente válido)."""
    unidade = re.search(r"^\s*(package|import)\s|^\s*(public\s+)?(final\s+)?(abstract\s+)?(class|enum|interface)\s",
                        cod, re.M)
    fonte = cod if unidade else "class W__ {\n" + cod + "\n}\n"
    with tempfile.TemporaryDirectory() as td:
        p = os.path.join(td, "W__.java")
        with open(p, "w", encoding="utf-8") as f:
            f.write(fonte)
        r = subprocess.run(["javac", "-proc:none", "-d", td, "-encoding", "UTF-8", p],
                           capture_output=True, text=True, encoding="utf-8", errors="replace")
    for linha in r.stderr.splitlines():
        if ": error:" in linha and ERRO_SINTAXE.search(linha):
            return linha.split("error:", 1)[1].strip()
    return ""


def causa_truncada(resposta, classe, nome_alvo):
    """laco_repeticao | reescreveu_classe | escopo_excedido, a partir do texto cortado no limite."""
    imp_orig = len(re.findall(r"^import ", classe, re.M))
    imp = len(re.findall(r"^\s*import ", resposta, re.M))
    linhas = [l.strip() for l in resposta.splitlines()
              if len(l.strip()) > 3 and l.strip() not in ("});", "break;", "return;")]
    rep_max = max(collections.Counter(linhas).values()) if linhas else 0
    if imp > imp_orig + 5 or rep_max >= 15:
        return "laco_repeticao", f"imports={imp}/{imp_orig} linha_mais_repetida={rep_max}"
    decl = re.compile(r"^\s*(?:(?:public|private|protected|static|final|abstract|synchronized|@\w+)\s+)*"
                      r"[\w<>\[\],.? ]+\s+(\w+)\s*\([^;{]*\)\s*(?:throws[^{]+)?\{", re.M)
    outros = set(decl.findall(resposta)) & set(decl.findall(classe)) - {nome_alvo}
    if len(outros) >= 3 or re.search(r"^\s*package\s", resposta, re.M):
        return "reescreveu_classe", f"outros_metodos_existentes={len(outros)}"
    return "escopo_excedido", f"outros_metodos_existentes={len(outros)}"


def main():
    os.makedirs(SAIDA, exist_ok=True)
    alvos = {r["alvo"]: r for r in csv.DictReader(open(os.path.join(DADOS, "alvos", "alvos.csv"), encoding="utf-8"))}
    falhas, fidel = [], []
    for a in sorted(glob.glob(os.path.join(DADOS, "classificacao", "automatica", "*", "*", "*.json"))):
        d = ler_json(a)
        chave = (d["modelo"], d["alvo"], d["prompt"], d["repeticao"])
        base = os.path.join(DADOS, "logs", "integracao", d["modelo"], d["alvo"], f"{d['prompt']}_r{d['repeticao']}")
        al = alvos[d["alvo"]]
        if d["motivo"] == "integracao":
            det = d.get("detalhe")
            if det == "truncada":
                resp = ler_json(os.path.join(DADOS, "respostas", d["modelo"], d["alvo"],
                                             f"{d['prompt']}_r{d['repeticao']}.json"))["resposta"]
                classe = ler(os.path.join(DADOS, "prompts", d["alvo"], "classe.java"))
                causa, evid = causa_truncada(resp, classe, al["nome"])
            elif det == "erro_sintaxe":
                erro = javac_sintaxe(ler(base + ".codigo.java"))
                causa, evid = ("sintaxe_confirmada_javac", erro) if erro else ("javac_aceita_SCRIPT_SUSPEITO", "")
            elif det in ("assinatura_alterada", "metodo_alvo_ausente"):
                cod = ler(base + ".codigo.java")
                n = n_params(al["parametros"])
                mesmo_nome = len(re.findall(r"\b" + re.escape(al["nome"]) + r"\s*\([^)]*\)\s*(?:throws[^{;]*)?\{", cod))
                com_n = len(corpos(cod, al["nome"], n))
                if det == "metodo_alvo_ausente":
                    causa = "ausencia_confirmada" if mesmo_nome == 0 else "SCRIPT_SUSPEITO"
                else:
                    causa = "assinatura_diferente_confirmada" if com_n == 0 else "mesma_aridade_conferir_tipos"
                evid = f"declaracoes_mesmo_nome={mesmo_nome} com_{n}_parametros={com_n}"
            else:
                causa, evid = "outro", str(det)
            falhas.append((*chave, d["stop_type"], det, causa, evid))
        elif os.path.exists(base + ".java"):
            cod, integ = ler(base + ".codigo.java"), ler(base + ".java")
            tsv = dict(l.rstrip("\n").split("\t", 1) for l in open(base + ".integracao.tsv", encoding="utf-8") if "\t" in l)
            cands = corpos(cod, al["nome"], n_params(al["parametros"]))
            ni = norm(integ)
            if not cands:
                res = "sem_corpo_na_resposta"
            elif any(norm(c) in ni for c in cands):
                res = "fiel"
            else:
                res = "DIVERGE"
            fidel.append((*chave, tsv.get("candidatos", ""), res, d["classe"], d["motivo"]))

    with open(os.path.join(SAIDA, "falhas_integracao.tsv"), "w", encoding="utf-8", newline="") as f:
        w = csv.writer(f, delimiter="\t", lineterminator="\n")
        w.writerow(["modelo", "alvo", "prompt", "repeticao", "stop_type", "detalhe_script", "causa_verificada", "evidencia"])
        w.writerows(falhas)
    with open(os.path.join(SAIDA, "fidelidade.tsv"), "w", encoding="utf-8", newline="") as f:
        w = csv.writer(f, delimiter="\t", lineterminator="\n")
        w.writerow(["modelo", "alvo", "prompt", "repeticao", "candidatos", "resultado", "classe", "motivo"])
        w.writerows(fidel)

    linhas = [f"dados: {DADOS}", "", "Falhas de integração por modelo, prompt, detalhe do script e causa verificada:"]
    for k, v in sorted(collections.Counter((r[0], r[2], r[5], r[6]) for r in falhas).items()):
        linhas.append("\t".join(map(str, k)) + f"\t{v}")
    linhas += ["", "Totais por causa verificada:"]
    for k, v in collections.Counter(r[6] for r in falhas).most_common():
        linhas.append(f"{k}\t{v}")
    linhas += ["", "Fidelidade das integrações (corpo do método-alvo integrado igual a um candidato da resposta):"]
    for k, v in collections.Counter(r[5] for r in fidel).most_common():
        linhas.append(f"{k}\t{v}")
    multi = [r for r in fidel if r[4] and int(r[4]) > 1]
    linhas += ["", f"Respostas integradas com mais de um candidato ao método-alvo: {len(multi)}"]
    for k, v in sorted(collections.Counter((r[0], r[6], r[7]) for r in multi).items()):
        linhas.append("\t".join(k) + f"\t{v}")
    linhas += ["", "Divergências (conferir manualmente):"]
    linhas += ["\t".join(map(str, r)) for r in fidel if r[5] != "fiel"]
    texto = "\n".join(linhas) + "\n"
    with open(os.path.join(SAIDA, "resumo.txt"), "w", encoding="utf-8") as f:
        f.write(texto)
    print(texto)


if __name__ == "__main__":
    main()
