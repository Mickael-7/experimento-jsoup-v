# Versões e configuração da máquina Linux, registradas em 2026-12-06T02:41:52+00:00

## Sistema
- Pod RunPod (Community Cloud), contêiner limitado a 13.6 CPUs e 46 GB de RAM (cgroup); as linhas de CPU e memória abaixo descrevem o servidor físico
- Ubuntu 24.04.5 LTS; kernel 6.8.0-149-generic
- CPU: Intel(R) Xeon(R) Gold 6133 CPU @ 2.50GHz; 80 CPUs lógicas
- Memória: 251 GB
- GPU: NVIDIA GeForce RTX 4090, 595.112.07, 24564 MiB
- CUDA (nvcc): release 12.8

## Ferramentas
- Java: openjdk version "17.0.21.1" 2026-11-17
- Maven: Apache Maven 3.9.11 (3e54c93a704957b63ee3494413a2b544fd3d825b)
- PMD: PMD 7.26.0 (8fd38edf285a33e1164f66205ebe243441db9557, 2026-06-29T08:22:36Z); SHA-256 do zip: 9f55cb7ff0e9f9a66dd2f005eaa370e84c8a4cd971b134aa14a930c4a283ebc9
- Python: Python 3.12.3
- jsoup: b85c4ab23020632871216a3be9925e99bdead540
- llama.cpp: version: 1.1.1-dev (build 1, commit 7f6ead1); commit 7f6ead10de4fdc3ddd5028db4de6d1dd3d8694b2; backend CUDA
- Opções do cmake: cmake -DGGML_CUDA=ON -DCMAKE_BUILD_TYPE=Release -DCMAKE_CUDA_COMPILER=/usr/local/cuda/bin/nvcc -DLLAMA_BUILD_TESTS=OFF -DCMAKE_CUDA_ARCHITECTURES=89

## Modelos (SHA-256 conferidos)
- 7b064f5842bf9532c91456deda288a1b672397a54fa729aa665952863033557c *Meta-Llama-3.1-8B-Instruct-Q4_K_M.gguf
- d98cdcbd03e17ce47681435b5150e34c1417f50b5c0019dd560e4882c5745785 *Qwen3-8B-Q4_K_M.gguf

## Servidor e geração
Mesmos argumentos, parâmetros de amostragem, sementes e limites de saída definidos em scripts/04_gerar.py
e scripts/03_prompts.py; o comando exato de cada sessão fica em dados/logs/servidor/*_sessao.json.
