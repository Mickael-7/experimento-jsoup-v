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

Os scripts 06, 07 e 09 também aceitam a pasta de dados pela variável `DADOS_EXPERIMENTO`; para a coleta
registrada, `DADOS_EXPERIMENTO=coleta/dados`. As saídas da análise ficam em `coleta/dados/analise/`.

## Inspeção manual

Todos os arquivos da inspeção ficam em `coleta/dados/inspecao/`, pasta nova; nenhum dado da coleta nem
da classificação automática é alterado. Comandos, a partir da raiz, com `DADOS_EXPERIMENTO=coleta/dados`:

```bash
python experimento/scripts/inspecao_sortear.py principal   # Etapa 1: amostra.csv
python experimento/scripts/inspecao_fichas.py              # Etapa 2: fichas/ e chave_anonima.csv
python experimento/scripts/inspecao_planilhas.py           # Etapa 3: avaliador_A.xlsx e avaliador_B.xlsx
```

Sementes e decisões:

- **Amostra principal (semente 20261205).** `inspecao_sortear.py` reproduz exatamente o sorteio de
  `06_inspecao.py`, gravado no repositório antes da coleta (commit de 05/12/2026 23:07 -0300; a coleta
  começou às 02:51 UTC de 06/12/2026): universo das 362 respostas aprovadas nos testes (bem-sucedidas e
  sem efeito), 25 por combinação de modelo e prompt, sorteio aleatório simples com
  `numpy.random.default_rng(20261205)`. As respostas são ordenadas por modelo, alvo, prompt e repetição
  antes do sorteio, a mesma ordem de leitura de 06/07, conferida. A amostra da conferência da
  integração (40 recusadas e 20 integradas) é a continuação da mesma sequência do gerador, como em 06.
- **Códigos anônimos (semente 20261206).** As fichas recebem os códigos S001 a S100 em ordem embaralhada
  com `numpy.random.default_rng(20261206)`. Fichas e nomes de arquivo não mostram modelo, prompt,
  repetição nem classificação automática; a ligação está em `chave_anonima.csv`, que os avaliadores
  não abrem até a etapa de consenso.
- **Conteúdo das fichas.** Método original (linhas de `alvos.csv` no arquivo do commit `b85c4ab2`,
  idêntico à classe enviada no prompt), método refatorado e métodos novos localizados na classe
  integrada pelo nome e pelos tipos dos parâmetros dentro do tipo do alvo, diff lado a lado só dos
  trechos alterados, métricas do PMD antes e depois e as classes completas.
- **Planilhas pré-preenchidas.** Em 15 fichas a classe integrada difere da original apenas em
  comentários e espaços (comparação da sequência de tokens sem comentários e espaços, com literais de
  texto preservados; uma delas é idêntica). Nelas as duas planilhas já trazem sem alteração de
  comportamento, sem escopo indevido, sem refatorações e nomes equivalentes (2), com
  `pre_preenchida = sim` e células destacadas; o avaliador pode corrigi-las. Como concordam por
  construção, a concordância é relatada com e sem essas fichas. A lista está em `pre_preenchidas.csv`.
- **Conferência da integração (Etapa 6).** `inspecao_sortear.py integracao` grava
  `amostra_integracao.csv` (40 recusadas e 20 integradas, mesma sequência da semente 20261205) e
  `inspecao_integracao.py` gera as fichas I001 a I060 em `integracao/` e a planilha
  `auditoria_integracao.xlsx`. A conferência não é cega quanto à decisão do script, que é o que se
  confere, mas as fichas não mostram o resultado da auditoria automática (08), para não induzir o autor.

Depois de preenchidas as planilhas:

```bash
python experimento/scripts/inspecao_kappa.py        # Etapa 4: pendências, kappa.csv/txt, divergencias.xlsx
python experimento/scripts/inspecao_consolidar.py   # Etapa 5: consenso.csv, final.csv, resultados.md
```

Planilhas preenchidas recebidas em 07/12/2026 e copiadas sem alteração para `coleta/dados/inspecao/`, no lugar das versões em branco (que `inspecao_planilhas.py` regenera):

| arquivo | SHA-256 |
|---|---|
| `avaliador_A.xlsx` | `e69bf046ffd43dc797bb54b53561aa5c7bff7a14d8ea79ff660afcfe6354ed89` |
| `avaliador_B.xlsx` | `005e32b52067b1df6dbeb78101bdc9b47d047506be8db22955307d54c5257b6c` |

Os autores declararam que o preenchimento foi manual e que a planilha B partiu de um rascunho do próprio avaliador B, não visto pelo avaliador A. O avaliador A reescreveu a observação das 15 fichas pré-preenchidas sem alterar os valores.

Consenso e conferência da integração, também copiados sem alteração:

| arquivo | SHA-256 |
|---|---|
| `divergencias.xlsx` (com as colunas `consenso` e `justificativa_consenso` preenchidas) | `6ff3c67ddf2b7cdb07a749f3c681722a74c2e84c1f227b5c6234e92f48ca9f44` |
| `auditoria_integracao.xlsx` | `f6e110f0701da6d1bbbf1fc3870fb5624e6f33ad0359c529ffca3762e09866b8` |

Decisões desta etapa:

- **Revisão por coerência (`revisoes_consenso.csv`).** Na discussão da S063, os avaliadores constataram que a S041 tem a mesma alteração (remoção do caminho rápido de `addChildren`) e havia sido marcada "não" pelos dois. A S041 foi revista para comportamento alterado = sim e tipo = outro, com justificativa. Como não era uma divergência, a revisão fica num arquivo próprio; `inspecao_consolidar.py` a aplica e a marca na coluna `campos_revistos_por_coerencia` de `consenso.csv`. Foi a única ficha concordante revista.
- **Auditoria da integração: 58 de 60 decisões corretas.** As duas consideradas incorretas (I018, recusa por `finish_reason = length` com o código completo; I053, escolha da primeira de duas declarações do alvo) seguem as regras declaradas na metodologia antes da coleta. Elas são relatadas como limitações dessas regras, e as classificações não foram alteradas.

- **Concordância.** Kappa de Cohen para comportamento_alterado, tipo_alteracao, escopo_indevido e cada
  refatoração; kappa ponderado quadrático para qualidade_nomes; concordância bruta em todos. Calculado
  em todas as fichas e sem as pré-preenchidas. A implementação foi conferida contra
  `statsmodels.stats.inter_rater.cohens_kappa`. Se faltar algum campo obrigatório, o script lista as
  pendências em `pendencias.csv` e não calcula nada.
- **Consenso e reclassificação.** Para cada ficha e campo vale a resposta comum dos dois avaliadores ou,
  havendo divergência, a coluna `consenso` de `divergencias.xlsx`. Só `comportamento_alterado = sim`
  reclassifica a solução, como insegura por inspeção (Seção 3.5); escopo indevido é relatado à parte.
  A classificação final vai para `coleta/dados/classificacao/final.csv`, com as colunas da classificação
  automática preservadas; os arquivos de `classificacao/automatica/` não são alterados. A análise de
  `07_analise.py` é refeita com o mesmo código para a classificação automática
  (`inspecao/analise_automatica/`, idêntica a `analise/resultados.txt`) e para a final
  (`inspecao/analise_final/`), e `inspecao/resultados.md` lista os números que mudaram.
