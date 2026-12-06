"""Gera os prompts genérico e específico de cada método sinalizado e aplica o critério de contexto.

Uso: python 03_prompts.py gerar
         escreve dados/prompts/<alvo>/{generico,especifico}.txt e dados/prompts/indice.csv
     python 03_prompts.py contar <modelo> <url_servidor>
         conta, com o servidor llama.cpp do modelo, os tokens do prompt já com o template de chat
         e os tokens da classe; grava dados/prompts/tokens_<modelo>.csv
     python 03_prompts.py selecionar
         aplica os dois critérios (cobertura e contexto) e grava dados/alvos/alvos.csv

Critério de contexto (fixado antes da geração): tokens do prompt + tokens da classe completa
<= 32.768 nos dois modelos, isto é, sobra espaço para uma resposta do tamanho da classe inteira.
"""
import csv
import json
import os
import sys
import urllib.request

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ambiente as A

RAIZ = A.RAIZ
ALVOS = os.path.join(RAIZ, "dados", "alvos")
PROMPTS = os.path.join(RAIZ, "dados", "prompts")
FONTES = A.FONTES
CONTEXTO = 32768
MODELOS = ("qwen3-8b", "llama3.1-8b")

NOMES_REGRAS = {"alerta_cc": "CyclomaticComplexity", "alerta_cog": "CognitiveComplexity", "alerta_ncss": "NcssCount"}

GENERICO = (
    "Refatore o método {nome} da classe Java a seguir para melhorar a qualidade do código. "
    "Mantenha a assinatura do método. Responda apenas com o código Java do método refatorado "
    "e dos eventuais novos métodos.\n\n"
    "```java\n{classe}\n```"
)

ESPECIFICO = (
    "O método {nome} da classe Java a seguir foi sinalizado pelo PMD com os alertas {regras}, "
    "com complexidade ciclomática {cc}, complexidade cognitiva {cog} e NCSS {ncss}, "
    "o que caracteriza o smell Função Longa. Refatore-o aplicando {refatoracoes}, "
    "sem alterar seu comportamento observável. Mantenha a assinatura pública; novos métodos devem ser "
    "privados e pertencer à mesma classe.\n\n"
    "Restrições de versão (obrigatórias): o código deve compilar com Java 8 (release 8), sem var, records, "
    "switch com seta (->) ou text blocks; não use APIs posteriores ao Java 8, como List.of, Set.of, Map.of, "
    "String.isBlank, String.strip ou Optional.isEmpty; não declare métodos static em classes internas nem em "
    "constantes de enum; use apenas as dependências já declaradas no pom.xml. Responda apenas com o código "
    "Java do método refatorado e dos novos métodos.\n\n"
    "```java\n{classe}\n```"
)


def refatoracoes(s):
    r = ["Extrair Função"]
    if s["alerta_cc"] == "1" or s["alerta_cog"] == "1":
        r += ["Decompor Condicional", "Substituir Condicional Aninhada por Cláusulas de Guarda"]
    return r[0] if len(r) == 1 else ", ".join(r[:-1]) + " e " + r[-1]


def juntar(itens):
    return itens[0] if len(itens) == 1 else ", ".join(itens[:-1]) + " e " + itens[-1]


def id_curto(s):
    # identificador estável e legível: Classe.conteiner.metodo@linha
    return f"{s['conteiner']}.{s['nome']}@{s['linha_inicio']}"


def nome_metodo(s):
    """Nome exibido no prompt: nome, tipos dos parâmetros e, para constantes de enum
    e classes internas, o conteiner onde o método está declarado."""
    partes = s["conteiner"].split(".")
    sufixo = f" (declarado em {'.'.join(partes[1:])})" if len(partes) > 1 else ""
    return f"{s['nome']}({s['parametros'].replace(',', ', ')}){sufixo}"


