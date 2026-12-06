#!/usr/bin/env bash
# Coleta completa, em paralelo:
#   geração      Qwen3 8B e depois Llama 3.1 8B (scripts/04_gerar.py), na GPU
#   linha de base 10 execuções da suíte do jsoup nesta máquina (scripts/01_linha_de_base.sh), na CPU,
#                para detectar testes instáveis no ambiente em que a verificação roda
#   verificação  (scripts/05_verificar.py) começa depois da linha de base e repete a cada 2 minutos
#                enquanto a geração produz respostas, até classificar todas
#
# Uso: bash rodar_coleta.sh [--segundo-plano]
#   --segundo-plano  desacopla do terminal (sobrevive ao fim da sessão SSH) e grava a saída em
#                    experimento/dados/logs/coleta/
# Variáveis opcionais: TRABALHADORES (cópias de trabalho da verificação; padrão: CPUs/4, de 2 a 8).
#
# Pode ser interrompido e executado de novo a qualquer momento: respostas, execuções da linha de base
# e classificações já gravadas são puladas. Ao terminar, empacota os dados em coleta_<data>.tar.gz.
set -uo pipefail

RAIZ="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
EXP="$RAIZ/experimento"
FERR="${FERRAMENTAS:-$RAIZ/ferramentas}"
LOGS="$EXP/dados/logs/coleta"
mkdir -p "$LOGS"

if [[ "${1:-}" == "--segundo-plano" ]]; then
  saida="$LOGS/rodar_coleta_$(date +%Y%m%d_%H%M%S).out"
  nohup setsid bash "${BASH_SOURCE[0]}" > "$saida" 2>&1 < /dev/null &
  echo "coleta em segundo plano (pid $!)"
  echo "acompanhar: tail -f $LOGS/coleta.log"
  echo "detalhes:   $LOGS/geracao_*.log, $LOGS/verificacao.log, $saida"
  exit 0
fi

# Uma única instância por vez.
exec 9> "$LOGS/.trava"
flock -n 9 || { echo "outra instância do rodar_coleta.sh já está rodando" >&2; exit 1; }

[[ -f "$FERR/ambiente.sh" ]] || { echo "rode antes: bash setup_linux.sh" >&2; exit 1; }
# shellcheck disable=SC1091
source "$FERR/ambiente.sh"
PY="${PY:-python3}"
export PYTHONIOENCODING=utf-8 PYTHONUNBUFFERED=1
# A verificação usa os testes instáveis medidos nesta máquina.
export LINHA_DE_BASE=logs/linha_de_base_linux
cpus="$(nproc)"
# Em contêineres o nproc mostra as CPUs do servidor físico; vale a cota do cgroup.
if [[ -r /sys/fs/cgroup/cpu.max ]] && read -r cota periodo < /sys/fs/cgroup/cpu.max && [[ "$cota" != max ]]; then
  cpus=$(( cota / periodo > 0 ? cota / periodo : 1 ))
fi
TRABALHADORES="${TRABALHADORES:-$(( cpus / 4 < 2 ? 2 : (cpus / 4 > 8 ? 8 : cpus / 4) ))}"
MODELOS=(qwen3-8b llama3.1-8b)

log() { echo "$(date '+%F %T') $*" | tee -a "$LOGS/coleta.log"; }

# Ao receber INT ou TERM, encerra todo o grupo (geração, servidor, Maven); o que já foi gravado fica.
trap 'log "interrompido; execute de novo para retomar"; trap - INT TERM; kill 0; exit 130' INT TERM

n_alvos="$("$PY" -c 'import csv,sys; print(len(list(csv.DictReader(open(sys.argv[1], encoding="utf-8")))))' \
  "$EXP/dados/alvos/alvos.csv")"
