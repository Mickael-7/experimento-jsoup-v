"""Testes instáveis da linha de base, a partir dos relatórios do Surefire de cada execução.

Uso: python 01_instaveis.py <pasta>
     <pasta> contém surefire_01/, surefire_02/, ... (gravadas por 01_linha_de_base.sh)

Grava em <pasta>:
  testes_instaveis.txt  testes que falharam em algumas execuções, mas não em todas; cada teste aparece
                        com o nome completo (org.jsoup.pacote.Classe.metodo) e com o nome curto
                        (Classe.metodo), que é a forma do resumo de falhas do Maven lida por 05_verificar.py
  sempre_falham.txt     testes que falharam em todas as execuções (problema do ambiente, não instabilidade)
  instaveis_resumo.txt  número de execuções, de testes por execução e as duas listas

Código de saída: 0 sem testes que sempre falham; 3 se houver algum (a verificação não deve começar).
"""
import glob
import os
import sys
import xml.etree.ElementTree as ET
from collections import Counter


def main():
    pasta = sys.argv[1]
    execucoes = sorted(d for d in glob.glob(os.path.join(pasta, "surefire_*")) if os.path.isdir(d))
    if not execucoes:
        sys.exit(f"nenhuma pasta surefire_* em {pasta}")
    falhas = Counter()
    testes_por_execucao = []
    for d in execucoes:
        n = 0
        falhos = set()
        for arq in glob.glob(os.path.join(d, "TEST-*.xml")):
            for tc in ET.parse(arq).getroot().iter("testcase"):
                n += 1
                if tc.find("failure") is not None or tc.find("error") is not None:
                    falhos.add(f"{tc.get('classname')}.{tc.get('name')}")
        testes_por_execucao.append(n)
        falhas.update(falhos)
    total = len(execucoes)
    instaveis = sorted(t for t, k in falhas.items() if k < total)
    sempre = sorted(t for t, k in falhas.items() if k == total)

    def com_nome_curto(nomes):
        saida = set()
        for t in nomes:
            saida.add(t)
            classe, metodo = t.rsplit(".", 1)
            saida.add(f"{classe.rsplit('.', 1)[-1]}.{metodo}")
        return sorted(saida)

    with open(os.path.join(pasta, "testes_instaveis.txt"), "w", encoding="utf-8", newline="\n") as f:
        f.write("".join(t + "\n" for t in com_nome_curto(instaveis)))
    with open(os.path.join(pasta, "sempre_falham.txt"), "w", encoding="utf-8", newline="\n") as f:
        f.write("".join(t + "\n" for t in sempre))
    linhas = [f"execuções: {total}",
              f"testes por execução: {sorted(set(testes_por_execucao))}",
              f"testes instáveis (falharam em 1 a {total - 1} execuções): {len(instaveis)}"]
    linhas += [f"  {t}: falhou em {falhas[t]} de {total}" for t in instaveis]
    linhas.append(f"testes que falharam em todas as execuções: {len(sempre)}")
    linhas += [f"  {t}" for t in sempre]
    with open(os.path.join(pasta, "instaveis_resumo.txt"), "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(linhas) + "\n")
    print("\n".join(linhas))
    sys.exit(3 if sempre else 0)


if __name__ == "__main__":
    main()
