"""Análise dos resultados. Executar com o Python do ambiente virtual (.venv): python scripts/07_analise.py

Lê a classificação automática, aplica as decisões da inspeção manual (se houver
dados/classificacao/inspecao/consenso.csv) e grava:
  dados/classificacao/final.csv     uma linha por resposta, com a classificação final e o motivo
  dados/analise/*.csv               tabelas usadas no artigo
  dados/analise/resultados.txt      todos os números relatados, com o teste e o n de cada um

Decisões de análise (fixadas antes de ver os dados):
  * Unidade amostral: o alvo. As cinco repetições de um alvo não são independentes.
  * QP1/QP3: GEE logística (ligação logit, correlação intercambiável, agrupamento por alvo) com
    prompt, modelo e interação; razões de chances com IC 95% robusto. Complementarmente, por modelo,
    Wilcoxon pareado por alvo sobre a proporção de sucesso (específico - genérico), p exato,
    correlação rank-bisserial e IC 95% bootstrap por alvo (10.000 reamostragens, semente 20261205)
    para a diferença média de proporções.
  * QP2: soluções distintas contadas em TODAS as respostas que contêm código, após normalização
    (remoção de comentários e espaços); amplitude e coeficiente de variação das métricas calculados
    apenas nas respostas aprovadas nos testes (únicas com métricas), em combinações com >= 2 aprovadas.
  * QP4: por alvo e prompt, variação média das métricas do método nas soluções que preservam o
    comportamento (bem-sucedidas e sem efeito); Wilcoxon pareado por alvo, por modelo, nos alvos com
    ao menos uma solução preservada nos dois prompts.
"""
import glob
import gzip
import json
import os
import re

import numpy as np
import pandas as pd
from scipy import stats
import statsmodels.api as sm
import statsmodels.formula.api as smf

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
D = os.path.abspath(os.environ.get("DADOS_EXPERIMENTO", os.path.join(RAIZ, "dados")))
OUT = os.path.join(D, "analise")
SEMENTE = 20261205
saida = []


def rel(txt=""):
    saida.append(txt)
    print(txt)


def carregar(usar_inspecao=True):
    linhas = []
    for arq in sorted(glob.glob(os.path.join(D, "classificacao", "automatica", "*", "*", "*.json"))):
        c = json.load(open(arq, encoding="utf-8"))
        met = c.get("metricas") or {}
        a, d = met.get("metodo_antes", {}), met.get("metodo_depois", {})
        ca, cd = met.get("classe_antes", {}), met.get("classe_depois", {})
        linhas.append({
            "id": c["id"], "modelo": c["modelo"], "alvo": c["alvo"], "prompt": c["prompt"],
            "repeticao": c["repeticao"], "semente": c["semente"], "stop_type": c["stop_type"],
            "tokens_prompt": c["tokens_prompt"], "tokens_resposta": c["tokens_resposta"],
            "extracao": c.get("extracao"), "classe_auto": c["classe"], "motivo_auto": c.get("motivo", ""),
            "detalhe": json.dumps(c.get("detalhe", ""), ensure_ascii=False)[:500],
            "metodos_novos": (c.get("integracao") or {}).get("metodos_novos"),
            "marcas": ";".join(c.get("marcas", [])),
            **{f"{k}_antes": a.get(k) for k in ("cc", "cog", "ncss")},
            **{f"{k}_depois": d.get(k) for k in ("cc", "cog", "ncss")},
            **{f"classe_{k}_antes": ca.get(k) for k in ("soma_cc", "soma_cog", "soma_ncss", "alertas_projeto")},
            **{f"classe_{k}_depois": cd.get(k) for k in ("soma_cc", "soma_cog", "soma_ncss", "alertas_projeto")},
            "criados_com_alerta": sum(1 for m in met.get("criados", []) if m["alertas"]),
        })
    df = pd.DataFrame(linhas)
    df["classe"], df["motivo"] = df["classe_auto"], df["motivo_auto"]
    df["inspecionada"] = False
    if usar_inspecao:
        aplicar_consenso(df)
    return df


