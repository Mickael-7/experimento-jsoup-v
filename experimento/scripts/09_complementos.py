"""Números complementares relatados no artigo e não produzidos por 07_analise.py.

Uso: python 09_complementos.py      (a pasta de dados vem de DADOS_EXPERIMENTO; padrão: experimento/dados)

Grava <dados>/analise/complementos.txt com:
  * alvos: quantos receberam cada alerta, valores iniciais de complexidade, tamanho e cobertura;
  * classes GodClass que contêm alvos;
  * marcas das soluções aprovadas nos testes (misto, piora_classe, novo alerta em método criado);
  * critério estrito (o método refatorado deixa de exceder todos os limiares em alerta);
  * respostas aprovadas cujo método ficou textualmente igual ao original;
  * causas das respostas truncadas (lidas de classificacao/auditoria_integracao/falhas_integracao.tsv,
    gerado por 08_auditoria_integracao.py);
  * falhas nos testes por tempo esgotado.
"""
import collections
import csv
import glob
import json
import os
import re
import statistics as st

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
D = os.path.abspath(os.environ.get("DADOS_EXPERIMENTO", os.path.join(RAIZ, "dados")))
LIMIAR = {"cc": 10, "cog": 15, "ncss": 60}
# CLASSIFICACAO=final: as soluções que a inspeção manual reclassificou como inseguras (classificacao/final.csv,
# gerado por inspecao_consolidar.py) deixam de contar como aprovadas, e a saída vai para
# <dados>/inspecao/analise_final/complementos.txt; sem a variável, o comportamento é o original.
FINAL = os.environ.get("CLASSIFICACAO", "automatica") == "final"
saida = []


def reclassificadas():
    if not FINAL:
        return set()
    with open(os.path.join(D, "classificacao", "final.csv"), encoding="utf-8") as f:
        return {r["id"] for r in csv.DictReader(f) if r["classe_final"] != r["classe_auto"]}


def rel(t=""):
    saida.append(t)
    print(t)


def resumo(vals):
    vals = sorted(vals)
    q = st.quantiles(vals, n=4)
    return f"mediana {st.median(vals):g} (quartis {q[0]:g} a {q[2]:g}; mín. {vals[0]:g}, máx. {vals[-1]:g})"


def norm(s):
    s = re.sub(r"/\*.*?\*/", "", s, flags=re.S)
    s = re.sub(r"//[^\n]*", "", s)
    return re.sub(r"\s+", "", s)


def alvos():
    a = list(csv.DictReader(open(os.path.join(D, "alvos", "alvos.csv"), encoding="utf-8")))
    rel(f"== Alvos selecionados: {len(a)}")
    for regra, col in (("CyclomaticComplexity", "alerta_cc"), ("CognitiveComplexity", "alerta_cog"),
                       ("NcssCount", "alerta_ncss")):
        rel(f"  com alerta {regra}: {sum(x[col] == '1' for x in a)}")
    rel(f"  por número de alertas: {dict(sorted(collections.Counter(x['n_alertas'] for x in a).items()))}")
    for col, nome in (("cc", "complexidade ciclomática"), ("cog", "complexidade cognitiva"), ("ncss", "NCSS")):
        rel(f"  {nome}: {resumo([float(x[col]) for x in a])}")
    rel(f"  cobertura de linhas: {resumo([float(x['cobertura_linhas']) for x in a])}")
    com_ramos = [x for x in a if int(x["ramos"]) > 0]
    rel(f"  cobertura de ramos ({len(com_ramos)} alvos com ramos): "
        f"{resumo([float(x['cobertura_ramos']) for x in com_ramos])}")
    rel(f"  alvos com cobertura de ramos < 70%: {sum(float(x['cobertura_ramos']) < 0.7 for x in com_ramos)}")
    for t in (0.8, 0.9, 1.0):
        rel(f"  alvos que restariam com cobertura de linhas >= {t:.0%}: "
            f"{sum(float(x['cobertura_linhas']) >= t for x in a)}")
    ex = list(csv.DictReader(open(os.path.join(D, "alvos", "excluidos.csv"), encoding="utf-8")))
    rel(f"  excluídos: {len(ex)}; por cobertura: {sum(x['atende_cobertura'] != '1' for x in ex)} "
        f"(cobertura de linhas: {sorted(round(float(x['cobertura_linhas']), 3) for x in ex if x['atende_cobertura'] != '1')}); "
        f"só por contexto: {[x['alvo'] for x in ex if x['atende_cobertura'] == '1']}")
    classes = collections.Counter(x["arquivo"] for x in a)
    rel(f"  arquivos com alvos: {len(classes)}; maiores: {classes.most_common(4)}")
    gc = {r["arquivo"] for r in csv.DictReader(open(os.path.join(D, "alvos", "godclass.csv"), encoding="utf-8"))}
    rel(f"  alvos em arquivos com alerta GodClass: {sum(x['arquivo'] in gc for x in a)} "
        f"(em {len(gc & set(classes))} dos {len(gc)} arquivos com GodClass)")
    return {x["alvo"]: x for x in a}


