# Refatoração de Software com Inteligência Artificial: Aplicação de Achados Empíricos ao Projeto jsoup

Artefatos do experimento do artigo "Refatoração de Software com Inteligência Artificial: Aplicação de
Achados Empíricos ao Projeto jsoup": seleção dos alvos no jsoup (commit `b85c4ab2`),
geração de refatorações com Qwen3 8B e Llama 3.1 8B servidos pelo llama.cpp, verificação automática
(integração, compilação e testes) e análise.

## Estrutura

```
setup_linux.sh          prepara uma máquina Linux com GPU NVIDIA
rodar_coleta.sh         executa a coleta completa, retomável
experimento/config/     regras do PMD, versões, hashes dos modelos, dependências Python
experimento/dados/      alvos/ e prompts/ (insumos); as demais pastas são geradas pela coleta
experimento/scripts/    seleção (01, 02), prompts (03), geração (04), verificação (05),
                        inspeção manual (06), análise (07), auditoria da integração (08)
                        e o refatool (JavaParser)
coleta_20261206_082639.tar.gz         pacote gravado no fim da coleta, copiado da máquina de execução
coleta_20261206_082639.tar.gz.sha256  SHA-256 calculado na máquina de execução
coleta/                 o mesmo pacote extraído, para consulta direta
```

Os modelos e as ferramentas não ficam no repositório; são instalados pelo `setup_linux.sh` em
`ferramentas/`.

## Dados da coleta

A coleta registrada em `coleta/` foi executada em 6 de dezembro de 2026 numa máquina com GPU NVIDIA
RTX 4090 (configuração completa em `coleta/config/versoes_linux.md`). O conteúdo de `coleta/dados/` é:

```
alvos/                  métodos selecionados, métricas iniciais e cobertura
prompts/                prompt genérico e específico de cada alvo, com a classe enviada
respostas/              resposta bruta de cada execução, com modelo, semente, parâmetros, contagem de
                        tokens, finish_reason e data e hora
logs/coleta/            andamento da coleta, geração, verificação e resumo da classificação
logs/linha_de_base_linux/  dez execuções da suíte do jsoup e testes instáveis
logs/integracao/        código extraído, classe integrada e relatório da integração de cada resposta
logs/solucoes/          saída do Maven (compilação e testes) de cada solução, comprimida
logs/servidor/          logs do llama-server
logs/setup/             saída do setup_linux.sh na máquina de execução
metricas/               métricas antes e depois, por método e por classe
classificacao/automatica/          classificação de cada resposta
classificacao/auditoria_integracao/ conferência independente das falhas de integração
teste_maquina/          respostas do teste de validação da máquina
```

O pacote pode ser conferido com `sha256sum coleta_20261206_082639.tar.gz`, comparando o resultado com o
valor do arquivo `.sha256` (que traz o caminho da máquina de execução).

## Reprodução em Linux

Requisitos: Ubuntu ou Debian, GPU NVIDIA com driver instalado (de preferência numa imagem com o CUDA
Toolkit, como `nvidia/cuda:12.x-devel`), cerca de 30 GB livres e acesso à rede durante o setup.

```bash
git clone <url-do-repositorio> experimento-jsoup
cd experimento-jsoup
bash setup_linux.sh                  # cerca de 30 a 60 minutos, conforme a rede
bash rodar_coleta.sh --segundo-plano
tail -f experimento/dados/logs/coleta/coleta.log
```

O `setup_linux.sh` instala o Java 17, o Maven 3.9.11, o PMD 7.26.0 e o llama.cpp `b13019` (commit
`7f6ead10d`) compilado com CUDA. Também baixa os arquivos GGUF, confere o SHA-256 de cada um contra
`experimento/config/modelos_sha256.txt`, prepara o jsoup no commit `b85c4ab2` e executa a suíte uma vez
para baixar as dependências. Ao final, registra as versões em `experimento/config/versoes_linux.md` e
executa `scripts/teste_maquina.py`, que gera e verifica uma resposta de cada modelo e prompt para
`HtmlTreeBuilderState.InBody.inBodyStartTag@289`, o alvo com o maior prompt.

O `rodar_coleta.sh` executa a geração dos dois modelos na GPU e, em paralelo, dez execuções da suíte do
jsoup na máquina (para identificar testes instáveis nesse ambiente) e a verificação das respostas à medida
que são gravadas. Se a execução for interrompida, basta chamá-lo de novo: respostas, execuções da linha
de base e classificações já gravadas são puladas. Ao terminar, ele grava `coleta_<data>.tar.gz` na raiz,
com `experimento/dados` e `experimento/config`, e o SHA-256 do pacote. Para trazer o pacote de volta:

```bash
rsync -avP usuario@maquina:experimento-jsoup/coleta_*.tar.gz* .
```

## Análise

Os scripts 06 e 07 leem `experimento/dados`; para analisar a coleta registrada, extraia o pacote ali com
`tar xzf coleta_20261206_082639.tar.gz -C experimento`. Depois:

```bash
python scripts/06_inspecao.py sortear   # amostras da inspeção manual e da validação da integração
python scripts/06_inspecao.py kappa     # depois de preenchidas as planilhas dos dois avaliadores
python scripts/07_analise.py
python scripts/08_auditoria_integracao.py   # aceita outra pasta de dados como argumento
```
