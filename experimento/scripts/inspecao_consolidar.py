"""Consenso da inspeção manual, reclassificação e recálculo dos resultados (Etapa 5).

Uso: python inspecao_consolidar.py   (pasta de dados em DADOS_EXPERIMENTO; padrão: experimento/dados)
A pasta da inspeção é <dados>/inspecao, ou a indicada em INSPECAO; a classificação final vai para
<dados>/classificacao/final.csv, ou para o caminho indicado em FINAL_CSV.

Requer avaliador_A.xlsx, avaliador_B.xlsx e divergencias.xlsx com a coluna "consenso" preenchida.
  1. consenso.csv: para cada ficha e campo, o valor dos dois avaliadores quando concordam e o valor da
     coluna "consenso" de divergencias.xlsx quando discordam; com a chave anônima, volta ao id da resposta.
  2. Reclassifica como insegura/inspecao toda solução com comportamento_alterado = sim no consenso
     (Seção 3.5), por meio de 07_analise.carregar(); a classificação automática fica nas colunas
     classe_auto e motivo_auto de final.csv, e os arquivos de classificacao/automatica não são tocados.
  3. Refaz a análise de 07_analise.py com a classificação final (inspecao/analise_final/) e com a
     automática (inspecao/analise_automatica/), com o mesmo código, e compara os números.
  4. Grava inspecao/resultados.md com amostra, kappas, alterações de comportamento por condição e tipo,
     escopo indevido, refatorações por condição, qualidade dos nomes e os números do artigo que mudaram.
"""
import csv
import importlib.util
import math
import os
import sys

import pandas as pd
from openpyxl import load_workbook

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import inspecao_kappa as K  # noqa: E402

RAIZ = K.RAIZ
D, INS = K.D, K.INS
FINAL = os.path.abspath(os.environ.get("FINAL_CSV", os.path.join(D, "classificacao", "final.csv")))
CONDICOES = [("qwen3-8b", "generico", "Qwen3 genérico"), ("qwen3-8b", "especifico", "Qwen3 específico"),
             ("llama3.1-8b", "generico", "Llama genérico"), ("llama3.1-8b", "especifico", "Llama específico")]
NOMES_REF = {"ref_extrair_funcao": "Extrair Função", "ref_decompor_condicional": "Decompor Condicional",
             "ref_clausulas_de_guarda": "Substituir Condicional Aninhada por Cláusulas de Guarda",
             "ref_consolidar_condicional": "Consolidar Expressão Condicional",
             "ref_renomear_variavel": "Renomear Variável", "ref_alterar_declaracao": "Alterar Declaração de Função",
             "ref_substituir_laco": "Substituir Laço por Outra Estrutura",
             "ref_remover_codigo_morto": "Remover Código Morto ou Redundante", "ref_outra": "Outra"}
LIMIAR = {"cc": 10, "cog": 15, "ncss": 60}


def modulo_analise():
    spec = importlib.util.spec_from_file_location("analise07", os.path.join(RAIZ, "scripts", "07_analise.py"))
    a = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(a)
    return a