def aplicar_consenso(df):
    """Reclassifica como insegura/inspecao as soluções com comportamento alterado no consenso da inspeção
    (<dados>/inspecao/consenso.csv, gerado por inspecao_consolidar.py). A classificação automática
    continua nas colunas classe_auto e motivo_auto."""
    cons = os.path.join(os.environ.get("INSPECAO", os.path.join(D, "inspecao")), "consenso.csv")
    if not os.path.exists(cons):
        return df
    ins = pd.read_csv(cons, dtype=str).fillna("")
    for _, r in ins.iterrows():
        i = df.index[df["id"] == r["id"]]
        assert len(i) == 1, r["id"]
        df.loc[i, "inspecionada"] = True
        if r["comportamento_alterado"].strip().lower() == "sim":
            df.loc[i, "classe"], df.loc[i, "motivo"] = "insegura", "inspecao"
    return df


def normalizar(cod):
    cod = re.sub(r"/\*.*?\*/", "", cod, flags=re.S)
    cod = re.sub(r"//[^\n]*", "", cod)
    return re.sub(r"\s+", "", cod)


def contagens(df):
    rel("== Panorama (contagens absolutas e percentuais por condição)")
    t = df.groupby(["modelo", "prompt", "classe"]).size().unstack(fill_value=0)
    t["total"] = t.sum(axis=1)
    rel(t.to_string())
    m = df[df.classe == "insegura"].groupby(["modelo", "prompt", "motivo"]).size().unstack(fill_value=0)
    rel("\n== Inseguras por motivo")
    rel(m.to_string())
    t.to_csv(os.path.join(OUT, "distribuicao.csv"))
    m.to_csv(os.path.join(OUT, "inseguras_motivo.csv"))
    rel(f"\nTotal de respostas: {len(df)}; inspecionadas: {int(df.inspecionada.sum())}")


def bootstrap_dif(dif, n=10000):
    rng = np.random.default_rng(SEMENTE)
    dif = np.asarray(dif)
    medias = rng.choice(dif, size=(n, len(dif)), replace=True).mean(axis=1)
    return np.percentile(medias, [2.5, 97.5])


def rank_bisserial(dif):
    dif = np.asarray([x for x in dif if x != 0])
    if len(dif) == 0:
        return float("nan")
    r = stats.rankdata(np.abs(dif))
    return (r[dif > 0].sum() - r[dif < 0].sum()) / r.sum()


