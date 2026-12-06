# Versões e configuração registradas em 2026-12-05T19:21:50-03:00

## Sistema
- Microsoft Windows [versão 10.0.26300.9974]
- GPU: AMD Radeon RX 7600 (8 GB), backend Vulkan
- CPU lógicas: 16

## Ferramentas
- Java: openjdk version "17.0.20.1" 2026-08-18
- Maven: Apache Maven 3.9.11 (3e54c93a704957b63ee3494413a2b544fd3d825b)
- PMD: 7.26.0
- JaCoCo: 0.8.16 (agente via JAVA_TOOL_OPTIONS, porque o pom fixa o argLine do surefire)
- JavaParser: 3.26.4 (scripts/refatool)
- Python: Python 3.12.9; pacotes em requirements.txt
- jsoup: b85c4ab23020632871216a3be9925e99bdead540 (1.24.2-SNAPSHOT)
- llama.cpp: version: 1.1.1-dev (build 13019, commit 7f6ead10d) built with Clang 22.1.8 for Windows x86_64 , pacote llama-b13019-bin-win-vulkan-x64.zip

## Servidor (llama-server)
```
-c 32768 -ngl 99 -ctk q8_0 -ctv q8_0 -fa on --jinja -np 1
```
- Uma chamada /completion por resposta, uma única mensagem de usuário, sem histórico.
- n_predict = 32768 - tokens do prompt (todo o contexto restante).
- Semente: primeiros 32 bits de SHA-256("alvo|prompt|modelo|repetição"), registrada em cada resposta.

## Modelos
- Qwen3-8B-Q4_K_M.gguf, de huggingface.co/Qwen/Qwen3-8B-GGUF; /no_think no fim da mensagem; temperature 0.7, top_p 0.8, top_k 20, min_p 0
- Meta-Llama-3.1-8B-Instruct-Q4_K_M.gguf, de huggingface.co/bartowski/Meta-Llama-3.1-8B-Instruct-GGUF; temperature 0.6, top_p 0.9 (generation_config do modelo), top_k 0 e min_p 0 (desligados)
- SHA-256 em modelos_sha256.txt
