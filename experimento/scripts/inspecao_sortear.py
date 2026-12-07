"""Sorteio das amostras da inspeção manual (Seção 3.5 do artigo).

Reproduz exatamente o procedimento de 06_inspecao.py (função sortear), gravado no repositório antes da
coleta (commit de 05/12/2026 23:07 -0300; a coleta começou às 02:51 UTC de 06/12/2026):
  * semente 20261205, gerador numpy.random.default_rng;
  * universo: respostas com classificação automática bem_sucedida ou sem_efeito;
  * 25 por combinação de modelo e prompt (ou todas, se houver menos), sorteio aleatório simples dentro
    da combinação, combinações na ordem do groupby (modelo, prompt);
  * em seguida, na mesma sequência do gerador, uma permutação da amostra e o sorteio da conferência
    manual da integração: 40 respostas recusadas na integração e 20 integradas, entre todas as condições.
A única diferença em relação a 06_inspecao.py é o destino dos arquivos (<dados>/inspecao/) e a ordem
explícita das respostas antes do sorteio (modelo, alvo, prompt, repetição), que é a mesma ordem de
leitura dos arquivos em 06/07 e não depende do sistema operacional.

Uso:
  python inspecao_sortear.py principal    grava <dados>/inspecao/amostra.csv
  python inspecao_sortear.py integracao   grava <dados>/inspecao/amostra_integracao.csv
A pasta de dados vem de DADOS_EXPERIMENTO (padrão: experimento/dados). Nada da coleta é alterado.
"""
import importlib.util
import json
import os
import sys

import numpy as np
import pandas as pd

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
D = os.path.abspath(os.environ.get("DADOS_EXPERIMENTO", os.path.join(RAIZ, "dados")))
SAIDA = os.path.join(D, "inspecao")
SEMENTE = 20261205
POR_ESTRATO = 25
N_RECUSADAS, N_INTEGRADAS = 40, 20


def carregar():
    spec = importlib.util.spec_from_file_location("analise", os.path.join(RAIZ, "scripts", "07_analise.py"))
    a = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(a)
    df = a.carregar()
    assert len(df) == 1680, len(df)
    return df.sort_values(["modelo", "alvo", "prompt", "repeticao"]).reset_index(drop=True)


def sortear(df):
    """Mesma sequência de chamadas ao gerador que 06_inspecao.sortear()."""
    rng = np.random.default_rng(SEMENTE)
    apr = df[df.classe_auto.isin(["bem_sucedida", "sem_efeito"])]
    partes = []
    for _, g in apr.groupby(["modelo", "prompt"]):
        k = min(POR_ESTRATO, len(g))
        partes.append(g.iloc[rng.choice(len(g), size=k, replace=False)])
    am = pd.concat(partes)
    am = am.iloc[rng.permutation(len(am))]
    falhas = df[(df.classe_auto == "insegura") & (df.motivo_auto == "integracao")]
    integ = df[~((df.classe_auto == "insegura") & (df.motivo_auto == "integracao"))]
    v = pd.concat([falhas.iloc[rng.choice(len(falhas), size=min(N_RECUSADAS, len(falhas)), replace=False)],
                   integ.iloc[rng.choice(len(integ), size=min(N_INTEGRADAS, len(integ)), replace=False)]])
    return apr, am, v


def marcas(r):
    arq = os.path.join(D, "classificacao", "automatica", r.modelo, r.alvo, f"{r.prompt}_r{r.repeticao}.json")
    m = json.load(open(arq, encoding="utf-8")).get("marcas", [])
    return int("misto" in m), int("piora_classe" in m)


def principal(df):
    apr, am, _ = sortear(df)
    am = am.sort_values(["modelo", "prompt", "alvo", "repeticao"]).copy()
    am["misto"], am["piora_na_classe"] = zip(*[marcas(r) for r in am.itertuples()])
    out = am[["id", "alvo", "modelo", "prompt", "repeticao", "classe_auto", "misto", "piora_na_classe"]]
    out = out.rename(columns={"classe_auto": "classificacao_automatica"})
    os.makedirs(SAIDA, exist_ok=True)
    out.to_csv(os.path.join(SAIDA, "amostra.csv"), index=False)
    print(f"semente {SEMENTE}; universo {len(apr)} soluções aprovadas nos testes; amostra {len(out)}")
    t = pd.crosstab([apr.modelo, apr.prompt], apr.classe_auto).add_prefix("universo_")
    s = pd.crosstab([out.modelo, out.prompt], out.classificacao_automatica).add_prefix("amostra_")
    t = t.join(s)
    t["universo_total"] = t.universo_bem_sucedida + t.universo_sem_efeito
    t["amostra_total"] = t.amostra_bem_sucedida + t.amostra_sem_efeito
    print(t[["universo_total", "universo_bem_sucedida", "universo_sem_efeito",
             "amostra_total", "amostra_bem_sucedida", "amostra_sem_efeito"]].to_string())
    print(out.groupby(["modelo", "prompt"])[["misto", "piora_na_classe"]].sum().to_string())


def integracao(df):
    _, _, v = sortear(df)
    v = v[["id", "alvo", "modelo", "prompt", "repeticao", "classe_auto", "motivo_auto", "detalhe"]].copy()
    v = v.rename(columns={"classe_auto": "classificacao_automatica", "motivo_auto": "motivo"})
    v.insert(0, "grupo", ["recusada"] * min(N_RECUSADAS, len(v)) + ["integrada"] * (len(v) - min(N_RECUSADAS, len(v))))
    os.makedirs(SAIDA, exist_ok=True)
    v.to_csv(os.path.join(SAIDA, "amostra_integracao.csv"), index=False)
    print(f"semente {SEMENTE} (continuação da sequência da amostra principal); {len(v)} respostas")
    print(v.groupby(["grupo", "modelo", "prompt"]).size().to_string())


if __name__ == "__main__":
    {"principal": principal, "integracao": integracao}[sys.argv[1]](carregar())
