"""Caminhos das ferramentas e dos dados, iguais em Linux e Windows.

Tudo é resolvido a partir da posição deste arquivo (experimento/scripts/). As ferramentas ficam, por
padrão, em ../ferramentas em relação à pasta experimento/, como deixa o setup_linux.sh. Variáveis de
ambiente têm precedência:
  FERRAMENTAS   pasta das ferramentas
  MODELOS_DIR   pasta dos arquivos GGUF (padrão: $FERRAMENTAS/modelos)
  MVN, PMD      executáveis do Maven 3.9.11 e do PMD 7.26.0
  LLAMA_SERVER  executável do llama-server
"""
import os

WINDOWS = os.name == "nt"
RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))  # experimento/
DADOS = os.path.join(RAIZ, "dados")
CONFIG = os.path.join(RAIZ, "config")
FERR = os.path.abspath(os.environ.get("FERRAMENTAS") or os.path.join(os.path.dirname(RAIZ), "ferramentas"))
MODELOS_DIR = os.environ.get("MODELOS_DIR") or os.path.join(FERR, "modelos")
JSOUP = os.path.join(FERR, "jsoup")
FONTES = os.path.join(JSOUP, "src", "main", "java")
WORKTREES = os.path.join(FERR, "wt")
REFATOOL = os.path.join(RAIZ, "scripts", "refatool", "target", "refatool-1.0.jar")


def _executavel(var, candidatos):
    """Valor da variável de ambiente, ou o primeiro candidato existente, ou o primeiro candidato."""
    if os.environ.get(var):
        return os.environ[var]
    for c in candidatos:
        if os.path.isfile(c):
            return c
    return candidatos[0]


_EXE = ".exe" if WINDOWS else ""
MVN = _executavel("MVN", [os.path.join(FERR, "apache-maven-3.9.11", "bin", "mvn.cmd" if WINDOWS else "mvn")])
PMD = _executavel("PMD", [os.path.join(FERR, "pmd-bin-7.26.0", "bin", "pmd.bat" if WINDOWS else "pmd")])
LLAMA_SERVER = _executavel("LLAMA_SERVER", [
    os.path.join(FERR, "llama.cpp", "build", "bin", "llama-server" + _EXE),  # compilado (Linux, CUDA)
    os.path.join(FERR, "llama.cpp", "llama-server" + _EXE),                  # pacote binário (Windows, Vulkan)
])


def ausentes(*extras):
    """Lista os arquivos necessários à coleta que não existem."""
    itens = {"llama-server": LLAMA_SERVER, "Maven": MVN, "PMD": PMD, "refatool": REFATOOL,
             "jsoup": os.path.join(JSOUP, "pom.xml")}
    itens.update({os.path.basename(e): e for e in extras})
    return [f"{k}: {v}" for k, v in itens.items() if not os.path.exists(v)]
