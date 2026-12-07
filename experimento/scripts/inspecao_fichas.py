"""Fichas anônimas da inspeção manual (uma página HTML por solução da amostra principal).

Uso: python inspecao_fichas.py       (pasta de dados em DADOS_EXPERIMENTO; padrão: experimento/dados)

Lê <dados>/inspecao/amostra.csv (inspecao_sortear.py principal) e grava:
  <dados>/inspecao/chave_anonima.csv         código anônimo -> id da resposta (não abrir até o consenso)
  <dados>/inspecao/fichas/index.html         lista das fichas
  <dados>/inspecao/fichas/Snnn.html          ficha de cada solução
  <dados>/inspecao/fichas/classes/Snnn_integrada.html  classe integrada completa, com números de linha
  <dados>/inspecao/fichas/classes/Snnn_original.html   classe original completa (linha de base)

Ocultação: os códigos S001...S100 são atribuídos em ordem embaralhada com a semente 20261206
(numpy.random.default_rng), independente da semente do sorteio. As fichas e os nomes de arquivo não
mostram modelo, prompt, repetição nem a classificação automática.

Fontes de cada ficha:
  método original      linhas linha_inicio..linha_fim de alvos.csv no arquivo do jsoup no commit
                       b85c4ab2 (idêntico a prompts/<alvo>/classe.java, conferido abaixo)
  método refatorado e  declarações localizadas na classe integrada (logs/integracao/...java), dentro do
  métodos novos        tipo que contém o alvo, pelo nome e pelos tipos dos parâmetros; os novos métodos
                       são os registrados pela integração (classificacao/automatica/...json)
  diff                 difflib.HtmlDiff entre a classe original e a integrada, só trechos alterados
  métricas             classificacao/automatica/...json (PMD antes e depois)
"""
import csv
import difflib
import html
import json
import os
import re
import subprocess

import numpy as np

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PROJ = os.path.dirname(RAIZ)
D = os.path.abspath(os.environ.get("DADOS_EXPERIMENTO", os.path.join(RAIZ, "dados")))
INS = os.path.join(D, "inspecao")
FICHAS = os.path.join(INS, "fichas")
JSOUP = os.environ.get("JSOUP", os.path.join(PROJ, "ferramentas", "jsoup"))
COMMIT = "b85c4ab2"
SEMENTE_CODIGOS = 20261206

CSS = """
body{font-family:system-ui,Segoe UI,Arial,sans-serif;margin:1.5em;max-width:1500px;color:#222}
h1{font-size:1.4em} h2{font-size:1.15em;margin-top:1.6em;border-bottom:1px solid #ccc}
pre{background:#f7f7f7;border:1px solid #ddd;padding:.6em;overflow-x:auto;font-size:12.5px;line-height:1.35}
table.met{border-collapse:collapse;margin:.4em 0} table.met td,table.met th{border:1px solid #ccc;padding:3px 9px;text-align:right}
table.met th{background:#eee} table.met td:first-child{text-align:left}
.aviso{background:#fff6d5;border:1px solid #e0c060;padding:.5em .8em}
table.diff{font-family:Consolas,monospace;font-size:12px;border-collapse:collapse;width:100%}
table.diff td{padding:0 4px;vertical-align:top;white-space:pre-wrap;word-break:break-all}
.diff_header{background:#e8e8e8;color:#666;text-align:right}
td.diff_next{display:none} .diff_add{background:#c8f0c8} .diff_chg{background:#ffe9a8} .diff_sub{background:#f8c4c4}
nav a{margin-right:1em}
"""


def ler(p):
    with open(p, encoding="utf-8") as f:
        return f.read()


def baseline(arquivo):
    return subprocess.run(["git", "-C", JSOUP, "show", f"{COMMIT}:src/main/java/{arquivo}"],
                          capture_output=True, check=True).stdout.decode("utf-8")


def fim_bloco(t, i):
    """Índice do '}' que fecha o '{' em t[i], ignorando strings, caracteres e comentários."""
    prof, j, n = 0, i, len(t)
    while j < n:
        c = t[j]
        if t.startswith("//", j):
            j = t.find("\n", j)
            j = n if j < 0 else j
        elif t.startswith("/*", j):
            j = t.find("*/", j + 2) + 1
        elif c in "\"'":
            if t.startswith('"""', j):
                j = t.find('"""', j + 3) + 2
            else:
                k = j + 1
                while k < n and t[k] != c:
                    k += 2 if t[k] == "\\" else 1
                j = k
        elif c == "{":
            prof += 1
        elif c == "}":
            prof -= 1
            if prof == 0:
                return j
        j += 1
    return n - 1