POR_MODELO=$(( n_alvos * 2 * 5 ))
TOTAL=$(( POR_MODELO * ${#MODELOS[@]} ))
contar() { find "$1" -name '*.json' 2>/dev/null | wc -l; }
respostas() { contar "$EXP/dados/respostas/$1"; }
classificadas() { contar "$EXP/dados/classificacao/automatica"; }

log "início: $n_alvos alvos, $TOTAL respostas esperadas ($POR_MODELO por modelo), $TRABALHADORES trabalhadores"
log "já gravadas: qwen3-8b=$(respostas qwen3-8b) llama3.1-8b=$(respostas llama3.1-8b) classificadas=$(classificadas)"

# Limpeza de travas deixadas por uma execução interrompida (só esta instância está rodando).
pkill -f "llama-server .*--port ${PORTA_LLAMA:-8090}" 2>/dev/null && log "servidor llama.cpp órfão encerrado"
rm -f "$FERR/jsoup/.git/index.lock" "$FERR"/jsoup/.git/worktrees/*/index.lock
git -C "$FERR/jsoup" worktree prune

# ------------------------------------------------------------------ geração (GPU)
gerar() {
  for m in "${MODELOS[@]}"; do
    for tentativa in 1 2 3 4 5; do
      [[ $(respostas "$m") -ge $POR_MODELO ]] && break
      log "geração $m: passada $tentativa, $(respostas "$m")/$POR_MODELO gravadas"
      "$PY" "$EXP/scripts/04_gerar.py" "$m" >> "$LOGS/geracao_$m.log" 2>&1
      st=$?
      [[ $st -ne 0 ]] && log "geração $m: passada $tentativa terminou com código $st"
    done
    n=$(respostas "$m")
    if [[ $n -lt $POR_MODELO ]]; then
      log "geração $m: incompleta após 5 passadas ($n/$POR_MODELO); ver $LOGS/geracao_$m.log"
      return 1
    fi
    log "geração $m: concluída ($n/$POR_MODELO)"
  done
}
gerar &
PID_GER=$!

# ------------------------------------------------------------------ linha de base (CPU)
log "linha de base: 10 execuções da suíte nesta máquina"
PY="$PY" bash "$EXP/scripts/01_linha_de_base.sh" linha_de_base_linux 10 >> "$LOGS/linha_de_base.log" 2>&1
st_base=$?
if [[ $st_base -ne 0 ]]; then
  log "linha de base: código $st_base; ver $EXP/dados/logs/linha_de_base_linux/ e $LOGS/linha_de_base.log"
  log "a verificação não será iniciada (testes que sempre falham invalidariam a classificação); a geração continua"
  wait $PID_GER
  st_ger=$?
  log "fim da geração (código $st_ger); resolva a linha de base e execute de novo para verificar"
  exit 1
fi
log "linha de base: $(sed -n 3p "$EXP/dados/logs/linha_de_base_linux/instaveis_resumo.txt")"

# ------------------------------------------------------------------ verificação (CPU)
sem_progresso=0
st_ver=0
while :; do
  antes=$(classificadas)
  "$PY" "$EXP/scripts/05_verificar.py" "$TRABALHADORES" >> "$LOGS/verificacao.log" 2>&1
  depois=$(classificadas)
  log "verificação: $depois/$TOTAL classificadas (respostas gravadas: $(contar "$EXP/dados/respostas"))"
  [[ $depois -ge $TOTAL ]] && break
  if kill -0 $PID_GER 2>/dev/null; then
    sleep 120
  elif [[ $depois -le $antes ]]; then
    sem_progresso=$(( sem_progresso + 1 ))
    if [[ $sem_progresso -ge 2 ]]; then
      log "verificação: sem progresso com a geração encerrada; pendentes com ERRO em $LOGS/verificacao.log"
      st_ver=1
      break
    fi
  fi
done
wait $PID_GER
st_ger=$?

# ------------------------------------------------------------------ resumo e pacote
"$PY" - "$EXP/dados/classificacao/automatica" > "$LOGS/resumo_classificacao.txt" <<'FIM'
import glob, json, os, sys
from collections import Counter
c = Counter()
for a in glob.glob(os.path.join(sys.argv[1], "*", "*", "*.json")):
    d = json.load(open(a, encoding="utf-8"))
    c[(d["modelo"], d["prompt"], d["classe"], d.get("motivo") or "")] += 1
for k, v in sorted(c.items()):
    print("\t".join(k), v, sep="\t")
FIM
log "classificação automática por modelo, prompt, classe e motivo:"
tee -a "$LOGS/coleta.log" < "$LOGS/resumo_classificacao.txt"

PACOTE="$RAIZ/coleta_$(date +%Y%m%d_%H%M%S).tar.gz"
tar czf "$PACOTE" -C "$EXP" dados config
sha256sum "$PACOTE" > "$PACOTE.sha256"
log "dados empacotados em $PACOTE ($(du -h "$PACOTE" | cut -f1)); SHA-256 em $PACOTE.sha256"

if [[ $st_ger -ne 0 || $st_ver -ne 0 ]]; then
  log "coleta incompleta (geração=$st_ger, verificação=$st_ver); execute de novo para retomar"
  exit 1
fi
log "coleta concluída: $TOTAL respostas geradas e classificadas"
