"""Concordância entre os dois avaliadores da inspeção manual e planilha de divergências (Etapa 4).

Uso: python inspecao_kappa.py     (pasta de dados em DADOS_EXPERIMENTO; padrão: experimento/dados)
A pasta da inspeção é <dados>/inspecao, ou a indicada em INSPECAO.

Lê avaliador_A.xlsx e avaliador_B.xlsx (aba "Avaliação") e:
  1. confere o preenchimento: comportamento_alterado, tipo_alteracao, escopo_indevido, as nove colunas de
     refatoração e qualidade_nomes são obrigatórias; descricao é obrigatória se comportamento_alterado
     ou escopo_indevido for "sim"; ref_outra_qual, se ref_outra for "sim". Havendo pendências, lista-as
     em pendencias.csv e para, sem calcular a concordância;
  2. calcula o kappa de Cohen (não ponderado) de comportamento_alterado, tipo_alteracao, escopo_indevido
     e de cada refatoração, e o kappa ponderado quadrático de qualidade_nomes, com a concordância bruta,
     em todas as fichas e excluídas as fichas pré-preenchidas (que concordam por construção);
  3. grava kappa.csv e kappa.txt;
  4. grava divergencias.xlsx: uma linha por ficha e campo em que os avaliadores discordaram, com as duas
     respostas lado a lado, as descrições dos dois e a coluna "consenso" vazia.
"""
import csv
import os

import numpy as np
import pandas as pd
from openpyxl import Workbook, load_workbook
from openpyxl.styles import Alignment, Font, PatternFill
from openpyxl.worksheet.datavalidation import DataValidation

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
D = os.path.abspath(os.environ.get("DADOS_EXPERIMENTO", os.path.join(RAIZ, "dados")))
INS = os.path.abspath(os.environ.get("INSPECAO", os.path.join(D, "inspecao")))

REFS = ["ref_extrair_funcao", "ref_decompor_condicional", "ref_clausulas_de_guarda", "ref_consolidar_condicional",
        "ref_renomear_variavel", "ref_alterar_declaracao", "ref_substituir_laco", "ref_remover_codigo_morto",
        "ref_outra"]
NOMINAIS = ["comportamento_alterado", "tipo_alteracao", "escopo_indevido"] + REFS
ORDINAL = "qualidade_nomes"
CAMPOS = NOMINAIS + [ORDINAL]
VALORES = {c: {"sim", "não"} for c in ["comportamento_alterado", "escopo_indevido"] + REFS}
VALORES["tipo_alteracao"] = {"ordem de efeitos colaterais", "tratamento de nulos", "exceções lançadas",
                             "valor de retorno", "outro", "não se aplica"}
VALORES[ORDINAL] = {"1", "2", "3"}


def ler_planilha(av):
    ws = load_workbook(os.path.join(INS, f"avaliador_{av}.xlsx"), data_only=True)["Avaliação"]
    linhas = list(ws.iter_rows(values_only=True))
    cab = [str(c) for c in linhas[0]]
    df = pd.DataFrame(linhas[1:], columns=cab)
    df = df[df.codigo.notna()].copy()
    for c in df.columns:
        df[c] = df[c].map(lambda v: "" if v is None or (isinstance(v, float) and np.isnan(v)) else str(v).strip())
    df[ORDINAL] = df[ORDINAL].str.replace(r"\.0$", "", regex=True)
    for c in NOMINAIS:
        df[c] = df[c].str.lower()
    return df.set_index("codigo")


def pendencias(df, av):
    out = []
    for cod, r in df.iterrows():
        for c in CAMPOS:
            if r[c] == "":
                out.append((av, cod, c, "vazio"))
            elif r[c] not in VALORES[c]:
                out.append((av, cod, c, f"valor fora da lista: {r[c]!r}"))
        if "sim" in (r["comportamento_alterado"], r["escopo_indevido"]) and r["descricao"] == "":
            out.append((av, cod, "descricao", "obrigatória quando há 'sim' em comportamento ou escopo"))
        if r["ref_outra"] == "sim" and r["ref_outra_qual"] == "":
            out.append((av, cod, "ref_outra_qual", "obrigatória quando ref_outra = sim"))
        if r["comportamento_alterado"] == "não" and r["tipo_alteracao"] not in ("", "não se aplica"):
            out.append((av, cod, "tipo_alteracao", "deve ser 'não se aplica' quando comportamento_alterado = não"))
        if r["comportamento_alterado"] == "sim" and r["tipo_alteracao"] == "não se aplica":
            out.append((av, cod, "tipo_alteracao", "escolha o tipo quando comportamento_alterado = sim"))
    return out


def kappa_cohen(a, b):
    a, b = np.asarray(a), np.asarray(b)
    po = float((a == b).mean())
    cats = sorted(set(a) | set(b))
    pe = float(sum((a == c).mean() * (b == c).mean() for c in cats))
    return ((po - pe) / (1 - pe) if pe < 1 else float("nan")), po


def kappa_quadratico(a, b, cats=("1", "2", "3")):
    a, b = np.asarray(a), np.asarray(b)
    k = len(cats)
    idx = {c: i for i, c in enumerate(cats)}
    o = np.zeros((k, k))
    for x, y in zip(a, b):
        o[idx[x], idx[y]] += 1
    o /= o.sum()
    e = np.outer(o.sum(axis=1), o.sum(axis=0))
    w = np.array([[(i - j) ** 2 for j in range(k)] for i in range(k)]) / (k - 1) ** 2
    den = (w * e).sum()
    return (1 - (w * o).sum() / den if den > 0 else float("nan")), float((a == b).mean())


