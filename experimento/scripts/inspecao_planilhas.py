"""Planilhas dos dois avaliadores da inspeção manual (avaliador_A.xlsx e avaliador_B.xlsx).

Uso: python inspecao_planilhas.py      (pasta de dados em DADOS_EXPERIMENTO; padrão: experimento/dados)

Lê <dados>/inspecao/chave_anonima.csv (inspecao_fichas.py) e grava, em <dados>/inspecao/:
  avaliador_A.xlsx, avaliador_B.xlsx   planilhas idênticas, uma linha por ficha, com listas suspensas
  pre_preenchidas.csv                  fichas pré-preenchidas e o motivo

Pré-preenchimento (decisão registrada no README): quando a classe integrada difere da original apenas
em comentários e espaços fora de literais de texto, o código compilado é o mesmo e a resposta não pode
alterar o comportamento nem o escopo. Nessas fichas, as duas planilhas já trazem
comportamento_alterado = não, tipo_alteracao = não se aplica, escopo_indevido = não, todas as
refatorações = não e qualidade_nomes = 2 (nomes idênticos aos originais), com a coluna pre_preenchida
= sim e as células destacadas. O avaliador pode corrigi-las. Como essas fichas concordam por
construção, inspecao_kappa.py calcula a concordância com e sem elas.
"""
import csv
import os

from openpyxl import Workbook
from openpyxl.formatting.rule import FormulaRule
from openpyxl.styles import Alignment, Font, PatternFill
from openpyxl.utils import get_column_letter
from openpyxl.worksheet.datavalidation import DataValidation

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
D = os.path.abspath(os.environ.get("DADOS_EXPERIMENTO", os.path.join(RAIZ, "dados")))
INS = os.path.join(D, "inspecao")

SIM_NAO = ["sim", "não"]
TIPOS = ["ordem de efeitos colaterais", "tratamento de nulos", "exceções lançadas", "valor de retorno", "outro",
         "não se aplica"]
REFATORACOES = [
    ("ref_extrair_funcao", "Extrair Função",
     "Transforma um fragmento de código em uma nova função cujo nome explica o seu propósito, substituindo "
     "o fragmento por uma chamada a ela (Extract Function; Extract Method na 1ª edição)."),
    ("ref_decompor_condicional", "Decompor Condicional",
     "Extrai a condição e cada ramo de uma condicional complexa para funções com nomes que revelam a intenção "
     "(Decompose Conditional)."),
    ("ref_clausulas_de_guarda", "Substituir Condicional Aninhada por Cláusulas de Guarda",
     "Trata os casos especiais com verificações e retornos antecipados, deixando o fluxo principal sem "
     "aninhamento (Replace Nested Conditional with Guard Clauses)."),
    ("ref_consolidar_condicional", "Consolidar Expressão Condicional",
     "Combina uma sequência de verificações que levam ao mesmo resultado em uma única expressão condicional, "
     "em geral extraída para uma função (Consolidate Conditional Expression)."),
    ("ref_renomear_variavel", "Renomear Variável",
     "Muda o nome de uma variável, parâmetro ou campo para que expresse melhor o que guarda (Rename Variable)."),
    ("ref_alterar_declaracao", "Alterar Declaração de Função",
     "Muda o nome ou a lista de parâmetros de uma função existente, atualizando suas chamadas "
     "(Change Function Declaration; inclui Rename Function, Add Parameter e Remove Parameter)."),
    ("ref_substituir_laco", "Substituir Laço por Outra Estrutura",
     "Substitui um laço por um pipeline de coleção (streams) ou por outra construção equivalente, como uma "
     "chamada de biblioteca (Replace Loop with Pipeline e variações)."),
    ("ref_remover_codigo_morto", "Remover Código Morto ou Redundante",
     "Elimina código que nunca é executado ou cujo efeito é repetido ou nulo (Remove Dead Code)."),
    ("ref_outra", "Outra", "Outra refatoração do catálogo; descreva-a na coluna ref_outra_qual."),
]
COLUNAS = (["codigo", "ficha", "metodo_alvo", "pre_preenchida", "comportamento_alterado", "tipo_alteracao",
            "escopo_indevido", "descricao"] + [c for c, _, _ in REFATORACOES] +
           ["ref_outra_qual", "qualidade_nomes", "observacoes"])
LARGURAS = {"codigo": 8, "ficha": 11, "metodo_alvo": 48, "pre_preenchida": 9, "comportamento_alterado": 13,
            "tipo_alteracao": 26, "escopo_indevido": 11, "descricao": 50, "ref_outra_qual": 25,
            "qualidade_nomes": 10, "observacoes": 45}