def consenso():
    A, B = K.ler_planilha("A"), K.ler_planilha("B")
    pend = K.pendencias(A, "A") + K.pendencias(B, "B")
    if pend:
        raise SystemExit(f"{len(pend)} pendências nas planilhas individuais; rode inspecao_kappa.py")
    ws = load_workbook(os.path.join(INS, "divergencias.xlsx"), data_only=True)["Divergências"]
    linhas = list(ws.iter_rows(values_only=True))
    cab = list(linhas[0])
    div = {}
    faltam = []
    for l in linhas[1:]:
        r = dict(zip(cab, ["" if v is None else str(v).strip() for v in l]))
        if not r["codigo"]:
            continue
        v = r["consenso"].lower() if r["campo"] in K.NOMINAIS else r["consenso"].replace(".0", "")
        if v not in K.VALORES[r["campo"]]:
            faltam.append((r["codigo"], r["campo"], r["consenso"]))
        div[(r["codigo"], r["campo"])] = (v, r["justificativa_consenso"])
    if faltam:
        raise SystemExit(f"consenso ausente ou inválido em {len(faltam)} linhas de divergencias.xlsx: {faltam[:10]}")
    chave = {r["codigo"]: r["id"] for r in csv.DictReader(open(os.path.join(INS, "chave_anonima.csv"), encoding="utf-8"))}
    # Fichas em que os dois avaliadores concordaram, mas que o consenso reviu por coerência com outra ficha
    # discutida (registro à parte, com justificativa; ver README).
    revisoes = {}
    arq_rev = os.path.join(INS, "revisoes_consenso.csv")
    if os.path.exists(arq_rev):
        for r in csv.DictReader(open(arq_rev, encoding="utf-8")):
            if r["campo"] not in K.CAMPOS or r["valor"] not in K.VALORES[r["campo"]] or not r["justificativa"].strip():
                raise SystemExit(f"revisão inválida em revisoes_consenso.csv: {r['codigo']} {r['campo']} {r['valor']}")
            revisoes.setdefault(r["codigo"], []).append((r["campo"], r["valor"], r["justificativa"].strip()))
    out = []
    for cod in A.index:
        m, alvo, pr, rep = chave[cod].split("|")
        r = {"codigo": cod, "id": chave[cod], "modelo": m, "alvo": alvo, "prompt": pr, "repeticao": int(rep[1:]),
             "pre_preenchida": A.loc[cod, "pre_preenchida"]}
        decididos, justific = [], []
        for c in K.CAMPOS:
            if A.loc[cod, c] == B.loc[cod, c]:
                r[c] = A.loc[cod, c]
            else:
                r[c], j = div[(cod, c)]
                decididos.append(c)
                if j:
                    justific.append(f"{c}: {j}")
        r["campos_decididos_em_consenso"] = ";".join(decididos)
        revistos = []
        for c, v, j in revisoes.get(cod, []):
            if (cod, c) in div:
                raise SystemExit(f"{cod} {c}: campo divergente deve ser resolvido em divergencias.xlsx, não como revisão")
            r[c] = v
            revistos.append(c)
            justific.append(f"{c} (revisão por coerência): {j}")
        r["campos_revistos_por_coerencia"] = ";".join(revistos)
        if r["comportamento_alterado"] == "sim" and r["tipo_alteracao"] == "não se aplica":
            raise SystemExit(f"{cod}: comportamento alterado sem tipo de alteração")
        desc = [x for x in (A.loc[cod, "descricao"], B.loc[cod, "descricao"]) if x] + justific
        r["descricao"] = " | ".join(desc)
        if "sim" in (r["comportamento_alterado"], r["escopo_indevido"]) and not r["descricao"]:
            raise SystemExit(f"{cod}: consenso com 'sim' sem descrição nem justificativa")
        outras = {x for x in (A.loc[cod, "ref_outra_qual"], B.loc[cod, "ref_outra_qual"]) if x}
        r["ref_outra_qual"] = " | ".join(sorted(outras)) if r["ref_outra"] == "sim" else ""
        out.append(r)
    cons = pd.DataFrame(out)
    cons.to_csv(os.path.join(INS, "consenso.csv"), index=False)
    return cons


