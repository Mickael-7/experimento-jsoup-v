"""Gera as respostas dos modelos (alvos x prompts x repetições) com o llama.cpp.

Uso: python 04_gerar.py <modelo>
     modelo: qwen3-8b | llama3.1-8b
     python 04_gerar.py <modelo> contar
     conta os tokens de todos os prompts (critério de contexto; ver 03_prompts.py)

Sobe o llama-server do modelo, percorre todos os alvos, os dois prompts e as cinco repetições
e grava cada resposta em dados/respostas/<modelo>/<alvo>/<prompt>_r<k>.json. Respostas já gravadas
são puladas, de modo que a execução pode ser interrompida e retomada sem repetir chamadas. Uma
chamada que falha com o servidor ainda ativo é registrada no log e pulada; ela é refeita na próxima
execução. Se o servidor cair, o script termina com código 3 e pode ser executado de novo.

Cada chamada é independente (uma única mensagem de usuário, sem histórico). A semente é derivada
de forma determinística do alvo, do prompt, do modelo e da repetição, e fica registrada.
"""
import csv
import datetime
import hashlib
import json
import os
import platform
import signal
import subprocess
import sys
import time
import urllib.error
import urllib.request

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from importlib import import_module
import ambiente as A
P = import_module("03_prompts")

RAIZ = P.RAIZ
SERVIDOR = A.LLAMA_SERVER
REPETICOES = 5
N_PREDICT = 2048  # usado só no piloto v2; a coleta usa P.n_predict (depende do tamanho do método)
PORTA = int(os.environ.get("PORTA_LLAMA", "8090"))
URL = f"http://127.0.0.1:{PORTA}"

MODELOS = {
    "qwen3-8b": {
        "gguf": os.path.join(A.MODELOS_DIR, "Qwen3-8B-Q4_K_M.gguf"),
        # Recomendação do Qwen3 para o modo sem raciocínio.
        "amostragem": {"temperature": 0.7, "top_p": 0.8, "top_k": 20, "min_p": 0.0},
    },
    "llama3.1-8b": {
        "gguf": os.path.join(A.MODELOS_DIR, "Meta-Llama-3.1-8B-Instruct-Q4_K_M.gguf"),
        # generation_config.json do Llama 3.1 8B Instruct (temperatura 0,6 e top-p 0,9);
        # top-k e min-p desligados para não herdar os padrões do llama.cpp.
        "amostragem": {"temperature": 0.6, "top_p": 0.9, "top_k": 0, "min_p": 0.0},
    },
}

ARGS_SERVIDOR = ["-c", str(P.CONTEXTO), "-ngl", "99", "-ctk", "q8_0", "-ctv", "q8_0", "-fa", "on",
                 "--jinja", "-np", "1", "--host", "127.0.0.1", "--port", str(PORTA)]


def _sigterm(*_):
    # Converte SIGTERM em SystemExit para que o bloco finally encerre o llama-server.
    sys.exit(143)


def semente(alvo, prompt, modelo, rep):
    h = hashlib.sha256(f"{alvo}|{prompt}|{modelo}|{rep}".encode("utf-8")).hexdigest()
    return int(h[:8], 16) & 0x7FFFFFFF


def finish_reason(r):
    """Motivo de parada no vocabulário da API OpenAI: 'length' quando o limite n_predict foi atingido,
    'stop' quando o modelo encerrou (EOS) ou uma palavra de parada foi encontrada. O valor bruto do
    llama.cpp fica em stop_type."""
    if r.get("finish_reason"):
        return r["finish_reason"]
    return {"limit": "length", "eos": "stop", "word": "stop"}.get(r.get("stop_type"), r.get("stop_type"))


def get(caminho):
    with urllib.request.urlopen(URL + caminho, timeout=30) as r:
        return json.loads(r.read().decode("utf-8"))