def solucoes(al):
    rel("\n== Soluções aprovadas nos testes (bem-sucedidas e sem efeito)")
    marcas = collections.Counter()
    estrito = collections.Counter()
    inalterado = collections.Counter()
    tempo = collections.Counter()
    excluir = reclassificadas()
    if FINAL:
        rel(f"  (classificação final: {len(excluir)} soluções reclassificadas pela inspeção excluídas)")
    for arq in sorted(glob.glob(os.path.join(D, "classificacao", "automatica", "*", "*", "*.json"))):
        c = json.load(open(arq, encoding="utf-8"))
        k = (c["modelo"], c["prompt"])
        if c["motivo"] == "testes" and "tempo_esgotado" in json.dumps(c.get("detalhe"), ensure_ascii=False):
            tempo[k] += 1
        if c["classe"] not in ("bem_sucedida", "sem_efeito"):
            continue
        if f"{c['modelo']}|{c['alvo']}|{c['prompt']}|r{c['repeticao']}" in excluir:
            continue
        for m in c.get("marcas", []):
            marcas[(*k, c["classe"], m)] += 1
        marcas[(*k, c["classe"], "total")] += 1
        a = al[c["alvo"]]
        depois = c["metricas"]["metodo_depois"]
        em_alerta = [m for m, f in (("cc", "alerta_cc"), ("cog", "alerta_cog"), ("ncss", "alerta_ncss")) if a[f] == "1"]
        if c["classe"] == "bem_sucedida" and all(depois[m] <= LIMIAR[m] for m in em_alerta):
            estrito[k] += 1
        base = os.path.join(D, "logs", "integracao", c["modelo"], c["alvo"], f"{c['prompt']}_r{c['repeticao']}")
        original = os.path.join(D, "prompts", c["alvo"], "classe.java")
        if os.path.exists(base + ".java") and norm(open(base + ".java", encoding="utf-8").read()) == \
                norm(open(original, encoding="utf-8").read()):
            inalterado[k] += 1
    for k, v in sorted(marcas.items()):
        rel("  " + "\t".join(k) + f"\t{v}")
    rel("\n== Critério estrito: bem-sucedidas cujo método fica dentro de todos os limiares em alerta")
    for k, v in sorted(estrito.items()):
        rel("  " + "\t".join(k) + f"\t{v}")
    rel("\n== Aprovadas cuja classe integrada é idêntica à original (sem comentários e espaços)")
    for k, v in sorted(inalterado.items()):
        rel("  " + "\t".join(k) + f"\t{v}")
    rel("\n== Falhas nos testes por tempo esgotado (30 min)")
    rel("  " + (str(dict(tempo)) if tempo else "nenhuma"))


def truncadas():
    arq = os.path.join(D, "classificacao", "auditoria_integracao", "falhas_integracao.tsv")
    if not os.path.exists(arq):
        rel("\n(rode antes 08_auditoria_integracao.py)")
        return
    rel("\n== Causas das falhas de integração (08_auditoria_integracao.py)")
    c = collections.Counter((r["modelo"], r["prompt"], r["causa_verificada"])
                            for r in csv.DictReader(open(arq, encoding="utf-8"), delimiter="\t"))
    for k, v in sorted(c.items()):
        rel("  " + "\t".join(k) + f"\t{v}")


def main():
    pasta = os.path.join(D, "inspecao", "analise_final") if FINAL else os.path.join(D, "analise")
    os.makedirs(pasta, exist_ok=True)
    al = alvos()
    solucoes(al)
    truncadas()
    open(os.path.join(pasta, "complementos.txt"), "w", encoding="utf-8").write("\n".join(saida) + "\n")


if __name__ == "__main__":
    main()