def numeros(df, a, rotulo, pasta):
    """Roda a análise de 07 sobre df (com a classificação já aplicada) e devolve os números do artigo."""
    a.OUT = pasta
    a.saida.clear()
    os.makedirs(pasta, exist_ok=True)
    a.contagens(df)
    a.contexto(df)
    q1 = a.comparar_prompts(df, lambda d: d.classe == "bem_sucedida", "QP1_sucesso")
    q3 = a.comparar_prompts(df, lambda d: d.classe == "insegura", "QP3_insegura")
    v = a.qp2(df)
    t4, w4 = a.qp4(df)
    a.logs_compilacao(df)
    a.tamanho_vs_variacao(v)
    open(os.path.join(pasta, "resultados.txt"), "w", encoding="utf-8").write("\n".join(a.saida) + "\n")

    alvos = {r["alvo"]: r for r in csv.DictReader(open(os.path.join(D, "alvos", "alvos.csv"), encoding="utf-8"))}
    n = {}
    tot = len(df)
    for classe in ("bem_sucedida", "sem_efeito", "insegura"):
        k = int((df.classe == classe).sum())
        n[f"Total: {classe}"] = f"{k} ({100 * k / tot:.1f}%)"
    for m, p, nome in CONDICOES:
        g = df[(df.modelo == m) & (df.prompt == p)]
        for classe in ("bem_sucedida", "sem_efeito", "insegura"):
            k = int((g.classe == classe).sum())
            n[f"{nome}: {classe}"] = f"{k} ({100 * k / len(g):.1f}%)"
        for mot in ("integracao", "compilacao", "testes", "inspecao"):
            k = int(((g.classe == "insegura") & (g.motivo == mot)).sum())
            n[f"{nome}: insegura por {mot}"] = f"{k} ({100 * k / len(g):.1f}%)"
        bem = g[g.classe == "bem_sucedida"]
        n[f"{nome}: bem-sucedidas com piora na classe"] = int(bem.marcas.str.contains("piora_classe").sum())
        n[f"{nome}: bem-sucedidas com marca misto"] = int(bem.marcas.str.contains("misto").sum())
        estrito = 0
        for r in bem.itertuples():
            al = alvos[r.alvo]
            em = [k for k, f in (("cc", "alerta_cc"), ("cog", "alerta_cog"), ("ncss", "alerta_ncss")) if al[f] == "1"]
            estrito += all(getattr(r, f"{k}_depois") <= LIMIAR[k] for k in em)
        n[f"{nome}: critério estrito"] = estrito
        n[f"{nome}: soluções que preservam o comportamento (QP4)"] = int(g.classe.isin(["bem_sucedida", "sem_efeito"]).sum())
    for q, res in (("QP1 sucesso", q1), ("QP3 insegura", q3)):
        for chave_m, (orr, lo, hi, pv) in res["gee"].items():
            n[f"{q}: GEE {chave_m} OR (IC 95%), p"] = f"{orr:.2f} ({lo:.2f} a {hi:.2f}), p = {pv:.3g}"
        for m, w in res["wilcoxon"].items():
            n[f"{q}: Wilcoxon {m} médias gen/esp, dif (IC), W, p, r"] = (
                f"{w['media_generico']:.3f}/{w['media_especifico']:.3f}, {w['dif_media']:.3f} "
                f"({w['ic_inf']:.3f} a {w['ic_sup']:.3f}), W = {w['W']:.1f}, p = {w['p']:.3g}, r = {w['rank_bisserial']:.2f}")
    for (m, p), r in t4.iterrows():
        nome = next(x for mm, pp, x in CONDICOES if mm == m and pp == p)
        for col in ("d_cc", "d_cog", "d_ncss", "dc_cc", "dc_cog", "dc_ncss", "metodos_novos", "d_alertas_classe"):
            n[f"QP4 {nome}: {col} média (mediana)"] = f"{r[(col, 'mean')]:.2f} ({r[(col, 'median')]:g})"
    for w in w4:
        n[f"QP4 Wilcoxon {w['modelo']} {w['metrica']}: n, dif (IC), W, p, r"] = (
            f"{w['n_alvos']}, {w['dif_media']:.2f} ({w['ic_inf']:.2f} a {w['ic_sup']:.2f}), W = {w['W']:.1f}, "
            f"p = {w['p']:.3g}, r = {w['rank_bisserial']:.2f}")
    return n


def pct(k, n):
    return f"{k} ({100 * k / n:.0f}%)" if n else "0"


