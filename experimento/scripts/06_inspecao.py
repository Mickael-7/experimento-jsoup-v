"""Amostras para inspeção manual e cálculo da concordância.

Uso: python scripts/06_inspecao.py sortear
         Sorteia as amostras (semente 20261205) e grava planilhas em branco para os dois autores:
           dados/classificacao/inspecao/amostra.csv
           dados/classificacao/inspecao/avaliador_A.csv e avaliador_B.csv
           dados/classificacao/validacao_integracao/amostra.csv
     python scripts/06_inspecao.py kappa
         Lê as duas planilhas preenchidas, calcula o kappa de Cohen de cada item e grava
         dados/classificacao/inspecao/kappa.txt e divergencias.csv. Depois da reunião de consenso,
         preencher consenso.csv (mesmas colunas) e rodar 07_analise.py.

Tamanho das amostras (fixado antes de ver os dados):
  * Inspeção do comportamento e das refatorações: 25 soluções aprovadas nos testes por estrato
    (modelo x prompt), 100 no total, ou todas as do estrato se houver menos de 25. Sorteio aleatório
    simples dentro do estrato.
  * Validação do script de integração: 40 respostas classificadas como falha de integração e
    20 integradas com sucesso, sorteadas entre todas as condições. Para cada uma, um autor confere
    se a decisão do script está correta (a falha é da resposta, não do script; a integração
    reproduz fielmente o código da resposta).

Colunas preenchidas pelos avaliadores (inspeção):
  comportamento_preservado  sim | nao
  motivo_alteracao          texto livre quando 'nao' (ordem de efeitos, nulos, exceções, API pública...)
  refatoracoes              lista separada por ';' com nomes do catálogo de Fowler
  qualidade_nomes           1 (inadequados) | 2 (aceitáveis) | 3 (bons)
"""
import os
import sys

import numpy as np
import pandas as pd

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
D = os.path.abspath(os.environ.get("DADOS_EXPERIMENTO", os.path.join(RAIZ, "dados")))
INS = os.path.join(D, "classificacao", "inspecao")
VAL = os.path.join(D, "classificacao", "validacao_integracao")
SEMENTE = 20261205
POR_ESTRATO = 25
COLUNAS = ["comportamento_preservado", "motivo_alteracao", "refatoracoes", "qualidade_nomes"]


def classificacao_automatica():
    import importlib.util
    spec = importlib.util.spec_from_file_location("a", os.path.join(RAIZ, "scripts", "07_analise.py"))
    a = importlib.util.module_from_spec(spec); spec.loader.exec_module(a)
    return a.carregar()


def caminhos(r):
    base = f"{r['modelo']}/{r['alvo']}/{r['prompt']}_r{r['repeticao']}"
    return {"resposta": f"dados/respostas/{base}.json", "integrado": f"dados/logs/integracao/{base}.java",
            "codigo_extraido": f"dados/logs/integracao/{base}.codigo.java",
            "relatorio_integracao": f"dados/logs/integracao/{base}.integracao.tsv"}


def sortear():
    os.makedirs(INS, exist_ok=True); os.makedirs(VAL, exist_ok=True)
    df = classificacao_automatica()
    rng = np.random.default_rng(SEMENTE)
    apr = df[df.classe_auto.isin(["bem_sucedida", "sem_efeito"])]
    partes = []
    for _, g in apr.groupby(["modelo", "prompt"]):
        k = min(POR_ESTRATO, len(g))
        partes.append(g.iloc[rng.choice(len(g), size=k, replace=False)])
    am = pd.concat(partes)[["id", "modelo", "alvo", "prompt", "repeticao", "classe_auto"]].copy()
    am = am.iloc[rng.permutation(len(am))]  # ordem aleatória para os avaliadores
    for k, v in {k: [caminhos(r)[k] for _, r in am.iterrows()] for k in ("integrado", "resposta")}.items():
        am[k] = v
    am.to_csv(os.path.join(INS, "amostra.csv"), index=False)
    for av in ("A", "B"):
        f = am[["id", "alvo", "integrado"]].copy()
        for c in COLUNAS:
            f[c] = ""
        f.to_csv(os.path.join(INS, f"avaliador_{av}.csv"), index=False)
    print(f"inspeção: {len(am)} soluções ({am.groupby(['modelo', 'prompt']).size().to_dict()})")

    falhas = df[(df.classe_auto == "insegura") & (df.motivo_auto == "integracao")]
    integ = df[~((df.classe_auto == "insegura") & (df.motivo_auto == "integracao"))]
    v = pd.concat([falhas.iloc[rng.choice(len(falhas), size=min(40, len(falhas)), replace=False)],
                   integ.iloc[rng.choice(len(integ), size=min(20, len(integ)), replace=False)]])
    v = v[["id", "modelo", "alvo", "prompt", "repeticao", "classe_auto", "motivo_auto", "detalhe"]].copy()
    for k in ("resposta", "codigo_extraido", "integrado", "relatorio_integracao"):
        v[k] = [caminhos(r)[k] for _, r in v.iterrows()]
    v["decisao_do_script_correta"] = ""   # sim | nao
    v["observacao"] = ""
    v.to_csv(os.path.join(VAL, "amostra.csv"), index=False)
    print(f"validação da integração: {len(v)} respostas")


def kappa_cohen(a, b):
    a, b = pd.Series(a).astype(str).str.strip().str.lower(), pd.Series(b).astype(str).str.strip().str.lower()
    cats = sorted(set(a) | set(b))
    po = (a.values == b.values).mean()
    pe = sum((a == c).mean() * (b == c).mean() for c in cats)
    return (po - pe) / (1 - pe) if pe < 1 else float("nan"), po


def kappa():
    A = pd.read_csv(os.path.join(INS, "avaliador_A.csv")).set_index("id")
    B = pd.read_csv(os.path.join(INS, "avaliador_B.csv")).set_index("id").loc[A.index]
    linhas = [f"n = {len(A)}"]
    for c in ("comportamento_preservado", "qualidade_nomes"):
        k, po = kappa_cohen(A[c], B[c])
        linhas.append(f"{c}: kappa = {k:.3f}, concordância observada = {po:.3f}")
    # refatorações: kappa por tipo (presença/ausência), para os tipos citados por algum avaliador
    def conj(s): return set(x.strip().lower() for x in str(s).split(";") if x.strip() and x.strip() != "nan")
    tipos = sorted(set().union(*[conj(s) for s in A.refatoracoes], *[conj(s) for s in B.refatoracoes]))
    for t in tipos:
        k, po = kappa_cohen([t in conj(s) for s in A.refatoracoes], [t in conj(s) for s in B.refatoracoes])
        linhas.append(f"refatoração '{t}': kappa = {k:.3f}, concordância = {po:.3f}")
    open(os.path.join(INS, "kappa.txt"), "w", encoding="utf-8").write("\n".join(linhas) + "\n")
    print("\n".join(linhas))
    div = A.join(B, lsuffix="_A", rsuffix="_B")
    m = (div.comportamento_preservado_A.astype(str).str.lower() != div.comportamento_preservado_B.astype(str).str.lower()) | \
        (div.qualidade_nomes_A.astype(str) != div.qualidade_nomes_B.astype(str))
    div[m].to_csv(os.path.join(INS, "divergencias.csv"))


if __name__ == "__main__":
    {"sortear": sortear, "kappa": kappa}[sys.argv[1]]()