def comparar_prompts(df, desfecho, rotulo):
    """Imprime e grava os resultados; devolve {'gee': {modelo: (OR, ic_inf, ic_sup, p)}, 'wilcoxon': {...}}."""
    out = {"gee": {}, "wilcoxon": {}}
    rel(f"\n== {rotulo}: GEE logística agrupada por alvo")
    d = df.copy()
    d["y"] = desfecho(d).astype(int)
    d["especifico"] = (d.prompt == "especifico").astype(int)
    d["llama"] = (d.modelo == "llama3.1-8b").astype(int)
    d = d.sort_values("alvo")
    try:
        g = smf.gee("y ~ especifico * llama", groups="alvo", data=d, family=sm.families.Binomial(),
                    cov_struct=sm.cov_struct.Exchangeable()).fit()
        res = pd.DataFrame({"coef": g.params, "OR": np.exp(g.params), "IC95_inf": np.exp(g.conf_int()[0]),
                            "IC95_sup": np.exp(g.conf_int()[1]), "p": g.pvalues})
        rel(res.to_string(float_format=lambda x: f"{x:.4g}"))
        for modelo, termo in (("qwen3-8b", "especifico"), ("llama3.1-8b", None)):
            if termo is None:
                # efeito do prompt no Llama = especifico + especifico:llama
                L = np.zeros(len(g.params)); L[list(g.params.index).index("especifico")] = 1
                L[list(g.params.index).index("especifico:llama")] = 1
                t = g.t_test(L)
                est, ci, p = float(t.effect[0]), t.conf_int()[0], float(t.pvalue)
            else:
                est, ci, p = g.params[termo], g.conf_int().loc[termo].values, g.pvalues[termo]
            out["gee"][modelo] = (float(np.exp(est)), float(np.exp(ci[0])), float(np.exp(ci[1])), float(p))
            rel(f"  {modelo}: OR específico vs genérico = {np.exp(est):.3f} "
                f"(IC 95% {np.exp(ci[0]):.3f} a {np.exp(ci[1]):.3f}), p = {p:.4g}")
        out["gee"]["llama_vs_qwen_generico"] = (float(res.loc["llama", "OR"]), float(res.loc["llama", "IC95_inf"]),
                                                 float(res.loc["llama", "IC95_sup"]), float(res.loc["llama", "p"]))
        res.to_csv(os.path.join(OUT, f"gee_{rotulo}.csv"))
    except Exception as e:
        rel(f"  GEE não convergiu: {e!r}")

    rel(f"-- {rotulo}: Wilcoxon pareado por alvo (proporção nas 5 repetições, específico - genérico)")
    linhas = []
    for modelo, dm in d.groupby("modelo"):
        p = dm.groupby(["alvo", "prompt"])["y"].mean().unstack()
        dif = (p["especifico"] - p["generico"]).dropna()
        nz = dif[dif != 0]
        if len(nz) == 0:
            rel(f"  {modelo}: todas as diferenças são nulas"); continue
        w = stats.wilcoxon(dif, zero_method="wilcox", method="auto")
        ci = bootstrap_dif(dif)
        rb = rank_bisserial(dif)
        rel(f"  {modelo}: n alvos = {len(dif)} (não nulos {len(nz)}); média genérico = {p['generico'].mean():.3f}, "
            f"específico = {p['especifico'].mean():.3f}; diferença média = {dif.mean():.3f} "
            f"(IC 95% bootstrap {ci[0]:.3f} a {ci[1]:.3f}); W = {w.statistic:.1f}, p = {w.pvalue:.4g}; "
            f"rank-bisserial = {rb:.3f}")
        linhas.append({"modelo": modelo, "n_alvos": len(dif), "n_nao_nulos": len(nz), "dif_media": dif.mean(),
                       "ic_inf": ci[0], "ic_sup": ci[1], "W": w.statistic, "p": w.pvalue, "rank_bisserial": rb,
                       "media_generico": p["generico"].mean(), "media_especifico": p["especifico"].mean()})
        out["wilcoxon"][modelo] = linhas[-1]
    pd.DataFrame(linhas).to_csv(os.path.join(OUT, f"wilcoxon_{rotulo}.csv"), index=False)
    return out


