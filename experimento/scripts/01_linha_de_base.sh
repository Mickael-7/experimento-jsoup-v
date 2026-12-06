#!/usr/bin/env bash
# Linha de base: executa a suíte do jsoup N vezes no commit b85c4ab2, sem alterações, para detectar
# testes instáveis (01_instaveis.py), e opcionalmente mede a cobertura com o JaCoCo 0.8.16.
#
# Uso: bash scripts/01_linha_de_base.sh [pasta] [execucoes] [--jacoco]
#   pasta      relativa a dados/logs/ (padrão: linha_de_base)
#   execucoes  número de execuções (padrão: 10)
#   --jacoco   também mede a cobertura e copia o jacoco.xml para dados/alvos/ (insumo da seleção)
#
# Pode ser interrompido e executado de novo: execuções já concluídas são puladas.
# Código de saída: 0 se nenhum teste falhou em todas as execuções; 3 caso contrário; 1 em erro.
set -uo pipefail

EXP="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
FERR="${FERRAMENTAS:-$(dirname "$EXP")/ferramentas}"
MVN="${MVN:-$FERR/apache-maven-3.9.11/bin/mvn}"
JSOUP="$FERR/jsoup"
BASE=b85c4ab23020632871216a3be9925e99bdead540
PY="${PY:-python3}"

PASTA="${1:-linha_de_base}"
N="${2:-10}"
JACOCO=0
[[ "${3:-}" == "--jacoco" || "${1:-}" == "--jacoco" ]] && JACOCO=1
[[ "$PASTA" == "--jacoco" ]] && PASTA=linha_de_base
LOGS="$EXP/dados/logs/$PASTA"
mkdir -p "$LOGS"

cd "$JSOUP" || { echo "jsoup não encontrado em $JSOUP" >&2; exit 1; }
if [[ "$(git rev-parse HEAD)" != "$BASE" ]]; then
  echo "o jsoup em $JSOUP não está no commit $BASE" >&2; exit 1
fi
if [[ -n "$(git status --porcelain --untracked-files=no)" ]]; then
  echo "o jsoup em $JSOUP tem alterações locais" >&2; exit 1
fi

for i in $(seq -w 1 "$N"); do
  [[ -f "$LOGS/surefire_$i/.concluida" ]] && continue
  rm -rf target/surefire-reports "$LOGS/surefire_$i"
  "$MVN" -B -o test > "$LOGS/execucao_$i.log" 2>&1
  status=$?
  mkdir -p "$LOGS/surefire_$i"
  cp target/surefire-reports/*.xml "$LOGS/surefire_$i/" 2>/dev/null
  if ! ls "$LOGS/surefire_$i"/TEST-*.xml > /dev/null 2>&1; then
    # Sem relatórios a suíte nem rodou (dependência ausente no modo offline, falha de compilação...).
    echo "execucao $i exit=$status sem relatórios do surefire; ver $LOGS/execucao_$i.log" >&2
    exit 1
  fi
  touch "$LOGS/surefire_$i/.concluida"
  echo "execucao $i exit=$status $(grep -E '^\[(INFO|ERROR|WARNING)\] Tests run: [0-9]+, Failures' "$LOGS/execucao_$i.log" | tail -1)" \
    | tee -a "$LOGS/resumo.txt"
done

if [[ $JACOCO == 1 ]]; then
  # O pom do jsoup fixa o argLine do surefire, então o prepare-agent não tem efeito; o agente entra
  # por JAVA_TOOL_OPTIONS, como na medição registrada em dados/logs/linha_de_base/jacoco_testes.log.
  "$MVN" -B dependency:get -Dartifact=org.jacoco:org.jacoco.agent:0.8.16:jar:runtime > "$LOGS/jacoco_agente.log" 2>&1
  AGENTE="$HOME/.m2/repository/org/jacoco/org.jacoco.agent/0.8.16/org.jacoco.agent-0.8.16-runtime.jar"
  EXEC="$JSOUP/target/jacoco-baseline.exec"
  rm -f "$EXEC"
  JAVA_TOOL_OPTIONS="-javaagent:$AGENTE=destfile=$EXEC,includes=org.jsoup.*" \
    "$MVN" -B -o test > "$LOGS/jacoco_testes.log" 2>&1
  echo "jacoco testes exit=$?" | tee -a "$LOGS/resumo.txt"
  "$MVN" -B org.jacoco:jacoco-maven-plugin:0.8.16:report -Djacoco.dataFile="$EXEC" > "$LOGS/jacoco_relatorio.log" 2>&1
  echo "jacoco relatorio exit=$?" | tee -a "$LOGS/resumo.txt"
  cp target/site/jacoco/jacoco.xml "$EXP/dados/alvos/jacoco.xml"
  cp "$EXEC" "$EXP/dados/alvos/jacoco-baseline.exec"
fi

"$PY" "$EXP/scripts/01_instaveis.py" "$LOGS"