def gerar():
    sin = list(csv.DictReader(open(os.path.join(ALVOS, "sinalizados.csv"), encoding="utf-8")))
    indice = []
    for s in sin:
        aid = id_curto(s)
        pasta = os.path.join(PROMPTS, aid)
        os.makedirs(pasta, exist_ok=True)
        classe = open(os.path.join(FONTES, s["arquivo"]), encoding="utf-8").read().rstrip("\n")
        regras = juntar([NOMES_REGRAS[k] for k in ("alerta_cc", "alerta_cog", "alerta_ncss") if s[k] == "1"])
        textos = {
            "generico": GENERICO.format(nome=nome_metodo(s), classe=classe),
            "especifico": ESPECIFICO.format(nome=nome_metodo(s), regras=regras, cc=s["cc"], cog=s["cog"],
                                            ncss=s["ncss"], refatoracoes=refatoracoes(s), classe=classe),
        }
        for tipo, t in textos.items():
            open(os.path.join(pasta, f"{tipo}.txt"), "w", encoding="utf-8", newline="\n").write(t)
        open(os.path.join(pasta, "classe.java"), "w", encoding="utf-8", newline="\n").write(classe + "\n")
        indice.append({"alvo": aid, "id_metodo": s["id"], "arquivo": s["arquivo"], "linha_inicio": s["linha_inicio"]})
    with open(os.path.join(PROMPTS, "indice.csv"), "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, list(indice[0].keys())); w.writeheader(); w.writerows(indice)
    print(f"{len(indice)} alvos x 2 prompts gerados")


def post(url, corpo, timeout=600):
    req = urllib.request.Request(url, data=json.dumps(corpo).encode("utf-8"),
                                 headers={"Content-Type": "application/json"})
    with urllib.request.urlopen(req, timeout=timeout) as r:
        return json.loads(r.read().decode("utf-8"))


def mensagem_usuario(modelo, texto):
    # O raciocínio do Qwen3 é desligado com /no_think no fim da mensagem do usuário.
    return texto + " /no_think" if modelo == "qwen3-8b" else texto


def prompt_formatado(modelo, url, texto):
    r = post(url + "/apply-template", {"messages": [{"role": "user", "content": mensagem_usuario(modelo, texto)}]})
    return r["prompt"]


def ntokens(url, texto, especiais):
    return len(post(url + "/tokenize", {"content": texto, "add_special": False, "parse_special": especiais})["tokens"])


N_PREDICT_MIN = 2048
FATOR_METODO = 2.5


def texto_metodo(i):
    """Texto do método original: linhas da declaração (sem Javadoc), da primeira à última linha."""
    sin = {s["id"]: s for s in csv.DictReader(open(os.path.join(ALVOS, "sinalizados.csv"), encoding="utf-8"))}
    s = sin[i["id_metodo"]]
    linhas = open(os.path.join(FONTES, s["arquivo"]), encoding="utf-8").read().split("\n")
    return "\n".join(linhas[int(s["linha_inicio"]) - 1:int(s["linha_fim"])])


def n_predict(tokens_metodo, tokens_prompt):
    """Limite de saída: max(2048, 2,5 x tokens do método original), limitado ao espaço livre no contexto."""
    import math
    return min(max(N_PREDICT_MIN, math.ceil(FATOR_METODO * tokens_metodo)), CONTEXTO - tokens_prompt)


def contar(modelo, url):
    indice = list(csv.DictReader(open(os.path.join(PROMPTS, "indice.csv"), encoding="utf-8")))
    linhas = []
    for i in indice:
        pasta = os.path.join(PROMPTS, i["alvo"])
        classe = open(os.path.join(pasta, "classe.java"), encoding="utf-8").read()
        tk_classe = ntokens(url, classe, False)
        tk_metodo = ntokens(url, texto_metodo(i), False)
        for tipo in ("generico", "especifico"):
            texto = open(os.path.join(pasta, f"{tipo}.txt"), encoding="utf-8").read()
            fmt = prompt_formatado(modelo, url, texto)
            tk = ntokens(url, fmt, True)
            linhas.append({"alvo": i["alvo"], "prompt": tipo, "modelo": modelo, "tokens_prompt": tk,
                           "tokens_classe": tk_classe, "tokens_metodo": tk_metodo,
                           "n_predict": n_predict(tk_metodo, tk), "sobra": CONTEXTO - tk,
                           "cabe": int(tk + tk_classe <= CONTEXTO)})
    with open(os.path.join(PROMPTS, f"tokens_{modelo}.csv"), "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, list(linhas[0].keys())); w.writeheader(); w.writerows(linhas)
    print(f"{modelo}: {len(linhas)} prompts; não cabem: {sum(1 for l in linhas if not l['cabe'])}; "
          f"maior prompt: {max(l['tokens_prompt'] for l in linhas)} tokens")


def selecionar():
    sin = {s["id"]: s for s in csv.DictReader(open(os.path.join(ALVOS, "sinalizados.csv"), encoding="utf-8"))}
    indice = list(csv.DictReader(open(os.path.join(PROMPTS, "indice.csv"), encoding="utf-8")))
    cabe = {}
    for m in MODELOS:
        for l in csv.DictReader(open(os.path.join(PROMPTS, f"tokens_{m}.csv"), encoding="utf-8")):
            cabe[l["alvo"]] = cabe.get(l["alvo"], True) and l["cabe"] == "1"
    saida, excl = [], []
    for i in indice:
        s = dict(sin[i["id_metodo"]]); s["alvo"] = i["alvo"]
        s["atende_contexto"] = int(cabe[i["alvo"]])
        s["selecionado"] = int(s["atende_cobertura"] == "1" and s["atende_contexto"] == 1)
        (saida if s["selecionado"] else excl).append(s)
    campos = ["alvo"] + [k for k in saida[0] if k != "alvo"]
    with open(os.path.join(ALVOS, "alvos.csv"), "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, campos); w.writeheader(); w.writerows(saida)
    with open(os.path.join(ALVOS, "excluidos.csv"), "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, campos); w.writeheader(); w.writerows(excl)
    msg = (f"sinalizados: {len(indice)}; excluídos por cobertura: "
           f"{sum(1 for s in excl if s['atende_cobertura'] != '1')}; excluídos só por contexto: "
           f"{sum(1 for s in excl if s['atende_cobertura'] == '1' and not s['atende_contexto'])}; "
           f"selecionados: {len(saida)}")
    open(os.path.join(ALVOS, "selecao_resumo.txt"), "a", encoding="utf-8").write(msg + "\n")
    print(msg)


if __name__ == "__main__":
    cmd = sys.argv[1]
    if cmd == "gerar": gerar()
    elif cmd == "contar": contar(sys.argv[2], sys.argv[3])
    elif cmd == "selecionar": selecionar()
