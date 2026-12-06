#!/usr/bin/env bash
# Prepara uma máquina Linux (Ubuntu ou Debian, GPU NVIDIA) para a coleta do experimento.
#
#   1. pacotes do sistema (Java 17, git, cmake, compiladores, Python)
#   2. Maven 3.9.11 e PMD 7.26.0 em ferramentas/
#   3. llama.cpp b13019 (commit 7f6ead10d), compilado com CUDA
#   4. modelos GGUF, com conferência do SHA-256 contra experimento/config/modelos_sha256.txt
#   5. jsoup no commit b85c4ab2, suíte executada uma vez com acesso à rede (preenche o ~/.m2 para o modo offline)
#   6. refatool (JavaParser) e ambiente Python
#   7. registro das versões em experimento/config/versoes_linux.md
#   8. teste da máquina no alvo HtmlTreeBuilderState.InBody.inBodyStartTag@289 (scripts/teste_maquina.py)
#
# Uso: bash setup_linux.sh [--sem-teste]
# Pode ser executado de novo: etapas já concluídas são puladas.
# Variáveis opcionais: FERRAMENTAS (pasta das ferramentas), HF_TOKEN (download do Hugging Face).
set -euo pipefail

RAIZ="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
EXP="$RAIZ/experimento"
FERR="${FERRAMENTAS:-$RAIZ/ferramentas}"
LOGS="$EXP/dados/logs/setup"
TMPD="$FERR/.downloads"
mkdir -p "$FERR" "$LOGS" "$TMPD"

MAVEN_VER=3.9.11
PMD_VER=7.26.0
LLAMA_TAG=b13019
LLAMA_COMMIT=7f6ead10d
JSOUP_COMMIT=b85c4ab23020632871216a3be9925e99bdead540
JSOUP_TESTES=2631
URL_QWEN=https://huggingface.co/Qwen/Qwen3-8B-GGUF/resolve/main/Qwen3-8B-Q4_K_M.gguf
URL_LLAMA=https://huggingface.co/bartowski/Meta-Llama-3.1-8B-Instruct-GGUF/resolve/main/Meta-Llama-3.1-8B-Instruct-Q4_K_M.gguf

etapa() { echo; echo "== $*"; }
aviso() { echo "AVISO: $*" >&2; }
falha() { echo "ERRO: $*" >&2; exit 1; }

# Em contêineres (RunPod e similares) o nproc mostra as CPUs do servidor físico; a cota do cgroup
# é o que o contêiner pode usar de fato.
CPUS="$(nproc)"
if [[ -r /sys/fs/cgroup/cpu.max ]] && read -r cota periodo < /sys/fs/cgroup/cpu.max && [[ "$cota" != max ]]; then
  CPUS=$(( cota / periodo > 0 ? cota / periodo : 1 ))
fi
MEM_LIMITE=""
if [[ -r /sys/fs/cgroup/memory.max ]] && [[ "$(cat /sys/fs/cgroup/memory.max)" != max ]]; then
  MEM_LIMITE="$(( $(cat /sys/fs/cgroup/memory.max) / 1073741824 )) GiB"
fi

SUDO=""
[[ $EUID -ne 0 ]] && SUDO=sudo
command -v apt-get > /dev/null || falha "este script supõe Ubuntu ou Debian (apt-get)"

# ---------------------------------------------------------------------------------------------
etapa "1. pacotes do sistema"
$SUDO apt-get update -q
$SUDO env DEBIAN_FRONTEND=noninteractive apt-get install -y -q \
  openjdk-17-jdk-headless git curl unzip ca-certificates build-essential cmake \
  python3 python3-venv python3-pip tmux rsync libcurl4-openssl-dev
JAVA_HOME="$(ls -d /usr/lib/jvm/java-17-openjdk-* | sed -n 1p)"
[[ -x "$JAVA_HOME/bin/javac" ]] || falha "JDK 17 não encontrado em /usr/lib/jvm"
export JAVA_HOME PATH="$JAVA_HOME/bin:$PATH"

