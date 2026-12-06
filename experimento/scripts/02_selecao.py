"""Seleção dos alvos: cruza a lista de métodos (JavaParser), o PMD e a cobertura do JaCoCo.

Entradas (dados/alvos/):
  metodos_todos.tsv   todos os métodos e construtores, com faixas de linhas
  pmd_selecao.csv     PMD com os limiares padrão (seleção)
  pmd_limiar1.csv     PMD com limiar 1 (métricas de todos os métodos)
  jacoco.xml          cobertura da linha de base

Saídas (dados/alvos/):
  metricas_iniciais.csv  métricas e cobertura de todos os métodos
  sinalizados.csv        métodos com ao menos um alerta de método, com o critério de cobertura
  godclass.csv           classes sinalizadas pela GodClass (regra de classe, não seleciona métodos)
  selecao_resumo.txt     contagens por regra e por critério

Observações de método:
  * A complexidade cognitiva igual a 0 não gera alerta nem com limiar 1. Todo método presente
    na lista do JavaParser e ausente do relatório recebe 0 nessa métrica (registrado na coluna
    cog_ausente_no_pmd). Métodos sem corpo (abstratos e de interface) não têm métricas.
  * A cobertura considera as linhas executáveis entre a primeira e a última linha do método,
    inclusive linhas de classes anônimas e lambdas declaradas dentro dele.
"""
import csv
import os
import re
import sys
import xml.etree.ElementTree as ET
from collections import Counter, defaultdict

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ALVOS = os.path.join(RAIZ, "dados", "alvos")
LIMIAR_COBERTURA = 0.70
REGRAS_METODO = ("CyclomaticComplexity", "CognitiveComplexity", "NcssCount")


def rel_pmd(caminho):
    c = caminho.replace("\\", "/")
    marca = "/src/main/java/"
    return c[c.index(marca) + len(marca):]


def valor(regra, descricao):
    padroes = {
        "CyclomaticComplexity": r"cyclomatic complexity of (\d+)",
        "CognitiveComplexity": r"cognitive complexity of (\d+)",
        "NcssCount": r"NCSS line count of (\d+)",
    }
    m = re.search(padroes[regra], descricao)
    if not m:
        sys.exit(f"descrição inesperada do PMD: {descricao}")
    return int(m.group(1))


