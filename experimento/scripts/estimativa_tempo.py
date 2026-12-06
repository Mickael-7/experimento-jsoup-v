"""Estimativa do tempo total de geração a partir do piloto v2.

RX 7600: velocidades medidas no piloto (leitura do prompt e geração), interpoladas pelo tamanho do prompt.
GPU de 24 GB: projeção, não medição. Parte da geração medida no RX 7600 com contexto curto, onde não há
transbordo de memória, e escala pela largura de banda de memória; ver os cenários no fim.

Tamanho da resposta de cada alvo: tokens do método original x razão (tokens da resposta / tokens do método)
observada no piloto, por modelo e prompt (mediana dos 3 alvos), limitado ao n_predict do alvo (max(2048, 2,5 x tokens do método), limitado ao contexto livre).
"""
import glob
import json
import os
import sys

import numpy as np
import pandas as pd

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ambiente as A

RAIZ = A.RAIZ
D = os.path.join(RAIZ, "dados")
FONTES = A.FONTES
N_PREDICT, REPS = 2048, 5
CHARS_POR_TOKEN = 3.3  # aproximação para código Java; usada só para o tamanho do método


def tokens_metodo(r):
    linhas = open(os.path.join(FONTES, r.arquivo), encoding="utf-8").read().split("\n")
    return len("\n".join(linhas[int(r.linha_inicio) - 1:int(r.linha_fim)])) / CHARS_POR_TOKEN


def main():
    al = pd.read_csv(os.path.join(D, "alvos", "alvos.csv"))
    tq = pd.read_csv(os.path.join(D, "prompts", "tokens_qwen3-8b.csv")).drop_duplicates("alvo").set_index("alvo").tokens_metodo
    al["tk_metodo"] = al.alvo.map(tq)  # tokens exatos do método (tokenizador do Qwen3; o do Llama difere < 3%)
    pil = pd.DataFrame([json.load(open(f, encoding="utf-8")) for f in glob.glob(os.path.join(D, "piloto_prompt_v2", "*.json"))])
    pil["leitura_tps"] = [t["prompt_per_second"] for t in pil.timings]
    pil["geracao_tps"] = [t["predicted_per_second"] for t in pil.timings]
    pil = pil.merge(al[["alvo", "tk_metodo"]], on="alvo")
    pil["razao"] = pil.tokens_resposta / pil.tk_metodo

    print("Piloto (1 repetição, sem cache de prompt):")
    print(pil[["modelo", "alvo", "prompt", "tokens_prompt", "tokens_resposta", "finish_reason", "duracao_s",
               "leitura_tps", "geracao_tps"]].round(1).to_string(index=False))

    tk = {m: pd.read_csv(os.path.join(D, "prompts", f"tokens_{m}.csv")) for m in ("qwen3-8b", "llama3.1-8b")}
    resultados = {}
    for modelo in ("qwen3-8b", "llama3.1-8b"):
        pm = pil[pil.modelo == modelo].sort_values("tokens_prompt")
        total = 0.0
        for prompt in ("generico", "especifico"):
            pp = pm[pm.prompt == prompt]
            razao = pp.razao.median()
            t = tk[modelo][(tk[modelo].prompt == prompt) & tk[modelo].alvo.isin(al.alvo)].merge(al[["alvo", "tk_metodo"]], on="alvo")
            for r in t.itertuples():
                leit = np.interp(r.tokens_prompt, pp.tokens_prompt, pp.leitura_tps)
                ger = np.interp(r.tokens_prompt, pp.tokens_prompt, pp.geracao_tps)
                resp = min(r.n_predict, razao * r.tk_metodo)
                total += r.tokens_prompt / leit + REPS * resp / ger   # leitura uma vez por combinação (cache)
        resultados[modelo] = total
    tot = sum(resultados.values())
    print("\nEstimativa RX 7600 (84 alvos x 2 prompts x 5 repetições por modelo):")
    for m, s in resultados.items():
        print(f"  {m}: {s/3600:.1f} h")
    print(f"  total: {tot/3600:.1f} h ({tot/86400:.1f} dias)")
    # Pior caso: todas as respostas atingem o n_predict do alvo.
    pior = 0.0
    for modelo in ("qwen3-8b", "llama3.1-8b"):
        pm = pil[pil.modelo == modelo].sort_values("tokens_prompt")
        for prompt in ("generico", "especifico"):
            pp = pm[pm.prompt == prompt]
            t = tk[modelo][(tk[modelo].prompt == prompt) & tk[modelo].alvo.isin(al.alvo)]
            for r in t.itertuples():
                pior += r.tokens_prompt / np.interp(r.tokens_prompt, pp.tokens_prompt, pp.leitura_tps) + \
                        REPS * r.n_predict / np.interp(r.tokens_prompt, pp.tokens_prompt, pp.geracao_tps)
    print(f"  pior caso (toda resposta atinge o n_predict): {pior/3600:.1f} h ({pior/86400:.1f} dias)")

    # Projeção para 24 GB: sem transbordo de memória, a geração cai pouco com o contexto.
    print("\nProjeção para GPU de 24 GB (não medida):")
    for nome, ger_curto, queda16k, leitura in (("conservador (ex.: RX 7900 XTX, Vulkan)", 90, 0.70, 2500),
                                              ("otimista (ex.: RTX 4090, CUDA)", 130, 0.75, 6000)):
        s = 0.0
        for modelo in ("qwen3-8b", "llama3.1-8b"):
            for prompt in ("generico", "especifico"):
                pp = pil[(pil.modelo == modelo) & (pil.prompt == prompt)]
                razao = pp.razao.median()
                t = tk[modelo][(tk[modelo].prompt == prompt) & tk[modelo].alvo.isin(al.alvo)].merge(al[["alvo", "tk_metodo"]], on="alvo")
                for r in t.itertuples():
                    ger = ger_curto * (1 - (1 - queda16k) * min(r.tokens_prompt, 16000) / 16000)
                    s += r.tokens_prompt / leitura + REPS * min(r.n_predict, razao * r.tk_metodo) / ger
        print(f"  {nome}: geração {ger_curto} tk/s em contexto curto, {ger_curto*queda16k:.0f} tk/s em 16k, "
              f"leitura {leitura} tk/s -> {s/3600:.1f} h")


if __name__ == "__main__":
    main()
