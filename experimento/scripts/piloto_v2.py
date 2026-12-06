"""Piloto do protocolo v2 (prompt genérico revisado, n_predict = 2048).

3 alvos x 2 modelos x 2 prompts x 1 repetição. Grava em dados/piloto_prompt_v2/, fora da coleta oficial.
Usa as mesmas funções, parâmetros e servidor de 04_gerar.py; só muda a derivação da semente
(prefixo 'piloto'), para que nenhuma semente do piloto coincida com as da coleta.

Alvos escolhidos por regra: menor prompt, prompt mais próximo da mediana e o método da
HtmlTreeBuilderState com maior NCSS.
"""
import datetime
import hashlib
import json
import os
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from importlib import import_module
G = import_module("04_gerar")
P = G.P

ALVOS = ["SimpleStreamReader.read@36", "QueryParser.peekCssAttribute@454",
         "HtmlTreeBuilderState.InBody.inBodyStartTag@289"]
DESTINO = os.path.join(P.RAIZ, "dados", "piloto_prompt_v2")


def main():
    os.makedirs(DESTINO, exist_ok=True)
    for modelo in ("qwen3-8b", "llama3.1-8b"):
        log = open(os.path.join(DESTINO, f"servidor_{modelo}.log"), "w", encoding="utf-8")
        proc, cmd = G.subir(modelo, log)
        try:
            props = G.get("/props")
            for alvo in ALVOS:
                for tipo in ("generico", "especifico"):
                    arq = os.path.join(DESTINO, f"{modelo}__{alvo}__{tipo}.json")
                    if os.path.exists(arq):
                        continue
                    texto = open(os.path.join(P.PROMPTS, alvo, f"{tipo}.txt"), encoding="utf-8").read()
                    prompt = P.prompt_formatado(modelo, G.URL, texto)
                    n_prompt = P.ntokens(G.URL, prompt, True)
                    s = int(hashlib.sha256(f"piloto|{alvo}|{tipo}|{modelo}".encode()).hexdigest()[:8], 16) & 0x7FFFFFFF
                    corpo = dict(G.MODELOS[modelo]["amostragem"], prompt=prompt, seed=s, n_predict=G.N_PREDICT,
                                 cache_prompt=False, stream=False)
                    inicio = datetime.datetime.now().isoformat(timespec="seconds")
                    t0 = time.time()
                    r = P.post(G.URL + "/completion", corpo)
                    reg = {"modelo": modelo, "alvo": alvo, "prompt": tipo, "semente": s, "inicio": inicio,
                           "duracao_s": round(time.time() - t0, 1), "tokens_prompt": r.get("tokens_evaluated"),
                           "tokens_prompt_contados": n_prompt, "tokens_resposta": r.get("tokens_predicted"),
                           "stop_type": r.get("stop_type"), "finish_reason": G.finish_reason(r),
                           "parametros": {k: v for k, v in corpo.items() if k != "prompt"},
                           "timings": r.get("timings"), "build": props.get("build_info"),
                           "comando_servidor": cmd, "resposta": r.get("content")}
                    json.dump(reg, open(arq, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
                    t = reg["timings"]
                    print(f"{modelo:12} {alvo:48} {tipo:10} prompt={reg['tokens_prompt']:>6} saida={reg['tokens_resposta']:>5} "
                          f"finish={reg['finish_reason']:6} total={reg['duracao_s']:>6}s "
                          f"(leitura {t['prompt_ms']/1000:.1f}s a {t['prompt_per_second']:.0f} tk/s; "
                          f"geracao {t['predicted_ms']/1000:.1f}s a {t['predicted_per_second']:.1f} tk/s)", flush=True)
        finally:
            proc.terminate(); proc.wait(timeout=60); log.close()


if __name__ == "__main__":
    main()