# ---------------------------------------------------------------------------------------------
etapa "2. Maven $MAVEN_VER e PMD $PMD_VER"
MVN="$FERR/apache-maven-$MAVEN_VER/bin/mvn"
if [[ ! -x "$MVN" ]]; then
  url="https://archive.apache.org/dist/maven/maven-3/$MAVEN_VER/binaries/apache-maven-$MAVEN_VER-bin.tar.gz"
  curl -fsSL --retry 5 -o "$TMPD/maven.tar.gz" "$url"
  curl -fsSL --retry 5 -o "$TMPD/maven.tar.gz.sha512" "$url.sha512"
  echo "$(cut -d' ' -f1 "$TMPD/maven.tar.gz.sha512")  $TMPD/maven.tar.gz" | sha512sum -c - \
    || falha "SHA-512 do Maven não confere"
  tar xzf "$TMPD/maven.tar.gz" -C "$FERR"
fi
"$MVN" -v | sed -n 1p

PMD="$FERR/pmd-bin-$PMD_VER/bin/pmd"
if [[ ! -x "$PMD" ]]; then
  curl -fsSL --retry 5 -o "$TMPD/pmd.zip" \
    "https://github.com/pmd/pmd/releases/download/pmd_releases%2F$PMD_VER/pmd-dist-$PMD_VER-bin.zip"
  unzip -q -o "$TMPD/pmd.zip" -d "$FERR"
  sha256sum "$TMPD/pmd.zip" | cut -d' ' -f1 > "$FERR/pmd-bin-$PMD_VER/.sha256_zip"
fi
"$PMD" --version 2>&1 | grep -m1 -E "^PMD [0-9]" || true

# ---------------------------------------------------------------------------------------------
etapa "3. llama.cpp $LLAMA_TAG com CUDA"
command -v nvidia-smi > /dev/null && nvidia-smi > /dev/null || falha "nvidia-smi não funciona: a máquina precisa de GPU NVIDIA com driver"
nvidia-smi --query-gpu=name,driver_version,memory.total --format=csv,noheader
NVCC="$(command -v nvcc || true)"
[[ -z "$NVCC" && -x /usr/local/cuda/bin/nvcc ]] && NVCC=/usr/local/cuda/bin/nvcc
if [[ -z "$NVCC" ]]; then
  aviso "nvcc não encontrado; instalando nvidia-cuda-toolkit do apt. Prefira uma imagem 'CUDA devel' (por exemplo nvidia/cuda:12.x-devel-ubuntu22.04)."
  $SUDO env DEBIAN_FRONTEND=noninteractive apt-get install -y -q nvidia-cuda-toolkit
  NVCC="$(command -v nvcc)" || falha "nvcc continua ausente"
fi
"$NVCC" --version | tail -2
LL="$FERR/llama.cpp"
SERVIDOR="$LL/build/bin/llama-server"
if [[ ! -x "$SERVIDOR" ]]; then
  [[ -d "$LL/.git" ]] || git clone -q --depth 1 --branch "$LLAMA_TAG" https://github.com/ggml-org/llama.cpp "$LL"
  [[ "$(git -C "$LL" rev-parse HEAD)" == "$LLAMA_COMMIT"* ]] || falha "llama.cpp: a tag $LLAMA_TAG não aponta para $LLAMA_COMMIT"
  ARQ="$(nvidia-smi --query-gpu=compute_cap --format=csv,noheader 2>/dev/null | sed -n 1p | tr -d ' .' || true)"
  OPCOES_CMAKE=(-DGGML_CUDA=ON -DCMAKE_BUILD_TYPE=Release -DCMAKE_CUDA_COMPILER="$NVCC" -DLLAMA_BUILD_TESTS=OFF)
  [[ -n "$ARQ" ]] && OPCOES_CMAKE+=(-DCMAKE_CUDA_ARCHITECTURES="$ARQ")
  echo "cmake ${OPCOES_CMAKE[*]}" | tee "$LOGS/llama_cmake_opcoes.txt"
  cmake -S "$LL" -B "$LL/build" "${OPCOES_CMAKE[@]}" > "$LOGS/llama_cmake.log" 2>&1 \
    || falha "cmake do llama.cpp falhou; ver $LOGS/llama_cmake.log"
  cmake --build "$LL/build" --config Release -j "$CPUS" --target llama-server > "$LOGS/llama_build.log" 2>&1 \
    || falha "compilação do llama.cpp falhou; ver $LOGS/llama_build.log"
fi
"$SERVIDOR" --version 2>&1 | tail -2