CRITERIOS = (
    "Texto da Seção 3.5 do artigo (protocolo fixado antes da coleta): \"A inspeção manual tem dois objetivos: "
    "identificar alterações de comportamento não exercitadas pelos testes, como mudança na ordem de efeitos "
    "colaterais, no tratamento de nulos ou nas exceções lançadas, e mudanças de escopo indevidas, como alteração "
    "da API pública; e registrar as refatorações do catálogo de Fowler efetivamente aplicadas e a qualidade dos "
    "nomes atribuídos aos novos métodos e variáveis, em escala de três níveis.\"")


def tokens_java(t):
    """Sequência de tokens sem comentários nem espaços; literais de texto e de caractere preservados."""
    out, i, n, atual = [], 0, len(t), []

    def fecha():
        if atual:
            out.append("".join(atual))
            atual.clear()
    while i < n:
        if t.startswith("//", i):
            fecha(); j = t.find("\n", i); i = n if j < 0 else j
        elif t.startswith("/*", i):
            fecha(); j = t.find("*/", i + 2); i = n if j < 0 else j + 2
        elif t.startswith('"""', i):
            fecha(); j = t.find('"""', i + 3); j = n if j < 0 else j + 3; out.append(t[i:j]); i = j
        elif t[i] in "\"'":
            fecha(); q, j = t[i], i + 1
            while j < n and t[j] != q:
                j += 2 if t[j] == "\\" else 1
            out.append(t[i:j + 1]); i = j + 1
        elif t[i].isspace():
            fecha(); i += 1
        else:
            atual.append(t[i]); i += 1
    fecha()
    return out


def so_comentarios_ou_espacos(codigo, id_):
    m, alvo, pr, rep = id_.split("|")
    orig = open(os.path.join(D, "prompts", alvo, "classe.java"), encoding="utf-8").read()
    integ = open(os.path.join(D, "logs", "integracao", m, alvo, f"{pr}_{rep}.java"), encoding="utf-8").read()
    return tokens_java(orig) == tokens_java(integ), orig == integ


def instrucoes(ws, n_pre):
    ws.column_dimensions["A"].width = 34
    ws.column_dimensions["B"].width = 110
    negrito = Font(bold=True)
    linhas = [
        ("INSPEÇÃO MANUAL DAS SOLUÇÕES", ""),
        ("Avaliação independente",
         "Cada avaliador preenche a própria planilha sozinho. Os dois avaliadores não conversam sobre as fichas, "
         "não trocam planilhas e não consultam o arquivo chave_anonima.csv até a etapa de concordância e "
         "consenso (Etapa 4). As fichas não identificam o modelo, o prompt nem a repetição."),
        ("Material", "Abra fichas/index.html. Cada linha desta planilha corresponde a uma ficha (S001 a S100). "
                     "Todas as soluções compilaram e passaram nos 2.631 testes do jsoup."),
        ("Critérios", CRITERIOS),
        ("comportamento_alterado",
         "sim, se a solução altera algum comportamento observável do método ou da classe que os testes não "
         "detectaram, como mudança na ordem de efeitos colaterais, no tratamento de nulos, nas exceções lançadas "
         "ou no valor de retorno para alguma entrada; não, caso contrário."),
        ("tipo_alteracao", "Tipo principal da alteração: ordem de efeitos colaterais, tratamento de nulos, "
                           "exceções lançadas, valor de retorno ou outro. Use \"não se aplica\" quando "
                           "comportamento_alterado = não."),
        ("escopo_indevido", "sim, se a solução faz mudança de escopo indevida, como alteração da API pública, da "
                            "visibilidade de membros existentes ou de outros métodos além do alvo; não, caso "
                            "contrário. Novos métodos privados criados por extração não são escopo indevido."),
        ("descricao", "Obrigatória se comportamento_alterado ou escopo_indevido for sim: descreva a alteração e, "
                      "se possível, uma entrada que a evidencie. A célula fica vermelha enquanto faltar."),
        ("Refatorações aplicadas", "Uma coluna sim/não para cada refatoração abaixo. Marque sim para todas as "
                                   "efetivamente aplicadas no método-alvo ou nos métodos novos."),
    ]
    linhas += [(nome, defin) for _, nome, defin in REFATORACOES]
    linhas += [
        ("qualidade_nomes", "Nomes dos novos métodos e variáveis, em relação ao original: 1 = piores ou enganosos; "
                            "2 = equivalentes ou genéricos; 3 = mais claros, que revelam a intenção. Se não houver "
                            "nomes novos, avalie os nomes do método refatorado em relação ao original."),
        ("observacoes", "Texto livre."),
        ("Linhas pré-preenchidas",
         f"{n_pre} fichas (coluna pre_preenchida = sim, células em azul) diferem da classe original apenas em "
         "comentários e espaços, conforme comparação automática do código sem comentários e espaços (literais "
         "de texto preservados). Nelas, a avaliação já vem preenchida como sem alteração de comportamento, sem "
         "escopo indevido, sem refatorações e nomes equivalentes (2). Confira a ficha e corrija se discordar."),
    ]
    for i, (a, b) in enumerate(linhas, 1):
        ws.cell(i, 1, a).font = negrito
        c = ws.cell(i, 2, b)
        c.alignment = Alignment(wrap_text=True, vertical="top")
        ws.cell(i, 1).alignment = Alignment(wrap_text=True, vertical="top")
    ws["A1"].font = Font(bold=True, size=13)