def info_gpu():
    try:
        p = subprocess.run(["nvidia-smi", "--query-gpu=name,driver_version,memory.total", "--format=csv,noheader"],
                           capture_output=True, text=True, timeout=30)
        return p.stdout.strip() or None
    except (OSError, subprocess.SubprocessError):
        return None


def subir(modelo, log):
    # Um servidor esquecido na mesma porta responderia ao /health e receberia os prompts de outro modelo.
    try:
        get("/health")
        sys.exit(f"já existe um servidor respondendo em {URL}; encerre-o antes de continuar")
    except (urllib.error.URLError, ConnectionError, OSError, json.JSONDecodeError):
        pass
    cmd = [SERVIDOR, "-m", MODELOS[modelo]["gguf"]] + ARGS_SERVIDOR
    proc = subprocess.Popen(cmd, stdout=log, stderr=subprocess.STDOUT)
    for _ in range(600):
        try:
            if get("/health").get("status") == "ok":
                caminho = get("/props").get("model_path")
                if caminho and os.path.basename(caminho) != os.path.basename(MODELOS[modelo]["gguf"]):
                    proc.terminate()
                    sys.exit(f"o servidor carregou {caminho}, não {MODELOS[modelo]['gguf']}")
                return proc, cmd
        except (urllib.error.URLError, ConnectionError, OSError, json.JSONDecodeError):
            pass
        if proc.poll() is not None:
            sys.exit("o servidor encerrou durante a carga; ver o log")
        time.sleep(1)
    proc.kill()
    sys.exit("o servidor não ficou pronto")


def gerar_resposta(modelo, alvo, tipo, rep, prompt, tk_metodo, props, s, gguf, rotulo=None):
    """Uma chamada /completion; devolve o registro gravado em dados/respostas."""
    cfg = MODELOS[modelo]
    n_prompt = P.ntokens(URL, prompt, True)
    limite = P.n_predict(tk_metodo, n_prompt)
    corpo = dict(cfg["amostragem"], prompt=prompt, seed=s, n_predict=limite, cache_prompt=True, stream=False)
    inicio = datetime.datetime.now().isoformat(timespec="seconds")
    t0 = time.time()
    # Tempo-limite folgado: 1 token/s no pior caso, mais a leitura do prompt.
    r = P.post(URL + "/completion", corpo, timeout=max(600, limite + 600))
    return {
        "id": f"{modelo}|{alvo}|{tipo}|{rotulo or f'r{rep}'}", "modelo": modelo, "gguf": gguf,
        "alvo": alvo, "prompt": tipo, "repeticao": rep, "semente": s,
        "parametros": {k: v for k, v in corpo.items() if k != "prompt"},
        "inicio": inicio, "duracao_s": round(time.time() - t0, 2),
        "tokens_prompt_contados": n_prompt, "tokens_metodo": tk_metodo,
        "n_predict": limite,
        "tokens_prompt": r.get("tokens_evaluated"), "tokens_resposta": r.get("tokens_predicted"),
        "stop_type": r.get("stop_type"), "finish_reason": finish_reason(r),
        "truncado": r.get("truncated"),
        "stopping_word": r.get("stopping_word"), "timings": r.get("timings"),
        "build": props.get("build_info"), "resposta": r.get("content"),
    }


def gravar(arq, registro):
    tmp = arq + ".tmp"
    with open(tmp, "w", encoding="utf-8") as f:
        json.dump(registro, f, ensure_ascii=False, indent=1)
    os.replace(tmp, arq)


def abrir_sessao(modelo, sufixo_log=""):
    logs = os.path.join(RAIZ, "dados", "logs", "servidor")
    os.makedirs(logs, exist_ok=True)
    carimbo = datetime.datetime.now().strftime("%Y%m%d_%H%M%S")
    return logs, carimbo, open(os.path.join(logs, f"{modelo}_{carimbo}{sufixo_log}.log"), "w", encoding="utf-8")