# ---------------------------------------------------------------------------------------------
etapa "4. modelos GGUF"
MOD="$FERR/modelos"
mkdir -p "$MOD"
baixar() {  # nome url
  [[ -f "$MOD/$1" ]] && return 0
  echo "baixando $1"
  curl -fL --retry 10 --retry-delay 5 -C - ${HF_TOKEN:+-H "Authorization: Bearer $HF_TOKEN"} \
    -o "$MOD/$1.parcial" "$2" || falha "download de $1 falhou; execute de novo para retomar"
  mv "$MOD/$1.parcial" "$MOD/$1"
}
baixar Qwen3-8B-Q4_K_M.gguf "$URL_QWEN"
baixar Meta-Llama-3.1-8B-Instruct-Q4_K_M.gguf "$URL_LLAMA"
echo "conferindo SHA-256 (alguns minutos)"
while read -r hash nome; do
  nome="${nome#\*}"
  calc="$(sha256sum "$MOD/$nome" | cut -d' ' -f1)"
  if [[ "$calc" != "$hash" ]]; then
    mv "$MOD/$nome" "$MOD/$nome.invalido"
    falha "SHA-256 de $nome não confere (esperado $hash, obtido $calc); arquivo renomeado para .invalido. \
Se o arquivo no Hugging Face mudou, copie para $MOD o GGUF usado no piloto."
  fi
  echo "$nome: OK $calc"
done < "$EXP/config/modelos_sha256.txt"

# ---------------------------------------------------------------------------------------------
etapa "5. jsoup $JSOUP_COMMIT"
J="$FERR/jsoup"
[[ -d "$J/.git" ]] || git clone -q https://github.com/jhy/jsoup.git "$J"
if [[ "$(git -C "$J" rev-parse HEAD)" != "$JSOUP_COMMIT" ]]; then
  git -C "$J" checkout -q --detach "$JSOUP_COMMIT"
fi
[[ "$(git -C "$J" rev-parse HEAD)" == "$JSOUP_COMMIT" ]] || falha "jsoup não está em $JSOUP_COMMIT"
[[ -z "$(git -C "$J" status --porcelain --untracked-files=no)" ]] || falha "o jsoup em $J tem alterações locais"
LOG_JSOUP="$LOGS/jsoup_mvn_test_online.log"
if ! grep -q "BUILD SUCCESS" "$LOG_JSOUP" 2>/dev/null; then
  echo "rodando a suíte do jsoup com acesso à rede (baixa as dependências para o modo offline)"
  (cd "$J" && "$MVN" -B test) > "$LOG_JSOUP" 2>&1 || true
fi
RESUMO="$(grep -E '^\[(INFO|ERROR|WARNING)\] Tests run: [0-9]+, Failures' "$LOG_JSOUP" | tail -1 || true)"
echo "${RESUMO:-sem resumo de testes}"
[[ -n "$RESUMO" ]] || falha "a suíte do jsoup não rodou; ver $LOG_JSOUP"
grep -q "Tests run: $JSOUP_TESTES, Failures: 0, Errors: 0" <<< "$RESUMO" \
  || aviso "a suíte não terminou com $JSOUP_TESTES testes sem falhas nesta máquina; o rodar_coleta.sh repete a linha de base e decide"
(cd "$J" && "$MVN" -B -o -q validate) > /dev/null 2>&1 || falha "o Maven não funciona em modo offline; ver $LOG_JSOUP"

# ---------------------------------------------------------------------------------------------
etapa "6. refatool e ambiente Python"
if [[ ! -f "$EXP/scripts/refatool/target/refatool-1.0.jar" ]]; then
  (cd "$EXP/scripts/refatool" && "$MVN" -B -q package) > "$LOGS/refatool.log" 2>&1 \
    || falha "compilação do refatool falhou; ver $LOGS/refatool.log"
fi
echo "refatool: $EXP/scripts/refatool/target/refatool-1.0.jar"
PY=python3
if [[ ! -x "$EXP/.venv/bin/python" ]]; then
  python3 -m venv "$EXP/.venv" || aviso "não foi possível criar o .venv"
fi
if [[ -x "$EXP/.venv/bin/python" ]]; then
  PY="$EXP/.venv/bin/python"
  "$PY" -m pip install -q -r "$EXP/config/requirements.txt" > "$LOGS/pip.log" 2>&1 \
    || aviso "pacotes de análise não instalados (ver $LOGS/pip.log); a coleta usa só a biblioteca padrão, eles servem a 06 e 07"