def main():
    metodos = list(csv.DictReader(open(os.path.join(ALVOS, "metodos_todos.tsv"), encoding="utf-8"), delimiter="\t"))
    por_arquivo = defaultdict(list)
    for m in metodos:
        m["id"] = f"{m['arquivo']}:{m['linha_inicio']}"
        por_arquivo[m["arquivo"]].append(m)

    def localizar(arq, linha):
        c = [m for m in por_arquivo[arq] if int(m["linha_inicio"]) <= linha <= int(m["linha_nome"])]
        if len(c) != 1:
            sys.exit(f"linha do PMD sem correspondência única: {arq}:{linha} -> {len(c)}")
        return c[0]

    # Métricas com limiar 1
    met = defaultdict(dict)
    for r in csv.DictReader(open(os.path.join(ALVOS, "pmd_limiar1.csv"), encoding="utf-8")):
        m = localizar(rel_pmd(r["File"]), int(r["Line"]))
        met[m["id"]][r["Rule"]] = valor(r["Rule"], r["Description"])

    # Alertas com os limiares padrão
    alertas = defaultdict(dict)
    god = []
    for r in csv.DictReader(open(os.path.join(ALVOS, "pmd_selecao.csv"), encoding="utf-8")):
        if r["Rule"] == "GodClass":
            god.append({"arquivo": rel_pmd(r["File"]), "linha": r["Line"], "descricao": r["Description"]})
            continue
        m = localizar(rel_pmd(r["File"]), int(r["Line"]))
        alertas[m["id"]][r["Rule"]] = valor(r["Rule"], r["Description"])

    # Cobertura por linha (JaCoCo)
    linhas_cob = {}
    raiz_xml = ET.parse(os.path.join(ALVOS, "jacoco.xml")).getroot()
    for pkg in raiz_xml.iter("package"):
        for sf in pkg.iter("sourcefile"):
            arq = pkg.get("name") + "/" + sf.get("name")
            linhas_cob[arq] = {int(l.get("nr")): (int(l.get("mi")), int(l.get("ci")), int(l.get("mb")), int(l.get("cb")))
                               for l in sf.iter("line")}

    saida = []
    for m in metodos:
        d = met.get(m["id"], {})
        tem_corpo = "CyclomaticComplexity" in d or "NcssCount" in d
        lc = linhas_cob.get(m["arquivo"], {})
        exec_, cob, ramos, ramos_cob = 0, 0, 0, 0
        for nr in range(int(m["linha_inicio"]), int(m["linha_fim"]) + 1):
            if nr in lc:
                mi, ci, mb, cb = lc[nr]
                exec_ += 1
                cob += 1 if ci > 0 else 0
                ramos += mb + cb
                ramos_cob += cb
        a = alertas.get(m["id"], {})
        saida.append({
            "id": m["id"], "arquivo": m["arquivo"], "conteiner": m["conteiner"], "nome": m["nome"],
            "parametros": m["parametros"], "linha_inicio": m["linha_inicio"], "linha_fim": m["linha_fim"],
            "tipo": m["tipo"], "tem_corpo": int(tem_corpo),
            "cc": d.get("CyclomaticComplexity", ""), "cog": d.get("CognitiveComplexity", 0 if tem_corpo else ""),
            "cog_ausente_no_pmd": int(tem_corpo and "CognitiveComplexity" not in d),
            "ncss": d.get("NcssCount", ""),
            "linhas_executaveis": exec_, "linhas_cobertas": cob,
            "cobertura_linhas": f"{cob / exec_:.4f}" if exec_ else "",
            "ramos": ramos, "ramos_cobertos": ramos_cob,
            "cobertura_ramos": f"{ramos_cob / ramos:.4f}" if ramos else "",
            "alerta_cc": int("CyclomaticComplexity" in a), "alerta_cog": int("CognitiveComplexity" in a),
            "alerta_ncss": int("NcssCount" in a), "n_alertas": len(a),
        })

    campos = list(saida[0].keys())
    with open(os.path.join(ALVOS, "metricas_iniciais.csv"), "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, campos); w.writeheader(); w.writerows(saida)

    sin = [s for s in saida if s["n_alertas"] > 0]
    for s in sin:
        s["atende_cobertura"] = int(s["cobertura_linhas"] != "" and float(s["cobertura_linhas"]) >= LIMIAR_COBERTURA)
    with open(os.path.join(ALVOS, "sinalizados.csv"), "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, campos + ["atende_cobertura"]); w.writeheader(); w.writerows(sin)
    with open(os.path.join(ALVOS, "godclass.csv"), "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, ["arquivo", "linha", "descricao"]); w.writeheader(); w.writerows(god)

    r = []
    r.append(f"métodos e construtores listados: {len(metodos)}")
    r.append(f"com corpo (métricas do PMD): {sum(s['tem_corpo'] for s in saida)}")
    r.append(f"com complexidade cognitiva 0 (ausentes do PMD com limiar 1): {sum(s['cog_ausente_no_pmd'] for s in saida)}")
    r.append(f"alertas por regra: " + ", ".join(f"{k}={sum(1 for s in sin if s[c])}" for k, c in
                                                 [("CyclomaticComplexity", "alerta_cc"), ("CognitiveComplexity", "alerta_cog"), ("NcssCount", "alerta_ncss")]))
    r.append(f"métodos por número de alertas: {dict(sorted(Counter(s['n_alertas'] for s in sin).items()))}")
    r.append(f"métodos sinalizados: {len(sin)}")
    r.append(f"classes GodClass: {len(god)} (regra de classe, sem efeito na seleção de métodos)")
    r.append(f"sinalizados com cobertura de linhas >= {LIMIAR_COBERTURA:.0%}: {sum(s['atende_cobertura'] for s in sin)}")
    r.append(f"sinalizados sem linhas executáveis no JaCoCo: {sum(1 for s in sin if s['cobertura_linhas'] == '')}")
    open(os.path.join(ALVOS, "selecao_resumo.txt"), "w", encoding="utf-8").write("\n".join(r) + "\n")
    print("\n".join(r))


if __name__ == "__main__":
    main()