def qp2(df):
    rel("\n== QP2: variação entre as cinco repetições de cada combinação (alvo, modelo, prompt)")
    rel("   Soluções distintas: todas as respostas com código extraído. Amplitude e CV: só aprovadas nos testes.")
    cods = {}
    for arq in glob.glob(os.path.join(D, "logs", "integracao", "*", "*", "*.codigo.java")):
        partes = os.path.relpath(arq, os.path.join(D, "logs", "integracao")).replace("\\", "/").split("/")
        prompt, rep = partes[2][:-len(".codigo.java")].rsplit("_r", 1)
        cods[(partes[0], partes[1], prompt, int(rep))] = normalizar(open(arq, encoding="utf-8").read())
    df = df.copy()
    df["codigo_norm"] = [cods.get((r.modelo, r.alvo, r.prompt, r.repeticao), "") for r in df.itertuples()]
    linhas = []
    for (modelo, alvo, prompt), g in df.groupby(["modelo", "alvo", "prompt"]):
        com = g[g.codigo_norm != ""]
        apr = g[g.cc_depois.notna()]
        l = {"modelo": modelo, "alvo": alvo, "prompt": prompt, "n_com_codigo": len(com),
             "distintas": com.codigo_norm.nunique(), "n_aprovadas": len(apr),
             "n_sucesso": int((g.classe == "bem_sucedida").sum()),
             "metodos_novos_medio": g.metodos_novos.mean()}
        for k in ("cc", "cog", "ncss"):
            v = apr[f"{k}_depois"].astype(float)
            l[f"amplitude_{k}"] = v.max() - v.min() if len(v) >= 2 else np.nan
            l[f"cv_{k}"] = v.std(ddof=1) / v.mean() if len(v) >= 2 and v.mean() > 0 else np.nan
        linhas.append(l)
    v = pd.DataFrame(linhas)
    v.to_csv(os.path.join(OUT, "qp2_variacao.csv"), index=False)
    rel(v.groupby(["modelo", "prompt"])[["distintas", "n_aprovadas", "amplitude_cc", "cv_cc", "cv_cog", "cv_ncss"]]
        .agg(["mean", "median", "count"]).round(3).to_string())
    rel("-- soluções distintas, específico - genérico, Wilcoxon pareado por alvo")
    for modelo, g in v.groupby("modelo"):
        p = g.pivot(index="alvo", columns="prompt", values="distintas").dropna()
        dif = p["especifico"] - p["generico"]
        if (dif != 0).any():
            w = stats.wilcoxon(dif)
            rel(f"  {modelo}: n = {len(dif)}, mediana genérico = {p['generico'].median()}, específico = "
                f"{p['especifico'].median()}, p = {w.pvalue:.4g}, rank-bisserial = {rank_bisserial(dif):.3f}")
    return v


def qp4(df):
    rel("\n== QP4: variação das métricas do método nas soluções que preservam o comportamento")
    p = df[df.classe.isin(["bem_sucedida", "sem_efeito"])].copy()
    for k in ("cc", "cog", "ncss"):
        p[f"d_{k}"] = p[f"{k}_depois"].astype(float) - p[f"{k}_antes"].astype(float)
        p[f"dc_{k}"] = p[f"classe_soma_{k}_depois"].astype(float) - p[f"classe_soma_{k}_antes"].astype(float)
    p["d_alertas_classe"] = p.classe_alertas_projeto_depois - p.classe_alertas_projeto_antes
    tabela = p.groupby(["modelo", "prompt"])[["d_cc", "d_cog", "d_ncss", "dc_cc", "dc_cog", "dc_ncss",
                                              "metodos_novos", "d_alertas_classe"]].agg(["mean", "median", "count"])
    rel(tabela.round(2).to_string())
    p.to_csv(os.path.join(OUT, "qp4_solucoes_preservadas.csv"), index=False)
    linhas = []
    for modelo, g in p.groupby("modelo"):
        for k in ("cc", "cog", "ncss"):
            m = g.groupby(["alvo", "prompt"])[f"d_{k}"].mean().unstack()
            if not {"generico", "especifico"} <= set(m.columns):
                continue
            m = m.dropna()
            dif = m["especifico"] - m["generico"]
            if len(dif) == 0 or not (dif != 0).any():
                continue
            w = stats.wilcoxon(dif)
            ci = bootstrap_dif(dif)
            rel(f"  {modelo} {k}: n alvos = {len(dif)}; variação média genérico = {m['generico'].mean():.2f}, "
                f"específico = {m['especifico'].mean():.2f}; W = {w.statistic:.1f}, p = {w.pvalue:.4g}; "
                f"rank-bisserial = {rank_bisserial(dif):.3f}; dif. média {dif.mean():.2f} (IC 95% {ci[0]:.2f} a {ci[1]:.2f})")
            linhas.append({"modelo": modelo, "metrica": k, "n_alvos": len(dif), "W": w.statistic, "p": w.pvalue,
                           "rank_bisserial": rank_bisserial(dif), "dif_media": dif.mean(), "ic_inf": ci[0], "ic_sup": ci[1]})
    pd.DataFrame(linhas).to_csv(os.path.join(OUT, "qp4_wilcoxon.csv"), index=False)
    return tabela, linhas