def sem_genericos(p):
    while re.search(r"<[^<>]*>", p):
        p = re.sub(r"<[^<>]*>", "", p)
    return p


def n_params(p):
    return len([x for x in sem_genericos(p).split(",") if x.strip()])


def tipos(p, com_nomes):
    """Tipos simples dos parâmetros, sem genéricos, anotações, 'final' nem qualificação de pacote."""
    out = []
    for x in sem_genericos(p).split(","):
        x = re.sub(r"@\w+(\([^)]*\))?", "", x).replace("final ", "").strip()
        if not x:
            continue
        if com_nomes:
            x = x.rsplit(None, 1)[0] if " " in x.replace(" [", "[") else x
        x = x.replace(" ", "")
        out.append(x.split(".")[-1])
    return out


def regiao(t, conteiner):
    """(início, fim) do corpo do tipo ou constante de enum que contém o alvo."""
    partes = conteiner.split(".")
    ini, fim = 0, len(t)
    for nome in partes[1:]:
        pad = re.compile(r"(?:\b(?:class|interface|enum|record)\s+" + nome + r"\b[^{;]*|^\s*" + nome +
                         r"\s*(?:\([^)]*\))?\s*)\{", re.M)
        m = pad.search(t, ini, fim)
        if not m:
            return None
        a = m.end() - 1
        ini, fim = a, fim_bloco(t, a) + 1
    return ini, fim


def declaracoes(t, nome, tipos_esperados, conteiner):
    """Declarações com o nome e os tipos de parâmetros dados, no tipo do alvo (com as anotações logo acima)."""
    r = regiao(t, conteiner)
    if r is None:
        return []
    ini, fim = r
    out = []
    pad = re.compile(r"^[ \t]*(?:@\w+(?:\([^)]*\))?\s+|(?:public|protected|private|static|final|abstract|"
                     r"synchronized|native|default)\s+)*(?:<[^>]+>\s+)?[\w.<>\[\]?, @]*?\b" + re.escape(nome) +
                     r"\s*\(([^)]*)\)\s*(?:throws[^{;]+)?\{", re.M)
    for m in pad.finditer(t, ini, fim):
        if tipos(m.group(1), True) != tipos_esperados:
            continue
        if re.match(r"\s*(?:return|new|else|if|while|for)\b", t[m.start():m.end()]):
            continue
        a = t.rfind("\n", 0, m.start()) + 1
        # inclui as linhas de anotação logo acima (o comentário de documentação fica só no diff)
        linhas_antes = t[:a].split("\n")[:-1]
        k = len(linhas_antes)
        while k > 0 and re.fullmatch(r"\s*(@\w+(\([^)]*\))?\s*)+", linhas_antes[k - 1]):
            k -= 1
        a = len("\n".join(linhas_antes[:k])) + (1 if k else 0)
        out.append(t[a:fim_bloco(t, m.end() - 1) + 1])
    return out


def pre(txt):
    return f"<pre>{html.escape(txt)}</pre>"


def pagina_codigo(caminho, titulo, txt):
    linhas = txt.split("\n")
    w = len(str(len(linhas)))
    corpo = "\n".join(f"{i + 1:>{w}}  {l}" for i, l in enumerate(linhas))
    with open(caminho, "w", encoding="utf-8") as f:
        f.write(f"<!DOCTYPE html><html lang=pt-BR><meta charset=utf-8><title>{html.escape(titulo)}</title>"
                f"<style>{CSS}</style><h1>{html.escape(titulo)}</h1>{pre(corpo)}</html>")