def planilha(caminho, linhas, n_pre):
    wb = Workbook()
    ws = wb.active
    ws.title = "Avaliação"
    ws.append(COLUNAS)
    for c in ws[1]:
        c.font = Font(bold=True)
        c.alignment = Alignment(wrap_text=True, vertical="top")
    azul = PatternFill("solid", fgColor="DDEBF7")
    for r in linhas:
        ws.append([r.get(c, "") for c in COLUNAS])
        i = ws.max_row
        ws.cell(i, 2).hyperlink = f"fichas/{r['codigo']}.html"
        ws.cell(i, 2).font = Font(color="0563C1", underline="single")
        if r["pre_preenchida"] == "sim":
            for j in range(4, len(COLUNAS) + 1):
                ws.cell(i, j).fill = azul
    ult = ws.max_row
    col = {c: get_column_letter(i + 1) for i, c in enumerate(COLUNAS)}

    def lista(valores, colunas):
        dv = DataValidation(type="list", formula1='"' + ",".join(valores) + '"', allow_blank=True,
                            showErrorMessage=True, errorTitle="Valor inválido",
                            error="Escolha um valor da lista.")
        ws.add_data_validation(dv)
        for c in colunas:
            dv.add(f"{col[c]}2:{col[c]}{ult}")
    lista(SIM_NAO, ["comportamento_alterado", "escopo_indevido"] + [c for c, _, _ in REFATORACOES])
    lista(TIPOS, ["tipo_alteracao"])
    lista(["1", "2", "3"], ["qualidade_nomes"])
    vermelho = PatternFill("solid", fgColor="F8C4C4")
    ws.conditional_formatting.add(
        f"{col['descricao']}2:{col['descricao']}{ult}",
        FormulaRule(formula=[f'AND(OR(${col["comportamento_alterado"]}2="sim",${col["escopo_indevido"]}2="sim"),'
                             f'LEN(TRIM(${col["descricao"]}2))=0)'], fill=vermelho))
    for c in COLUNAS:
        ws.column_dimensions[col[c]].width = LARGURAS.get(c, 12)
    ws.row_dimensions[1].height = 45
    ws.freeze_panes = "D2"
    instrucoes(wb.create_sheet("Instruções"), n_pre)
    wb.move_sheet("Instruções", offset=-1)
    wb.active = 1
    wb.save(caminho)


def main():
    chave = list(csv.DictReader(open(os.path.join(INS, "chave_anonima.csv"), encoding="utf-8")))
    alvos = {r["alvo"]: r for r in csv.DictReader(open(os.path.join(D, "alvos", "alvos.csv"), encoding="utf-8"))}
    linhas, pre = [], []
    for k in chave:
        al = alvos[k["id"].split("|")[1]]
        r = {"codigo": k["codigo"], "ficha": k["codigo"],
             "metodo_alvo": f"{al['conteiner']}.{al['nome']}({al['parametros']})", "pre_preenchida": "não"}
        so_fmt, identica = so_comentarios_ou_espacos(k["codigo"], k["id"])
        if so_fmt:
            motivo = "classe idêntica à original" if identica else "diferenças apenas em comentários e espaços"
            r.update({"pre_preenchida": "sim", "comportamento_alterado": "não", "tipo_alteracao": "não se aplica",
                      "escopo_indevido": "não", "qualidade_nomes": 2,
                      "observacoes": f"Pré-preenchida: {motivo} (comparação automática)."})
            r.update({c: "não" for c, _, _ in REFATORACOES})
            pre.append({"codigo": k["codigo"], "motivo": motivo})
        linhas.append(r)
    for av in ("A", "B"):
        planilha(os.path.join(INS, f"avaliador_{av}.xlsx"), linhas, len(pre))
    with open(os.path.join(INS, "pre_preenchidas.csv"), "w", encoding="utf-8", newline="") as f:
        w = csv.DictWriter(f, ["codigo", "motivo"], lineterminator="\n")
        w.writeheader()
        w.writerows(pre)
    print(f"{len(linhas)} linhas por planilha; pré-preenchidas: {len(pre)} "
          f"({sum(p['motivo'].startswith('classe') for p in pre)} idênticas, "
          f"{sum(p['motivo'].startswith('dif') for p in pre)} só comentários e espaços)")


if __name__ == "__main__":
    main()
