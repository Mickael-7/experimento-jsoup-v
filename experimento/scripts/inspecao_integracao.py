"""Material da conferência manual da integração (Seção 3.5: 40 respostas recusadas e 20 integradas).

Uso: python inspecao_integracao.py   (pasta de dados em DADOS_EXPERIMENTO; padrão: experimento/dados)

Lê <dados>/inspecao/amostra_integracao.csv (inspecao_sortear.py integracao) e grava em
<dados>/inspecao/integracao/ uma ficha HTML por resposta (I001 a I060, na ordem do sorteio) e o
index.html, e a planilha <dados>/inspecao/auditoria_integracao.xlsx.

A conferência não é cega quanto à decisão do script, que é o que se confere. As fichas mostram apenas
os fatos brutos (resposta, código extraído, relatório da integração, diff e métricas de parada da
geração), sem o resultado da auditoria automática (08_auditoria_integracao.py), para não induzir o
avaliador.
"""
import csv
import difflib
import html
import json
import os

from openpyxl import Workbook
from openpyxl.styles import Alignment, Font
from openpyxl.worksheet.datavalidation import DataValidation

import inspecao_fichas as F

D = F.D
INS = F.INS
OUT = os.path.join(INS, "integracao")

PERGUNTA = {
    "recusada": "A recusa na integração está correta? Isto é, a resposta de fato está truncada, não contém "
                "código Java válido, não contém o método-alvo ou altera sua assinatura, conforme o motivo "
                "registrado pelo script, e a falha é da resposta, não do procedimento.",
    "integrada": "A integração está correta? Isto é, o método-alvo e os métodos novos na classe integrada "
                 "reproduzem fielmente o código da resposta, sem perdas, duplicações ou trechos inseridos "
                 "no lugar errado.",
}


def ler(p):
    return open(p, encoding="utf-8").read() if os.path.exists(p) else ""


def ficha(cod, r, al, ant, prox):
    base = f"{r['modelo']}/{r['alvo']}/{r['prompt']}_r{r['repeticao']}"
    resp = json.load(open(os.path.join(D, "respostas", base + ".json"), encoding="utf-8"))
    cls = json.load(open(os.path.join(D, "classificacao", "automatica", base + ".json"), encoding="utf-8"))
    extraido = ler(os.path.join(D, "logs", "integracao", base + ".codigo.java"))
    relatorio = ler(os.path.join(D, "logs", "integracao", base + ".integracao.tsv"))
    integ = ler(os.path.join(D, "logs", "integracao", base + ".java"))
    orig = ler(os.path.join(D, "prompts", r["alvo"], "classe.java"))
    decisao = cls["classe"] + (f" / {cls['motivo']}" if cls.get("motivo") else "")
    det = cls.get("detalhe")
    det_txt = det if isinstance(det, str) else json.dumps(det, ensure_ascii=False, indent=1)
    assin = f"{al['conteiner']}.{al['nome']}({al['parametros']})"
    p = [f"<!DOCTYPE html><html lang=pt-BR><meta charset=utf-8><title>{cod}</title><style>{F.CSS}</style>",
         "<nav><a href=index.html>Índice</a>" + (f"<a href={ant}.html>&larr; {ant}</a>" if ant else "") +
         (f"<a href={prox}.html>{prox} &rarr;</a>" if prox else "") + "</nav>",
         f"<h1>Conferência da integração: {cod}</h1>",
         f"<p><b>Resposta:</b> <code>{html.escape(r['id'])}</code><br><b>Método-alvo:</b> "
         f"<code>{html.escape(assin)}</code><br><b>Decisão do script:</b> {html.escape(decisao)}"
         f"{' (' + html.escape(det_txt) + ')' if isinstance(det, str) and det else ''}</p>",
         f"<p class=aviso><b>Pergunta:</b> {html.escape(PERGUNTA[r['grupo']])}</p>",
         "<h2>Geração</h2><table class=met>"
         f"<tr><td>Motivo da parada (stop_type)</td><td>{html.escape(str(resp.get('stop_type')))}</td></tr>"
         f"<tr><td>finish_reason</td><td>{html.escape(str(resp.get('finish_reason')))}</td></tr>"
         f"<tr><td>Tokens do prompt</td><td>{resp.get('tokens_prompt')}</td></tr>"
         f"<tr><td>Tokens da resposta / limite (n_predict)</td><td>{resp.get('tokens_resposta')} / "
         f"{resp.get('n_predict')}</td></tr>"
         f"<tr><td>Tokens do método original</td><td>{resp.get('tokens_metodo')}</td></tr></table>"]
    if not isinstance(det, str) and det:
        p += ["<h2>Detalhe da classificação</h2>", F.pre(det_txt)]
    p += ["<h2>Relatório da integração (refatool)</h2>",
          F.pre(relatorio) if relatorio else "<p>(sem relatório: a resposta foi recusada antes da integração)</p>",
          "<h2>Código extraído da resposta</h2>",
          F.pre(extraido) if extraido else "<p>(nenhum código extraído)</p>"]
    if integ:
        if integ == orig:
            p.append("<h2>Diferenças entre a classe original e a integrada</h2><p>Classe idêntica à original.</p>")
        else:
            p += ["<h2>Diferenças entre a classe original e a integrada (só trechos alterados)</h2>",
                  difflib.HtmlDiff(tabsize=4, wrapcolumn=95).make_table(
                      orig.split("\n"), integ.split("\n"), "Classe original", "Classe integrada",
                      context=True, numlines=3)]
    p += ["<h2>Resposta bruta do modelo</h2>", F.pre(resp.get("resposta") or ""), "</html>"]
    with open(os.path.join(OUT, f"{cod}.html"), "w", encoding="utf-8") as f:
        f.write("\n".join(p))
    return decisao, det_txt if isinstance(det, str) else ""