def tabela_metricas(met):
    a, d = met["metodo_antes"], met["metodo_depois"]
    ca, cd = met["classe_antes"], met["classe_depois"]
    nomes = (("cc", "Complexidade ciclomática"), ("cog", "Complexidade cognitiva"), ("ncss", "NCSS"))
    h = ["<table class=met><tr><th>Método-alvo</th><th>Antes</th><th>Depois</th><th>Variação</th></tr>"]
    for k, n in nomes:
        h.append(f"<tr><td>{n}</td><td>{a[k]}</td><td>{d[k]}</td><td>{d[k] - a[k]:+d}</td></tr>")
    h.append("</table><table class=met><tr><th>Classe (soma de todos os métodos)</th><th>Antes</th><th>Depois</th>"
             "<th>Variação</th></tr>")
    for k, n in (("soma_cc", "Complexidade ciclomática"), ("soma_cog", "Complexidade cognitiva"),
                 ("soma_ncss", "NCSS"), ("n_metodos", "Número de métodos"),
                 ("alertas_projeto", "Alertas de projeto do PMD")):
        h.append(f"<tr><td>{n}</td><td>{ca[k]}</td><td>{cd[k]}</td><td>{cd[k] - ca[k]:+d}</td></tr>")
    h.append("</table>")
    cr = met.get("criados", [])
    h.append(f"<p>Métodos criados: {len(cr)}</p>")
    if cr:
        h.append("<table class=met><tr><th>Método criado</th><th>Ciclomática</th><th>Cognitiva</th><th>NCSS</th>"
                 "<th>Alertas do PMD</th></tr>")
        for m in cr:
            h.append(f"<tr><td>{html.escape(m['assinatura'])}</td><td>{m['cc']}</td><td>{m['cog']}</td>"
                     f"<td>{m['ncss']}</td><td>{html.escape(', '.join(m['alertas'])) or '-'}</td></tr>")
        h.append("</table>")
    return "\n".join(h)