def auditoria_integracao():
    """Resumo da conferência manual da integração (Etapa 6), a partir de auditoria_integracao.xlsx."""
    arq = os.path.join(INS, "auditoria_integracao.xlsx")
    if not os.path.exists(arq):
        return []
    au = pd.read_excel(arq, sheet_name="Conferência", dtype=str).fillna("")
    au["decisao_correta"] = au.decisao_correta.str.strip().str.lower()
    if not au.decisao_correta.isin(["sim", "não"]).all():
        raise SystemExit("auditoria_integracao.xlsx: decisao_correta vazia ou inválida em "
                         f"{(~au.decisao_correta.isin(['sim', 'não'])).sum()} linhas")
    md = ["", "## Conferência manual da integração (amostra de 40 recusadas e 20 integradas)", "",
          "| Grupo | Decisão do script | Conferidas | Corretas |", "|---|---|---|---|"]
    au["decisao"] = au.decisao_do_script + au.detalhe.map(lambda d: f" ({d})" if d else "")
    for (gr, dec), g in au.groupby(["grupo", "decisao"]):
        md.append(f"| {gr} | {dec} | {len(g)} | {(g.decisao_correta == 'sim').sum()} |")
    for gr, g in au.groupby("grupo"):
        md.append(f"| {gr} | total | {len(g)} | {(g.decisao_correta == 'sim').sum()} |")
    md.append(f"| total | | {len(au)} | {(au.decisao_correta == 'sim').sum()} |")
    erradas = au[au.decisao_correta == "não"]
    if len(erradas):
        md += ["", "Decisões consideradas incorretas:", ""]
        md += [f"- {r.codigo} ({r.id}; {r.decisao}): {r.observacao}" for r in erradas.itertuples()]
    return md