def main():
    signal.signal(signal.SIGTERM, _sigterm)
    modelo = sys.argv[1]
    cfg = MODELOS[modelo]
    alvos = list(csv.DictReader(open(os.path.join(RAIZ, "dados", "alvos", "alvos.csv"), encoding="utf-8")))
    destino = os.path.join(RAIZ, "dados", "respostas", modelo)
    os.makedirs(destino, exist_ok=True)
    logs, carimbo, log = abrir_sessao(modelo)
    proc, cmd = subir(modelo, log)
    falhas = 0
    try:
        props = get("/props")
        sessao = {
            "modelo": modelo, "gguf": os.path.basename(cfg["gguf"]), "comando_servidor": cmd,
            "props_servidor": {k: props.get(k) for k in ("build_info", "model_path", "n_ctx", "chat_template")},
            "amostragem": cfg["amostragem"], "maquina": platform.platform(), "gpu": info_gpu(), "inicio": carimbo,
        }
        with open(os.path.join(logs, f"{modelo}_{carimbo}_sessao.json"), "w", encoding="utf-8") as f:
            json.dump(sessao, f, ensure_ascii=False, indent=2)
        total = len(alvos) * 2 * REPETICOES
        feitos = 0
        tk_metodo = {l["alvo"]: int(l["tokens_metodo"]) for l in
                     csv.DictReader(open(os.path.join(P.PROMPTS, f"tokens_{modelo}.csv"), encoding="utf-8"))}
        for a in alvos:
            pasta = os.path.join(destino, a["alvo"])
            os.makedirs(pasta, exist_ok=True)
            for tipo in ("generico", "especifico"):
                texto = open(os.path.join(P.PROMPTS, a["alvo"], f"{tipo}.txt"), encoding="utf-8").read()
                prompt = None
                for rep in range(1, REPETICOES + 1):
                    arq = os.path.join(pasta, f"{tipo}_r{rep}.json")
                    feitos += 1
                    if os.path.exists(arq):
                        continue
                    s = semente(a["alvo"], tipo, modelo, rep)
                    try:
                        if prompt is None:
                            prompt = P.prompt_formatado(modelo, URL, texto)
                        registro = gerar_resposta(modelo, a["alvo"], tipo, rep, prompt, tk_metodo[a["alvo"]],
                                                  props, s, sessao["gguf"])
                    except (urllib.error.URLError, OSError, ValueError, KeyError) as e:
                        falhas += 1
                        print(f"[{feitos}/{total}] ERRO {modelo}|{a['alvo']}|{tipo}|r{rep}: {e!r}", flush=True)
                        if proc.poll() is not None:
                            print("o servidor encerrou; execute de novo para retomar", flush=True)
                            sys.exit(3)
                        continue
                    gravar(arq, registro)
                    print(f"[{feitos}/{total}] {registro['id']} semente={s} tokens={registro['tokens_resposta']} "
                          f"stop={registro['stop_type']} {registro['duracao_s']}s", flush=True)
    finally:
        proc.terminate()
        try:
            proc.wait(timeout=60)
        except subprocess.TimeoutExpired:
            proc.kill()
        log.close()
    if falhas:
        print(f"{falhas} chamadas falharam e serão refeitas na próxima execução", flush=True)
        sys.exit(4)


def contar(modelo):
    """Sobe o servidor do modelo e conta os tokens de todos os prompts (critério de contexto)."""
    signal.signal(signal.SIGTERM, _sigterm)
    logs = os.path.join(RAIZ, "dados", "logs", "servidor")
    os.makedirs(logs, exist_ok=True)
    log = open(os.path.join(logs, f"{modelo}_contagem.log"), "w", encoding="utf-8")
    proc, _ = subir(modelo, log)
    try:
        P.contar(modelo, URL)
    finally:
        proc.terminate(); proc.wait(timeout=60); log.close()


if __name__ == "__main__":
    if len(sys.argv) > 2 and sys.argv[2] == "contar":
        contar(sys.argv[1])
    else:
        main()