fi

# Ambiente lido pelo rodar_coleta.sh (e útil num shell interativo: source ferramentas/ambiente.sh).
{
  echo "# Gerado por setup_linux.sh em $(date -Iseconds)"
  echo "export FERRAMENTAS=\"$FERR\""
  echo "export JAVA_HOME=\"$JAVA_HOME\""
  echo "export PATH=\"$JAVA_HOME/bin:$FERR/apache-maven-$MAVEN_VER/bin:$FERR/pmd-bin-$PMD_VER/bin:\$PATH\""
  echo "export LLAMA_SERVER=\"$SERVIDOR\""
  echo "export PY=\"$PY\""
  if [[ -d /usr/local/cuda/lib64 ]]; then
    echo "export LD_LIBRARY_PATH=\"/usr/local/cuda/lib64:\${LD_LIBRARY_PATH:-}\""
  fi
} > "$FERR/ambiente.sh"
# shellcheck disable=SC1091
source "$FERR/ambiente.sh"

# ---------------------------------------------------------------------------------------------
etapa "7. registro das versões"
V="$EXP/config/versoes_linux.md"
{
  echo "# Versões e configuração da máquina Linux, registradas em $(date -Iseconds)"
  echo
  echo "## Sistema"
  echo "- $(. /etc/os-release && echo "$PRETTY_NAME"); kernel $(uname -r)"
  echo "- CPU: $(grep -m1 'model name' /proc/cpuinfo | cut -d: -f2 | sed 's/^ //'); $(nproc) CPUs lógicas no servidor, $CPUS disponíveis para o contêiner (cgroup)"
  echo "- Memória: $(free -g | awk '/Mem:/ {print $2}') GB no servidor${MEM_LIMITE:+, limite do contêiner $MEM_LIMITE (cgroup)}"
  echo "- GPU: $(nvidia-smi --query-gpu=name,driver_version,memory.total --format=csv,noheader | paste -sd ';')"
  echo "- CUDA (nvcc): $("$NVCC" --version | grep -o 'release [0-9.]*' | sed -n 1p)"
  echo
  echo "## Ferramentas"
  echo "- Java: $(java -version 2>&1 | sed -n 1p)"
  echo "- Maven: $("$MVN" -v | sed -n 1p)"
  echo "- PMD: $("$PMD" --version 2>&1 | grep -m1 -E '^PMD [0-9]' || true); SHA-256 do zip: $(cat "$FERR/pmd-bin-$PMD_VER/.sha256_zip" 2>/dev/null || echo 'não registrado')"
  echo "- Python: $("$PY" --version 2>&1)"
  echo "- jsoup: $(git -C "$J" rev-parse HEAD)"
  echo "- llama.cpp: $("$SERVIDOR" --version 2>&1 | grep -i version | sed -n 1p); commit $(git -C "$LL" rev-parse HEAD 2>/dev/null || echo '?'); backend CUDA"
  echo "- Opções do cmake: $(cat "$LOGS/llama_cmake_opcoes.txt" 2>/dev/null || echo 'não registradas')"
  echo
  echo "## Modelos (SHA-256 conferidos)"
  sed 's/^/- /' "$EXP/config/modelos_sha256.txt"
  echo
  echo "## Servidor e geração"
  echo "Mesmos argumentos, parâmetros de amostragem, sementes e limites de saída definidos em scripts/04_gerar.py"
  echo "e scripts/03_prompts.py; o comando exato de cada sessão fica em dados/logs/servidor/*_sessao.json."
} > "$V"
cat "$V"

# ---------------------------------------------------------------------------------------------
if [[ "${1:-}" != "--sem-teste" ]]; then
  etapa "8. teste da máquina no alvo inBodyStartTag"
  export PYTHONIOENCODING=utf-8 PYTHONUNBUFFERED=1
  if ! "$PY" "$EXP/scripts/teste_maquina.py" 2>&1 | tee "$LOGS/teste_maquina.log"; then
    falha "o teste da máquina encontrou problemas; ver $EXP/dados/teste_maquina/resumo.txt"
  fi
fi

echo
echo "Máquina pronta. Para a coleta: bash rodar_coleta.sh --segundo-plano"