def main():
    cons = consenso()
    a = modulo_analise()
    df_auto = a.carregar(usar_inspecao=False)
    df_final = a.carregar(usar_inspecao=True)
    assert (df_final.classe_auto == df_auto.classe_auto).all()
    os.makedirs(os.path.dirname(FINAL), exist_ok=True)
    df_final.rename(columns={"classe": "classe_final", "motivo": "motivo_final"}).to_csv(FINAL, index=False)
    antes = numeros(df_auto, a, "automática", os.path.join(INS, "analise_automatica"))
    depois = numeros(df_final, a, "final", os.path.join(INS, "analise_final"))

    md = ["# Resultados da inspeção manual", ""]
    md += ["## Amostra", "", "| Condição | Fichas | Bem-sucedidas (automática) | Sem efeito (automática) |", "|---|---|---|---|"]
    for m, p, nome in CONDICOES:
        g = cons[(cons.modelo == m) & (cons.prompt == p)]
        auto = df_auto.set_index("id").loc[g.id, "classe_auto"]
        md.append(f"| {nome} | {len(g)} | {(auto == 'bem_sucedida').sum()} | {(auto == 'sem_efeito').sum()} |")
    md += ["", f"Total: {len(cons)} fichas; pré-preenchidas (só comentários e espaços): "
               f"{(cons.pre_preenchida == 'sim').sum()}.", ""]
    md += ["## Concordância entre os avaliadores (antes do consenso)", ""]
    kp = pd.read_csv(os.path.join(INS, "kappa.csv"))
    md += ["| Campo | Conjunto | n | kappa | Concordância bruta |", "|---|---|---|---|---|"]
    for r in kp.itertuples():
        k = "indefinido" if isinstance(r.kappa, float) and math.isnan(r.kappa) else f"{r.kappa:.3f}"
        md.append(f"| {r.campo} ({r.tipo}) | {r.conjunto} | {r.n} | {k} | {100 * r.concordancia_bruta:.1f}% |")
    md += ["", f"Campos divergentes resolvidos em consenso: {(cons.campos_decididos_em_consenso != '').sum()} fichas, "
               f"{cons.campos_decididos_em_consenso.str.split(';').map(lambda x: len([c for c in x if c])).sum()} campos."]
    rev = cons[cons.campos_revistos_por_coerencia != ""]
    if len(rev):
        md += ["", "Fichas concordantes revistas no consenso por coerência com outra ficha (revisoes_consenso.csv): "
               + "; ".join(f"{r.codigo} ({r.campos_revistos_por_coerencia})" for r in rev.itertuples()) + "."]
    md += ["", "## Comportamento alterado e escopo indevido (consenso)", "",
           "| Condição | Fichas | Comportamento alterado | Escopo indevido |", "|---|---|---|---|"]
    for m, p, nome in CONDICOES:
        g = cons[(cons.modelo == m) & (cons.prompt == p)]
        md.append(f"| {nome} | {len(g)} | {pct((g.comportamento_alterado == 'sim').sum(), len(g))} | "
                  f"{pct((g.escopo_indevido == 'sim').sum(), len(g))} |")
    md.append(f"| Total | {len(cons)} | {pct((cons.comportamento_alterado == 'sim').sum(), len(cons))} | "
              f"{pct((cons.escopo_indevido == 'sim').sum(), len(cons))} |")
    alt = cons[cons.comportamento_alterado == "sim"]
    classe_amostra = df_auto.set_index("id").loc[cons.id, "classe_auto"].values
    md += ["", "Por classificação automática:", ""]
    for c in ("bem_sucedida", "sem_efeito"):
        n = (classe_amostra == c).sum()
        k = ((classe_amostra == c) & (cons.comportamento_alterado == "sim").values).sum()
        md.append(f"- {c}: {k} de {n} com comportamento alterado")
    md += ["", "Por tipo de alteração:", ""]
    for t, k in alt.tipo_alteracao.value_counts().items():
        md.append(f"- {t}: {k}")
    if len(alt):
        md += ["", "Soluções com comportamento alterado:", ""]
        auto = df_auto.set_index("id")
        for r in alt.itertuples():
            md.append(f"- {r.codigo} ({r.id}; automática: {auto.loc[r.id, 'classe_auto']}; {r.tipo_alteracao}): {r.descricao}")
    md += ["", "## Refatorações aplicadas (consenso)", "",
           "| Refatoração | " + " | ".join(x for _, _, x in CONDICOES) + " | Total |",
           "|---|" + "---|" * (len(CONDICOES) + 1)]
    for c, nome in NOMES_REF.items():
        cel = []
        for m, p, _ in CONDICOES:
            g = cons[(cons.modelo == m) & (cons.prompt == p)]
            cel.append(pct((g[c] == "sim").sum(), len(g)))
        md.append(f"| {nome} | " + " | ".join(cel) + f" | {pct((cons[c] == 'sim').sum(), len(cons))} |")
    nenhuma = (cons[list(NOMES_REF)] == "não").all(axis=1)
    cel = [pct(nenhuma[(cons.modelo == m) & (cons.prompt == p)].sum(), ((cons.modelo == m) & (cons.prompt == p)).sum())
           for m, p, _ in CONDICOES]
    md.append("| Nenhuma | " + " | ".join(cel) + f" | {pct(nenhuma.sum(), len(cons))} |")
    outras = cons.loc[cons.ref_outra == "sim", "ref_outra_qual"]
    if len(outras):
        md += ["", "Outras refatorações citadas: " + "; ".join(outras)]
    md += ["", "## Qualidade dos nomes (consenso)", "",
           "| Condição | 1 (piores) | 2 (equivalentes) | 3 (mais claros) |", "|---|---|---|---|"]
    for m, p, nome in CONDICOES:
        g = cons[(cons.modelo == m) & (cons.prompt == p)]
        md.append(f"| {nome} | " + " | ".join(pct((g.qualidade_nomes.astype(str) == v).sum(), len(g))
                                               for v in ("1", "2", "3")) + " |")
    md += auditoria_integracao()
    md += ["", "## Números do artigo que dependem da classificação", "",
           "Calculados pelo mesmo código (07_analise.py) com a classificação automática e com a final. "
           "Saídas completas em analise_automatica/ e analise_final/.", "",
           "| Número | Automática | Final | Mudou |", "|---|---|---|---|"]
    for k in antes:
        md.append(f"| {k} | {antes[k]} | {depois.get(k, '')} | {'**sim**' if antes[k] != depois.get(k) else ''} |")
    open(os.path.join(INS, "resultados.md"), "w", encoding="utf-8").write("\n".join(md) + "\n")
    mudaram = sum(antes[k] != depois.get(k) for k in antes)
    print(f"consenso.csv: {len(cons)} fichas; comportamento alterado: {(cons.comportamento_alterado == 'sim').sum()}; "
          f"final.csv: {FINAL}; números que mudaram: {mudaram} de {len(antes)}")


if __name__ == "__main__":
    main()
