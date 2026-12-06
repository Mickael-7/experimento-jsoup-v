"""Teste da máquina antes da coleta, no alvo HtmlTreeBuilderState.InBody.inBodyStartTag@289.

É o alvo do piloto com o maior prompt (cerca de 15.400 tokens) e o maior limite de saída (6.643 tokens),
o que exercita o contexto de 32k, o cache KV quantizado, o limite de saída e o tempo de geração.

Para cada modelo e prompt gera uma resposta, com o mesmo servidor, os mesmos parâmetros e o mesmo código
de 04_gerar.py, e a verifica com o mesmo código de 05_verificar.py (extração, integração, ramo próprio,
compilação, suíte completa e métricas). A semente usa o prefixo 'teste_maquina' e não coincide com
nenhuma semente da coleta; os ramos terminam em _t1 e não colidem com os da coleta.

Grava em dados/teste_maquina/ (apagada a cada execução), fora da coleta.

Falha (código 1) se faltar alguma ferramenta, se a contagem de tokens do prompt divergir da registrada
em dados/prompts/tokens_<modelo>.csv (outro tokenizador ou outro template de chat), se o servidor falhar
ou se a verificação lançar exceção. O conteúdo das respostas e a classificação não são critério de falha.
"""
import csv
import hashlib
import json
import os
import shutil
import signal
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from importlib import import_module
import ambiente as A
G = import_module("04_gerar")
V = import_module("05_verificar")
P = G.P

ALVO = "HtmlTreeBuilderState.InBody.inBodyStartTag@289"
DESTINO = os.path.join(A.DADOS, "teste_maquina")


def main():
    signal.signal(signal.SIGTERM, G._sigterm)
    faltam = A.ausentes(*[m["gguf"] for m in G.MODELOS.values()])
    if faltam:
        sys.exit("ferramentas ausentes:\n  " + "\n  ".join(faltam))
    if os.path.exists(DESTINO):
        shutil.rmtree(DESTINO)
    os.makedirs(DESTINO)
    alvos = {a["alvo"]: a for a in csv.DictReader(open(os.path.join(A.DADOS, "alvos", "alvos.csv"), encoding="utf-8"))}
    problemas, linhas, arquivos = [], [], []

    for modelo, cfg in G.MODELOS.items():
        tk = {l["prompt"]: l for l in csv.DictReader(open(os.path.join(P.PROMPTS, f"tokens_{modelo}.csv"),
                                                          encoding="utf-8")) if l["alvo"] == ALVO}
        with open(os.path.join(DESTINO, f"servidor_{modelo}.log"), "w", encoding="utf-8") as log:
            proc, cmd = G.subir(modelo, log)
            try:
                props = G.get("/props")
                linhas.append(f"{modelo}: {props.get('build_info')}; n_ctx={props.get('n_ctx') or props.get('default_generation_settings', {}).get('n_ctx')}")
                for tipo in ("generico", "especifico"):
                    texto = open(os.path.join(P.PROMPTS, ALVO, f"{tipo}.txt"), encoding="utf-8").read()
                    prompt = P.prompt_formatado(modelo, G.URL, texto)
                    s = int(hashlib.sha256(f"teste_maquina|{ALVO}|{tipo}|{modelo}".encode()).hexdigest()[:8], 16) & 0x7FFFFFFF
                    reg = G.gerar_resposta(modelo, ALVO, tipo, 1, prompt, int(tk[tipo]["tokens_metodo"]), props, s,
                                           os.path.basename(cfg["gguf"]), rotulo="t1")
                    reg["comando_servidor"] = cmd
                    pasta = os.path.join(DESTINO, "respostas", modelo, ALVO)
                    os.makedirs(pasta, exist_ok=True)
                    arq = os.path.join(pasta, f"{tipo}_t1.json")
                    G.gravar(arq, reg)
                    arquivos.append(arq)
                    esperado = int(tk[tipo]["tokens_prompt"])
                    if reg["tokens_prompt_contados"] != esperado:
                        problemas.append(f"{modelo}/{tipo}: prompt com {reg['tokens_prompt_contados']} tokens, "
                                         f"{esperado} em tokens_{modelo}.csv")
                    t = reg["timings"] or {}
                    linhas.append(
                        f"  {tipo:10} prompt={reg['tokens_prompt_contados']} (csv {esperado}) "
                        f"n_predict={reg['n_predict']} resposta={reg['tokens_resposta']} "
                        f"finish={reg['finish_reason']} {reg['duracao_s']}s "
                        f"(leitura {t.get('prompt_per_second', 0):.0f} tk/s, geração {t.get('predicted_per_second', 0):.1f} tk/s)")
                    if reg["finish_reason"] == "length":
                        linhas.append("    aviso: a resposta atingiu o n_predict (seria classificada como truncada)")
            finally:
                proc.terminate()
                proc.wait(timeout=60)

    # Verificação com o código da coleta, gravando sob dados/teste_maquina/.
    V.DADOS = DESTINO
    wt = V.preparar_worktrees(1)[0]
    linhas.append("verificação:")
    for arq in arquivos:
        try:
            c = V.processar(arq, wt, alvos, set())
            det = c.get("detalhe", "")
            det = json.dumps(det, ensure_ascii=False)[:200] if det else ""
            linhas.append(f"  {c['id']}: {c['classe']} {c.get('motivo', '')} {det}".rstrip())
        except Exception as e:  # noqa: BLE001 - qualquer exceção aqui é defeito do ambiente ou do script
            problemas.append(f"verificação de {arq}: {e!r}")
    linhas.append("problemas: " + ("; ".join(problemas) if problemas else "nenhum"))
    with open(os.path.join(DESTINO, "resumo.txt"), "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(linhas) + "\n")
    print("\n".join(linhas))
    sys.exit(1 if problemas else 0)


if __name__ == "__main__":
    main()