def concordancia(A, B, cods):
    linhas = []
    for c in CAMPOS:
        a, b = A.loc[cods, c].values, B.loc[cods, c].values
        k, po = kappa_quadratico(a, b) if c == ORDINAL else kappa_cohen(a, b)
        linhas.append({"campo": c, "tipo": "ponderado quadrático" if c == ORDINAL else "Cohen",
                       "n": len(cods), "kappa": k, "concordancia_bruta": po,
                       "sim_A": int((a == "sim").sum()) if c in VALORES and "sim" in VALORES[c] else "",
                       "sim_B": int((b == "sim").sum()) if c in VALORES and "sim" in VALORES[c] else ""})
    return linhas


def main():
    A, B = ler_planilha("A"), ler_planilha("B")
    assert list(A.index) == list(B.index), "as planilhas não têm as mesmas fichas na mesma ordem"
    pend = pendencias(A, "A") + pendencias(B, "B")
    with open(os.path.join(INS, "pendencias.csv"), "w", encoding="utf-8", newline="") as f:
        w = csv.writer(f, lineterminator="\n")
        w.writerow(["avaliador", "codigo", "campo", "problema"])
        w.writerows(pend)
    if pend:
        print(f"{len(pend)} pendências de preenchimento (ver pendencias.csv); a concordância não foi calculada.")
        for p in pend[:30]:
            print("  ", *p)
        raise SystemExit(1)

    todas = list(A.index)
    pre = [c for c in todas if A.loc[c, "pre_preenchida"] == "sim"]
    sem_pre = [c for c in todas if c not in pre]
    res = []
    for rotulo, cods in (("todas as fichas", todas), ("sem as pré-preenchidas", sem_pre)):
        for l in concordancia(A, B, cods):
            res.append({"conjunto": rotulo, **l})
    df = pd.DataFrame(res)
    df.to_csv(os.path.join(INS, "kappa.csv"), index=False)
    txt = [f"Fichas: {len(todas)}; pré-preenchidas: {len(pre)}", ""]
    for rotulo, g in df.groupby("conjunto", sort=False):
        txt.append(f"== {rotulo} (n = {g.n.iloc[0]})")
        for r in g.itertuples():
            txt.append(f"  {r.campo:28s} kappa {r.tipo:22s} = {r.kappa:7.3f}   concordância bruta = "
                       f"{r.concordancia_bruta:.1%}" + (f"   'sim': A={r.sim_A}, B={r.sim_B}" if r.sim_A != "" else ""))
        txt.append("")
    txt.append("kappa = nan: as duas avaliações usaram uma única categoria (concordância esperada igual a 1).")
    open(os.path.join(INS, "kappa.txt"), "w", encoding="utf-8").write("\n".join(txt) + "\n")
    print("\n".join(txt))

    wb = Workbook()
    ws = wb.active
    ws.title = "Divergências"
    cab = ["codigo", "ficha", "campo", "avaliador_A", "avaliador_B", "descricao_A", "descricao_B",
           "observacoes_A", "observacoes_B", "consenso", "justificativa_consenso"]
    ws.append(cab)
    for c in ws[1]:
        c.font = Font(bold=True)
    amarelo = PatternFill("solid", fgColor="FFF2CC")
    n = 0
    for cod in todas:
        for c in CAMPOS:
            if A.loc[cod, c] != B.loc[cod, c]:
                ws.append([cod, cod, c, A.loc[cod, c], B.loc[cod, c], A.loc[cod, "descricao"],
                           B.loc[cod, "descricao"], A.loc[cod, "observacoes"], B.loc[cod, "observacoes"], "", ""])
                ws.cell(ws.max_row, 2).hyperlink = f"fichas/{cod}.html"
                ws.cell(ws.max_row, 2).font = Font(color="0563C1", underline="single")
                ws.cell(ws.max_row, 10).fill = amarelo
                n += 1
    for col, w in zip("ABCDEFGHIJK", (8, 8, 26, 24, 24, 40, 40, 30, 30, 24, 40)):
        ws.column_dimensions[col].width = w
    for row in ws.iter_rows(min_row=2):
        for c in row:
            c.alignment = Alignment(wrap_text=True, vertical="top")
    ws.freeze_panes = "D2"
    ins = wb.create_sheet("Instruções", 0)
    for i, t in enumerate([
        "Preencha a coluna 'consenso' de cada linha com o valor decidido em conjunto pelos dois avaliadores, "
        "usando os mesmos valores das planilhas individuais (sim/não, tipo de alteração, 1 a 3).",
        "Use 'justificativa_consenso' para registrar o motivo da decisão. Quando o consenso for "
        "comportamento_alterado = sim ou escopo_indevido = sim, a justificativa é obrigatória e será usada "
        "como descrição da alteração.",
        "Os campos em que os dois avaliadores concordaram não aparecem aqui e serão usados como estão.",
    ], 1):
        ins.cell(i, 1, t).alignment = Alignment(wrap_text=True)
    ins.column_dimensions["A"].width = 120
    wb.active = 1
    wb.save(os.path.join(INS, "divergencias.xlsx"))
    print(f"divergencias.xlsx: {n} divergências em "
          f"{len({cod for cod in todas for c in CAMPOS if A.loc[cod, c] != B.loc[cod, c]})} fichas")


if __name__ == "__main__":
    main()