def main():
    am = list(csv.DictReader(open(os.path.join(INS, "amostra_integracao.csv"), encoding="utf-8")))
    alvos = {r["alvo"]: r for r in csv.DictReader(open(os.path.join(D, "alvos", "alvos.csv"), encoding="utf-8"))}
    os.makedirs(OUT, exist_ok=True)
    cods = [f"I{i + 1:03d}" for i in range(len(am))]
    linhas = []
    for i, r in enumerate(am):
        dec, det = ficha(cods[i], r, alvos[r["alvo"]], cods[i - 1] if i else "", cods[i + 1] if i + 1 < len(am) else "")
        linhas.append((cods[i], r, dec, det))
    tab = "\n".join(f"<tr><td><a href={c}.html>{c}</a></td><td>{r['grupo']}</td><td>{html.escape(dec)}</td>"
                    f"<td>{html.escape(det)}</td><td><code>{html.escape(r['alvo'])}</code></td></tr>"
                    for c, r, dec, det in linhas)
    with open(os.path.join(OUT, "index.html"), "w", encoding="utf-8") as f:
        f.write(f"<!DOCTYPE html><html lang=pt-BR><meta charset=utf-8><title>Conferência da integração</title>"
                f"<style>{F.CSS}</style><h1>Conferência manual da integração</h1><p>{len(linhas)} respostas "
                f"sorteadas (semente 20261205): {sum(r['grupo'] == 'recusada' for _, r, _, _ in linhas)} "
                f"recusadas na integração e {sum(r['grupo'] == 'integrada' for _, r, _, _ in linhas)} integradas.</p>"
                f"<table class=met><tr><th>Ficha</th><th>Grupo</th><th>Decisão do script</th><th>Detalhe</th>"
                f"<th>Alvo</th></tr>{tab}</table></html>")

    wb = Workbook()
    ins = wb.active
    ins.title = "Instruções"
    ins.column_dimensions["A"].width = 26
    ins.column_dimensions["B"].width = 110
    for j, (a, b) in enumerate([
        ("CONFERÊNCIA DA INTEGRAÇÃO", ""),
        ("Protocolo", "Seção 3.5 do artigo: um autor confere manualmente uma amostra de 40 respostas recusadas e "
                      "20 integradas, sorteadas com semente fixa entre todas as condições."),
        ("Material", "Abra integracao/index.html. Cada linha corresponde a uma ficha (I001 a I060)."),
        ("Pergunta (recusadas)", PERGUNTA["recusada"]),
        ("Pergunta (integradas)", PERGUNTA["integrada"]),
        ("decisao_correta", "sim, se a decisão do script está correta; não, caso contrário (descreva na observação)."),
    ], 1):
        ins.cell(j, 1, a).font = Font(bold=True)
        ins.cell(j, 2, b).alignment = Alignment(wrap_text=True, vertical="top")
    ws = wb.create_sheet("Conferência")
    cols = ["codigo", "id", "grupo", "decisao_do_script", "detalhe", "decisao_correta", "observacao"]
    ws.append(cols)
    for c in ws[1]:
        c.font = Font(bold=True)
    for c, r, dec, det in linhas:
        ws.append([c, r["id"], r["grupo"], dec, det, "", ""])
        ws.cell(ws.max_row, 1).hyperlink = f"integracao/{c}.html"
        ws.cell(ws.max_row, 1).font = Font(color="0563C1", underline="single")
    dv = DataValidation(type="list", formula1='"sim,não"', allow_blank=True, showErrorMessage=True)
    ws.add_data_validation(dv)
    dv.add(f"F2:F{ws.max_row}")
    for col, w in zip("ABCDEFG", (8, 60, 10, 24, 22, 14, 60)):
        ws.column_dimensions[col].width = w
    ws.freeze_panes = "B2"
    wb.active = 1
    wb.save(os.path.join(INS, "auditoria_integracao.xlsx"))
    print(f"{len(linhas)} fichas em {OUT}; planilha auditoria_integracao.xlsx")


if __name__ == "__main__":
    main()