def main():
    amostra = list(csv.DictReader(open(os.path.join(INS, "amostra.csv"), encoding="utf-8")))
    alvos = {r["alvo"]: r for r in csv.DictReader(open(os.path.join(D, "alvos", "alvos.csv"), encoding="utf-8"))}
    ordem = np.random.default_rng(SEMENTE_CODIGOS).permutation(len(amostra))
    os.makedirs(os.path.join(FICHAS, "classes"), exist_ok=True)
    chave, indice, problemas = [], [], []
    for pos, idx in enumerate(ordem):
        r = amostra[idx]
        cod = f"S{pos + 1:03d}"
        chave.append({"codigo": cod, "id": r["id"]})
        al = alvos[r["alvo"]]
        base = f"{r['modelo']}/{r['alvo']}/{r['prompt']}_r{r['repeticao']}"
        cls = json.load(open(os.path.join(D, "classificacao", "automatica", base + ".json"), encoding="utf-8"))
        orig = baseline(al["arquivo"])
        assert orig == ler(os.path.join(D, "prompts", r["alvo"], "classe.java")), r["alvo"]
        integ = ler(os.path.join(D, "logs", "integracao", base + ".java"))
        ol, il = orig.split("\n"), integ.split("\n")
        met_orig = "\n".join(ol[int(al["linha_inicio"]) - 1:int(al["linha_fim"])])

        alvo_novo = declaracoes(integ, al["nome"], tipos(al["parametros"], False), al["conteiner"])
        blocos = []
        if len(alvo_novo) == 1:
            blocos.append(("Método-alvo refatorado", alvo_novo[0]))
        else:
            problemas.append(f"{cod}: método-alvo localizado {len(alvo_novo)} vezes")
            blocos.append(("Método-alvo refatorado",
                           alvo_novo[0] if alvo_novo else "(não localizado automaticamente; ver o diff e a classe integrada)"))
        for sig in (cls.get("integracao") or {}).get("novos", []):
            nome, par = sig.split("(", 1)
            ds = declaracoes(integ, nome, tipos(par[:-1], False), al["conteiner"])
            if len(ds) != 1:
                problemas.append(f"{cod}: método novo {sig} localizado {len(ds)} vezes")
            blocos.append((f"Método novo {sig}", ds[0] if ds else "(não localizado automaticamente; ver o diff)"))

        identica = orig == integ
        if identica:
            diff = "<p class=aviso>A classe integrada é idêntica à original: a resposta não alterou o código.</p>"
        else:
            diff = difflib.HtmlDiff(tabsize=4, wrapcolumn=95).make_table(
                ol, il, "Classe original (linha de base)", "Classe integrada", context=True, numlines=3)
        so_formato = (not identica and re.sub(r"\s+", "", orig) == re.sub(r"\s+", "", integ))

        pagina_codigo(os.path.join(FICHAS, "classes", f"{cod}_integrada.html"),
                      f"{cod}: classe integrada completa ({al['arquivo']})", integ)
        pagina_codigo(os.path.join(FICHAS, "classes", f"{cod}_original.html"),
                      f"{cod}: classe original completa ({al['arquivo']}, commit {COMMIT})", orig)
        assin = f"{al['conteiner']}.{al['nome']}({al['parametros']})"
        partes = [
            f"<!DOCTYPE html><html lang=pt-BR><meta charset=utf-8><title>{cod}</title><style>{CSS}</style>",
            f"<nav><a href=index.html>Índice</a>"
            + (f"<a href=S{pos:03d}.html>&larr; S{pos:03d}</a>" if pos > 0 else "")
            + (f"<a href=S{pos + 2:03d}.html>S{pos + 2:03d} &rarr;</a>" if pos + 1 < len(amostra) else "")
            + "</nav>",
            f"<h1>Ficha {cod}</h1>",
            f"<p><b>Método-alvo:</b> <code>{html.escape(assin)}</code><br><b>Arquivo:</b> "
            f"<code>src/main/java/{html.escape(al['arquivo'])}</code>, linhas {al['linha_inicio']} a "
            f"{al['linha_fim']} na linha de base (commit {COMMIT})<br>"
            f"<a href=classes/{cod}_integrada.html>Classe integrada completa</a> · "
            f"<a href=classes/{cod}_original.html>Classe original completa</a></p>",
            "<p class=aviso>A solução compilou e passou em toda a suíte de testes do jsoup. A ficha não "
            "identifica o modelo, o prompt nem a repetição.</p>",
            "<h2>1. Método original (linha de base)</h2>", pre(met_orig),
            "<h2>2. Método refatorado e métodos novos, como ficaram na classe integrada</h2>",
        ]
        if identica:
            partes.append("<p class=aviso>Sem alteração em relação ao original.</p>")
        for titulo, txt in blocos:
            partes += [f"<h3>{html.escape(titulo)}</h3>", pre(txt)]
        partes += ["<h2>3. Diferenças entre a classe original e a integrada (só trechos alterados)</h2>",
                   "<p>Vermelho: removido; verde: acrescentado; amarelo: linha alterada.</p>"
                   + ("<p class=aviso>As diferenças são apenas de espaços e quebras de linha.</p>" if so_formato else ""),
                   diff, "<h2>4. Métricas do PMD antes e depois</h2>", tabela_metricas(cls["metricas"]), "</html>"]
        with open(os.path.join(FICHAS, f"{cod}.html"), "w", encoding="utf-8") as f:
            f.write("\n".join(partes))
        indice.append((cod, assin, identica, len(blocos) - 1))

    with open(os.path.join(INS, "chave_anonima.csv"), "w", encoding="utf-8", newline="") as f:
        w = csv.DictWriter(f, ["codigo", "id"], lineterminator="\n")
        w.writeheader()
        w.writerows(chave)
    linhas = "\n".join(
        f"<tr><td><a href={c}.html>{c}</a></td><td><code>{html.escape(a)}</code></td><td>{n}</td>"
        f"<td>{'sim' if i else ''}</td></tr>" for c, a, i, n in indice)
    with open(os.path.join(FICHAS, "index.html"), "w", encoding="utf-8") as f:
        f.write(f"<!DOCTYPE html><html lang=pt-BR><meta charset=utf-8><title>Fichas da inspeção</title>"
                f"<style>{CSS}</style><h1>Fichas da inspeção manual</h1>"
                f"<p>{len(indice)} soluções aprovadas nos testes, em ordem anônima. Registre cada avaliação "
                f"na sua planilha, na linha do código correspondente.</p>"
                f"<table class=met><tr><th>Ficha</th><th>Método-alvo</th><th>Métodos novos</th>"
                f"<th>Classe sem alteração</th></tr>{linhas}</table></html>")
    print(f"{len(indice)} fichas; semente dos códigos {SEMENTE_CODIGOS}; classes idênticas à original: "
          f"{sum(1 for x in indice if x[2])}")
    print("problemas de localização:", problemas or "nenhum")


if __name__ == "__main__":
    main()