def logs_compilacao(df):
    rel("\n== Falhas de compilação a partir dos logs")
    linhas = []
    for r in df[(df.classe == "insegura") & (df.motivo == "compilacao")].itertuples():
        arq = os.path.join(D, "logs", "solucoes", r.modelo, r.alvo, f"{r.prompt}_r{r.repeticao}.log.gz")
        log = gzip.open(arq, "rt", encoding="utf-8").read() if os.path.exists(arq) else ""
        erros = re.findall(r"\[ERROR\] (?:[A-Za-z]:)?[/\\][^\n]+\.java:\[\d+,\d+\] ([^\n]+)", log)
        linhas.append({"id": r.id, "modelo": r.modelo, "prompt": r.prompt,
                       "simbolo_inexistente": int(any("cannot find symbol" in e for e in erros)),
                       "java8": int(bool(re.search(r"not supported in -source 8|Undefined reference|"
                                                   r"cannot find symbol\s*\n[^\n]*symbol:\s*class var", log))
                                    or any("static" in e and ("inner" in e or "enum" in e) for e in erros)),
                       "n_erros": len(erros), "primeiro_erro": erros[0] if erros else ""})
    c = pd.DataFrame(linhas)
    if len(c):
        rel(c.groupby(["modelo", "prompt"])[["simbolo_inexistente", "java8"]].agg(["sum", "count"]).to_string())
    c.to_csv(os.path.join(OUT, "falhas_compilacao.csv"), index=False)
    rel("\n== Extrações de método (métodos novos integrados) por condição, respostas integradas")
    rel(df[df.metodos_novos.notna()].groupby(["modelo", "prompt"]).metodos_novos
        .agg(["sum", "mean", lambda s: int((s > 0).sum()), "count"]).round(2).to_string())


def contexto(df):
    rel("\n== Contexto e truncamento")
    rel(df.groupby(["modelo", "prompt"]).agg(tokens_prompt_max=("tokens_prompt", "max"),
                                             tokens_resposta_max=("tokens_resposta", "max"),
                                             truncadas=("stop_type", lambda s: int((s == "limit").sum())),
                                             n=("id", "count")).to_string())
    rel(df.stop_type.value_counts().to_string())


def tamanho_vs_variacao(v):
    rel("\n== Relação entre tamanho/complexidade inicial e variação (Spearman, por modelo e prompt)")
    alvos = pd.read_csv(os.path.join(D, "alvos", "alvos.csv"))[["alvo", "cc", "cog", "ncss"]]
    m = v.merge(alvos, on="alvo")
    for (modelo, prompt), g in m.groupby(["modelo", "prompt"]):
        for x in ("ncss", "cc"):
            for y in ("distintas", "cv_ncss", "n_sucesso"):
                gg = g[[x, y]].dropna()
                if len(gg) > 3:
                    r = stats.spearmanr(gg[x], gg[y])
                    rel(f"  {modelo} {prompt}: {x} inicial x {y}: rho = {r.statistic:.3f}, p = {r.pvalue:.4g}, n = {len(gg)}")


def main():
    os.makedirs(OUT, exist_ok=True)
    df = carregar()
    df.to_csv(os.path.join(D, "classificacao", "final.csv"), index=False)
    contagens(df)
    contexto(df)
    comparar_prompts(df, lambda d: d.classe == "bem_sucedida", "QP1_sucesso")
    comparar_prompts(df, lambda d: d.classe == "insegura", "QP3_insegura")
    v = qp2(df)
    qp4(df)
    logs_compilacao(df)
    tamanho_vs_variacao(v)
    open(os.path.join(OUT, "resultados.txt"), "w", encoding="utf-8").write("\n".join(saida) + "\n")


if __name__ == "__main__":
    main()
