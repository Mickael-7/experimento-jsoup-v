# Resultados da inspeção manual

## Amostra

| Condição | Fichas | Bem-sucedidas (automática) | Sem efeito (automática) |
|---|---|---|---|
| Qwen3 genérico | 25 | 3 | 22 |
| Qwen3 específico | 25 | 14 | 11 |
| Llama genérico | 25 | 7 | 18 |
| Llama específico | 25 | 8 | 17 |

Total: 100 fichas; pré-preenchidas (só comentários e espaços): 15.

## Concordância entre os avaliadores (antes do consenso)

| Campo | Conjunto | n | kappa | Concordância bruta |
|---|---|---|---|---|
| comportamento_alterado (Cohen) | todas as fichas | 100 | 0.657 | 93.0% |
| tipo_alteracao (Cohen) | todas as fichas | 100 | 0.533 | 90.0% |
| escopo_indevido (Cohen) | todas as fichas | 100 | 0.757 | 96.0% |
| ref_extrair_funcao (Cohen) | todas as fichas | 100 | 0.939 | 97.0% |
| ref_decompor_condicional (Cohen) | todas as fichas | 100 | 0.599 | 93.0% |
| ref_clausulas_de_guarda (Cohen) | todas as fichas | 100 | 0.000 | 98.0% |
| ref_consolidar_condicional (Cohen) | todas as fichas | 100 | 0.795 | 99.0% |
| ref_renomear_variavel (Cohen) | todas as fichas | 100 | -0.010 | 98.0% |
| ref_alterar_declaracao (Cohen) | todas as fichas | 100 | 0.662 | 99.0% |
| ref_substituir_laco (Cohen) | todas as fichas | 100 | indefinido | 100.0% |
| ref_remover_codigo_morto (Cohen) | todas as fichas | 100 | 0.795 | 99.0% |
| ref_outra (Cohen) | todas as fichas | 100 | 0.532 | 84.0% |
| qualidade_nomes (ponderado quadrático) | todas as fichas | 100 | 0.805 | 89.0% |
| comportamento_alterado (Cohen) | sem as pré-preenchidas | 85 | 0.649 | 91.8% |
| tipo_alteracao (Cohen) | sem as pré-preenchidas | 85 | 0.527 | 88.2% |
| escopo_indevido (Cohen) | sem as pré-preenchidas | 85 | 0.753 | 95.3% |
| ref_extrair_funcao (Cohen) | sem as pré-preenchidas | 85 | 0.929 | 96.5% |
| ref_decompor_condicional (Cohen) | sem as pré-preenchidas | 85 | 0.592 | 91.8% |
| ref_clausulas_de_guarda (Cohen) | sem as pré-preenchidas | 85 | 0.000 | 97.6% |
| ref_consolidar_condicional (Cohen) | sem as pré-preenchidas | 85 | 0.794 | 98.8% |
| ref_renomear_variavel (Cohen) | sem as pré-preenchidas | 85 | -0.012 | 97.6% |
| ref_alterar_declaracao (Cohen) | sem as pré-preenchidas | 85 | 0.661 | 98.8% |
| ref_substituir_laco (Cohen) | sem as pré-preenchidas | 85 | indefinido | 100.0% |
| ref_remover_codigo_morto (Cohen) | sem as pré-preenchidas | 85 | 0.794 | 98.8% |
| ref_outra (Cohen) | sem as pré-preenchidas | 85 | 0.512 | 81.2% |
| qualidade_nomes (ponderado quadrático) | sem as pré-preenchidas | 85 | 0.800 | 87.1% |

Campos divergentes resolvidos em consenso: 36 fichas, 65 campos.

Fichas concordantes revistas no consenso por coerência com outra ficha (revisoes_consenso.csv): S041 (comportamento_alterado;tipo_alteracao).

## Comportamento alterado e escopo indevido (consenso)

| Condição | Fichas | Comportamento alterado | Escopo indevido |
|---|---|---|---|
| Qwen3 genérico | 25 | 2 (8%) | 0 (0%) |
| Qwen3 específico | 25 | 4 (16%) | 1 (4%) |
| Llama genérico | 25 | 2 (8%) | 5 (20%) |
| Llama específico | 25 | 6 (24%) | 5 (20%) |
| Total | 100 | 14 (14%) | 11 (11%) |

Por classificação automática:

- bem_sucedida: 9 de 32 com comportamento alterado
- sem_efeito: 5 de 68 com comportamento alterado

Por tipo de alteração:

- valor de retorno: 5
- outro: 4
- tratamento de nulos: 3
- ordem de efeitos colaterais: 1
- exceções lançadas: 1

Soluções com comportamento alterado:

- S005 (llama3.1-8b|HtmlTagOptions.optionsFor@47|especifico|r3; automática: bem_sucedida; tratamento de nulos): O switch sobre String lança NullPointerException quando namespace é null; a versão com isHtmlNamespace/... usa NamespaceHtml.equals(namespace) e devolve 0. Entrada concreta: new Tag("div", null) (construtor público) ou tag.namespace(null) chamam setParserOptions -> optionsFor("div", null): antes lançava NPE, depois cria a tag com opções 0. | switch(namespace) lançava NullPointerException para namespace null; a cadeia NamespaceHtml.equals(namespace) retorna 0 sem exceção. Entrada: optionsFor("div", null). | tipo_alteracao: Ambos concordam no fato: com namespace null o switch lançava NPE e a nova versão devolve 0. O gatilho é a entrada nula, então classificamos como tratamento de nulos (mesmo critério de S037 e S080; S094 ficou como exceções lançadas porque lá a entrada não é nula). Descrição: o switch sobre String lança NullPointerException quando namespace é null; a nova versão usa NamespaceHtml.equals(namespace) e devolve 0. Entrada: new Tag("div", null) ou tag.namespace(null) -> optionsFor("div", null): antes NPE, depois tag com opções 0. | ref_outra: Trocar switch por cadeia if/else não é refatoração do catálogo de Fowler; a transformação já está registrada em Extrair Função e Decompor Condicional.
- S008 (llama3.1-8b|Attribute.isValidHtmlKey@251|especifico|r2; automática: sem_efeito; valor de retorno): A regra de validação mudou: antes só rejeitava controles, espaço, aspas, / e =; agora só aceita [A-Za-z0-9_]. isValidHtmlKey("data-x") passa de true para false; e key vazia agora lança StringIndexOutOfBoundsException (charAt(0) antes do teste de tamanho), antes retornava false. | comportamento_alterado: O próprio método-alvo devolve outro valor para entradas que de fato chegam a ele (o chamador getValidKey passa chaves como "data-x"). O resultado final de getValidKey fica igual porque a substituição por regex não altera essas chaves, e só aumenta o custo. Como o critério fala do comportamento "do método ou da classe", conta como alteração. A diferença em relação a S027 é que lá a entrada problemática (state nulo) nunca acontece. Descrição: a regra de isValidHtmlKey mudou de uma lista de caracteres proibidos (controles, espaço, aspas, / e =) para uma lista de permitidos [A-Za-z0-9_]. Entrada: isValidHtmlKey("data-x") passa de true para false; isValidHtmlKey("") passa de false para StringIndexOutOfBoundsException (charAt(0) antes de testar o tamanho), caso que getValidKey evita. Pela classe, a saída de getValidKey não muda, mas toda chave com hífen passa pela regex num trecho crítico de desempenho. | tipo_alteracao: Consequência do consenso em comportamento_alterado: isValidHtmlKey("data-x") passa de true para false. | ref_outra: Substituir Algoritmo: a lista de proibidos virou uma lista de permitidos. A refatoração do catálogo foi aplicada, mesmo mudando a semântica (isso já está em comportamento_alterado). Mesmo critério de S085. | qualidade_nomes: isValidHtmlKeyStart/Content sugerem regras de início e conteúdo que o HTML não tem e escondem a mudança de regra; getValidHtmlKey não é usado. São nomes enganosos (mesmo critério de S075).
- S030 (llama3.1-8b|SimpleBufferedInput.fill@70|especifico|r2; automática: sem_efeito; valor de retorno): fillWithLookahead() retorna sem consumir o lookahead quando capRemaining <= 0, mesmo sem cap; no original a checagem era 'capped && capRemaining <= 0'. Situação: capRemaining(0); hasMore() guarda um byte em lookahead; uncap(); read() -> fill() não insere o lookahead nem lê do stream, bufLength fica igual a bufPos e read() devolve -1 (fim prematuro, dados perdidos). Além disso, no caminho com lookahead e sem cap, fillWithCap() usa Math.min(..., capRemaining) e decrementa capRemaining; e fillWithNoCap() eliminou o laço que lê mais enquanto in.available() > 0, mudando quantos bytes cada fill() bufferiza. Em fillWithCap() o laço também passa a rodar quando read <= 0. | O caminho com lookahead passou a assumir fluxo com limite: em modo sem limite (capped=false) com capRemaining<=0, fillWithLookahead retorna sem gravar o byte de lookahead (o original gravava e seguia lendo); com capRemaining>0 decrementa capRemaining e usa a leitura limitada. O modo sem limite (fillWithNoCap) também perdeu o laço que lia os bytes já disponíveis em in.available(). Entrada: unread/lookahead após uncapped() com capRemaining=0. | tipo_alteracao: O efeito observável na entrada indicada é read() devolver -1 antes da hora (dados perdidos), o que é valor de retorno do método público. Descrição: fillWithLookahead() retorna sem consumir o lookahead quando capRemaining <= 0 mesmo sem limite (o original testava capped && capRemaining <= 0). Entrada: capRemaining 0, hasMore() guarda um byte em lookahead, uncap(), read(): o original devolve o byte e a nova versão devolve -1. Também: no caminho com lookahead e sem limite, usa Math.min(..., capRemaining) e decrementa capRemaining; fillWithNoCap() perdeu o laço de leitura enquanto in.available() > 0. | ref_clausulas_de_guarda: Conferido no código da ficha: os únicos retornos antecipados (if (inReadFully) return; e o teste de capRemaining no lookahead) já existiam no original. fill() refatorado virou um despacho if/else-if para três métodos (Decompor Condicional, marcada sim pelos dois), sem guarda nova. | qualidade_nomes: fillWithLookahead, fillWithCap e fillWithNoCap deixam claro o papel de cada caminho. O defeito está na lógica de fillWithLookahead, não no nome.
- S034 (llama3.1-8b|Attribute.isValidXmlKey@232|generico|r1; automática: sem_efeito; valor de retorno): isValidXmlKey(key) agora delega a isValidXmlKey(key, false), que retorna false para chaves que começam com ":". Antes ":" era início válido (isValidXmlKeyStart aceita ":"). Entrada: isValidXmlKey(":abc") passa de true para false, e getValidKey passa a reescrever essas chaves. | comportamento_alterado: Mesmo critério de S008 e S075: o método-alvo devolve outro valor para uma entrada que chega a ele, e o único chamador mascara a diferença no resultado final. Descrição: isValidXmlKey(key) agora delega a isValidXmlKey(key, false), que rejeita chaves iniciadas por ":" (regra nova, contrária ao comentário [a-zA-Z_:]). Entrada: isValidXmlKey(":abc") passa de true para false. getValidKey passa a aplicar xmlKeyReplace e o teste de início a essas chaves, que continuam iguais no fim; só o custo muda. | tipo_alteracao: Consequência do consenso em comportamento_alterado: isValidXmlKey(":abc") passa de true para false. | ref_extrair_funcao: O corpo foi para a nova sobrecarga e o método antigo passou a delegar a ela. Esse é o passo de migração de Alterar Declaração de Função (marcada sim pelos dois), não uma extração de trecho com nome novo. | ref_outra: Parametrizar Função junta funções parecidas por meio de um parâmetro. Aqui o parâmetro allowPrefix é sempre false e acrescenta uma regra nova, e o acréscimo de parâmetro já está em Alterar Declaração. Mesmo critério de S048. | qualidade_nomes: allowPrefix é enganoso: é sempre false e, com false, passa a rejeitar ":", que era aceito.
- S037 (qwen3-8b|CssMatching.matchesToken@189|especifico|r5; automática: bem_sucedida; tratamento de nulos): A primeira checagem passou a ser value.isEmpty() antes de tokens.length(). Com tokens == null e value == "", o original lança NullPointerException (tokens.length() é avaliado primeiro) e o refatorado retorna false. Método público estático; nos chamadores do jsoup (matchesAttributeValue, hasClass, LegacyMatching) tokens não é nulo, então a diferença só aparece em chamada direta. | comportamento_alterado: matchesToken é público e estático, então a entrada tokens = null pode chegar por chamada direta, embora os chamadores internos do jsoup nunca passem null. Mesmo critério de S005 (alcançável pela API) e oposto de S027 (entrada impossível). Descrição: a primeira checagem passou a ser value.isEmpty() antes de tokens.length(). Entrada: matchesToken(null, "", ...): o original lança NullPointerException e a nova versão retorna false. | tipo_alteracao: A diferença aparece com tokens nulo: antes NPE, agora false. | ref_decompor_condicional: Só os ramos foram extraídos (matchesSingleToken, matchesMultipleTokens, skipWhitespace, skipNonWhitespace); a condição ficou como estava. Pela regra comum, isso é Extrair Função. Mesmo critério de S093, S097 e S100.
- S041 (qwen3-8b|Node.addChildren@618|especifico|r3; automática: bem_sucedida; outro): comportamento_alterado (revisão por coerência): Revista por coerência com S063, que tem exatamente a mesma remoção. Na discussão do consenso da S063 se confirmou, pelo código da classe, que FormElement sobrescreve empty() com linkedEls.removeIf(this::isDescendant), enquanto o caminho geral chama removeChild só para os filhos diretos. Descrição: foi removido o caminho rápido de addChildren para quando children é toda a lista de filhos de outro pai, e com ele a chamada firstParent.empty(). Quando esse pai é um FormElement, os controles descendentes deixam de ser desligados do formulário. Entrada: doc = Jsoup.parse("<form id=f><div><input name=a></div></form><p id=p></p>"); p.insertChildren(0, form.childNodes()): no original, form.formData() fica vazio; na versão refatorada, o input continua ligado ao form e aparece em formData(). Também há perda de desempenho (remoções uma a uma), que os testes não medem. | tipo_alteracao (revisão por coerência): Consequência da revisão de comportamento_alterado; mesmo critério de S063 (diferença no estado interno do FormElement e, por ele, em formData()).
- S053 (qwen3-8b|ForeignNames.normalizeAttributes@52|especifico|r5; automática: bem_sucedida; outro): O laço passou a aplicar sempre a tabela de casos do SVG (findDefinedCase(SvgAttributes, orig)) sem verificar o namespace, e o ramo do MathML (definitionURL) foi removido do método-alvo. Como ForeignNames.normalizeAttributes é chamado por createElementFor para todo namespace não HTML, em <math definitionURL="x"> o original mantém a chave 'definitionURL' e a nova versão a reduz a 'definitionurl'; em <math viewbox="0 0 1 1"> o original gera 'viewbox' e a nova versão gera 'viewBox'. | normalizeAttributes passou a ignorar o namespace: aplica o mapeamento de caixa do SVG a qualquer namespace e perdeu o caso MathML. Entradas: em MathML, "definitionURL" vira "definitionurl" (antes ficava "definitionURL"); em MathML ou HTML, "VIEWBOX" vira "viewBox" (antes "viewbox"). | tipo_alteracao: normalizeAttributes é void: a diferença aparece no estado do Attributes recebido (chaves dos atributos do elemento criado), não num valor de retorno. Mesmo critério de S059 e S063. Descrição: o laço passou a aplicar sempre a tabela de caixa do SVG (findDefinedCase(SvgAttributes, orig)) sem olhar o namespace, e o caso MathML (definitionURL) saiu do método-alvo. Entradas: em <math definitionURL="x"> a chave vira definitionurl (antes definitionURL); em <math viewbox="0 0 1 1"> vira viewBox (antes viewbox). | ref_outra: Criar métodos não usados (applySvgAttributeCase/applyMathmlAttributeCase) não é refatoração do catálogo; o fato fica nas observações.
- S059 (qwen3-8b|HttpConnection.Response.implWritePost@1315|generico|r2; automática: bem_sucedida; outro): writeMultipartFormData escreve um "\r\n" extra antes do delimitador final: cada parte já termina com "\r\n" (writeMultipartPart) e depois vem w.write("\r\n"); w.write("--"); ... Para um POST multipart com data("a","b"), o original envia '...\r\n\r\nb\r\n--BOUNDARY--' e a nova versão envia '...\r\n\r\nb\r\n\r\n--BOUNDARY--', de modo que o valor do último campo passa a ser recebido como 'b\r\n'. Com data vazia, o corpo passa de '--B--' para '\r\n--B--'. Além disso, a IllegalStateException para corpo de tipo inesperado passou a ter mensagem (antes sem mensagem) e há um w.flush() adicional. | O corpo multipart mudou: writeMultipartFormData escreve um "\r\n" extra antes do delimitador final (cada parte já termina com "\r\n"), ficando "...\r\n\r\n--boundary--", e faz w.flush() a mais. A IllegalStateException para body de tipo não suportado passou a ter mensagem. Entrada: qualquer POST multipart (ex.: data com arquivo) produz bytes diferentes.
- S063 (qwen3-8b|Node.addChildren@618|especifico|r1; automática: bem_sucedida; outro): O caminho rápido (quando children é exatamente a lista de filhos de outro pai) foi removido, e com ele a chamada firstParent.empty(). Quando o pai de origem é um FormElement, empty() remove de linkedEls todos os controles descendentes, ao passo que o caminho geral chama removeChild apenas para os filhos diretos (linkedEls.remove(out)). Ex.: doc = Jsoup.parse("<form id=f><div><input name=a></div></form><p id=p></p>"); p.insertChildren(0, form.childNodes()): no original form.elements()/formData() fica vazio; na nova versão o input continua ligado ao form (está no documento) e aparece em formData(). Também foram removidos Validate.notNull e o retorno antecipado para array vazio (o notNull continua em validateChildren; o array vazio agora executa ensureChildNodes/addAll/reindex sem efeito visível). Há ainda perda de desempenho (remoções um a um). | comportamento_alterado: A dá uma entrada concreta e reproduzível; B avaliou só o caminho geral ("igual a S041"). FormElement.elements() une os controles de linkedEls que ainda estão no documento, então tirar firstParent.empty() muda o resultado. Conferido no código: FormElement sobrescreve empty() com linkedEls.removeIf(this::isDescendant), e removeChild só tira o filho direto. Atenção: S041 tem exatamente a mesma remoção do caminho rápido e ficou com não pelos dois; para manter a coerência, S041 deveria ser revista. Descrição: foi removido o caminho rápido para quando children é toda a lista de filhos de outro pai, e com ele firstParent.empty(). Quando esse pai é um FormElement, empty() desliga de linkedEls os controles descendentes; o caminho geral chama removeChild só para os filhos diretos. Entrada: doc = Jsoup.parse("<form id=f><div><input name=a></div></form><p id=p></p>"); p.insertChildren(0, form.childNodes()): no original form.formData() fica vazio, na nova versão o input continua ligado ao form e aparece em formData(). | tipo_alteracao: A diferença está no estado interno do FormElement (linkedEls) e, por ele, no conteúdo de formData(). Mesmo critério de S053.
- S074 (llama3.1-8b|Attributes.equals@605|especifico|r3; automática: sem_efeito; valor de retorno): Em equalsInternal os laços trocaram o campo size (total de entradas, inclusive chaves internas) por size(), que conta só as chaves não internas. Se houver chave interna antes de atributos comuns, as posições finais deixam de ser comparadas. Ex.: a = new Attributes(); a.userData("k","v"); a.put("x","1"); b = new Attributes(); b.put("x","2"); o original retorna a.equals(b) == false (size()==1 em ambos e o atributo x difere), a nova versão percorre só i=0 (chave interna, ignorada) e retorna true. O laço interno j < size() também deixa de contar ocorrências em posições finais. | Os laços passaram a usar size() em vez do campo size. size() conta só chaves não internas, então quando há chaves internas (ex.: dados de usuário/rastreamento de posição) os laços param antes e deixam de comparar atributos públicos. Entrada: A e B com uma chave interna na posição 0 e "a"="1" em A e "a"="2" em B; o original retorna false e o novo retorna true. | ref_outra: Criar um método sem uso (calculateHashCode) não é refatoração do catálogo; o fato fica nas observações.
- S075 (llama3.1-8b|Attribute.isValidHtmlKey@251|especifico|r4; automática: sem_efeito; valor de retorno): isValidHtmlKey ganhou uma regra de primeiro caractere (só letra, _ ou :) que não existia, e chama key.charAt(0) sem testar vazio. Entradas: "@click" ou "1a" passam de true para false; "" passa de false para StringIndexOutOfBoundsException. | comportamento_alterado: Mesmo critério de S008 e S034: o método-alvo devolve outro valor para entradas que chegam a ele, e o único chamador mascara a diferença no resultado final. Descrição: isValidHtmlKey ganhou uma regra de primeiro caractere (letra, _ ou :), copiada de XML, e perdeu a guarda de string vazia. Entradas: "@click" e "1a" passam de true para false; "" passa de false para StringIndexOutOfBoundsException (caso que getValidKey evita). A saída de getValidKey não muda; só aumenta o custo da regex. | tipo_alteracao: Consequência do consenso em comportamento_alterado: isValidHtmlKey("@click") passa de true para false. | ref_decompor_condicional: A validação foi dividida em isValidHtmlKeyStart/Body, o que é Extrair Função. Nenhuma condicional teve a condição e os ramos decompostos. Mesmo resultado de S008, em que os dois marcaram não. | qualidade_nomes: isValidHtmlKeyStart sugere uma regra de início que o HTML não tem; o nome é enganoso (mesmo critério de S008).
- S080 (llama3.1-8b|Attributes.equals@605|generico|r3; automática: bem_sucedida; tratamento de nulos): O original compara multiconjuntos de pares chave/valor com Objects.equals(vals[i], ...), distinguindo valor null de "". O refatorado monta dois HashMaps convertendo null em "" (thisMap.put(key, vals[i] != null ? (String) vals[i] : "")), de modo que um atributo booleano sem valor passa a ser igual a um atributo com valor vazio. Ex.: Jsoup.parse("<p a>") e Jsoup.parse("<p a=''>"): os Attributes do <p> (null vs "", pois o Token guarda null quando não há valor) davam equals = false e passam a dar true; idem new Attributes().put("a", (String) null) vs put("a", ""). Além disso, chaves duplicadas (possíveis com deduplicação desligada) colapsam no mapa: [a=1, a=2] vs [a=2, a=1] era true e passa a false (o mapa guarda só o último valor). | equals passou a comparar mapas e converte valor null em "": um atributo booleano sem valor (null) fica igual a um atributo com valor vazio. Entrada: A com "hidden"=null e B com "hidden"=""; o original retorna false e o novo true. O mapa também colapsa chaves repetidas, contadas no original.
- S085 (llama3.1-8b|Node.addChildren@618|especifico|r4; automática: bem_sucedida; ordem de efeitos colaterais): O original primeiro desliga todos os filhos dos pais antigos (setParentNodeUnchecked) e só depois faz nodes.addAll(index, ...); o refatorado intercala remoção e inserção nó a nó (nodes.add(index, child); index++) e removeu o caminho rápido (firstParent.empty()). Como removeChild usa out.siblingIndex quando o pai tem índices válidos e nodes.add não invalida os índices, um filho que já pertence a este pai é removido pela posição errada depois de uma inserção anterior. Ex.: p com filhos [A,B,C] e X filho de outro elemento; p.insertChildren(0, X, C): original resulta em [X,C,A,B]; refatorado insere X em 0 ([X,A,B,C]), depois remove o índice 2 (B, e não C) e insere C em 1, resultando em [X,C,A,C] com C duplicado e B fora da lista mas ainda com parent = p. Também reindexChildren passa a partir do índice final, e não do de inserção. | O laço agora intercala remover do pai antigo (setParentNodeUnchecked) e inserir na posição index++, em vez de desligar todos e depois inserir em bloco. Quando os filhos já pertencem a este elemento, a ordem final muda. Entrada: elemento com filhos [A,B,C] e addChildren(1, A, B): original fica [C,A,B], novo fica [A,C,B]. Também removeu o caminho rápido de mover todos os filhos de um pai. | ref_remover_codigo_morto: O caminho rápido removido era executado e tinha efeito (é por isso que o comportamento mudou), então não era código morto. Em S063 o sim vem da remoção de Validate.notNull, que era redundante. | ref_outra: Substituir Algoritmo: a inserção em bloco foi reescrita como inserção nó a nó, sem o caminho rápido. Mesmo critério de S008.
- S094 (qwen3-8b|CharacterReader.nextIndexOf@319|generico|r2; automática: bem_sucedida; exceções lançadas): Para seq vazia, o original lança StringIndexOutOfBoundsException em seq.charAt(0); o refatorado retorna 0 pela nova guarda 'if (seqLength == 0) return 0'. Ex.: new CharacterReader("abc").consumeTo("") (método público que chama nextIndexOf) lançava exceção e passa a retornar "" sem consumir nada. Para seq não vazia, a busca ingênua com matchesSequence dá o mesmo resultado, inclusive o -1 quando a sequência ultrapassa bufLength. | Para sequência vazia o original lançava StringIndexOutOfBoundsException em seq.charAt(0); o novo retorna 0. Entrada: nextIndexOf(""). Nos demais casos o resultado é o mesmo.

## Refatorações aplicadas (consenso)

| Refatoração | Qwen3 genérico | Qwen3 específico | Llama genérico | Llama específico | Total |
|---|---|---|---|---|---|
| Extrair Função | 4 (16%) | 17 (68%) | 8 (32%) | 14 (56%) | 43 (43%) |
| Decompor Condicional | 0 (0%) | 3 (12%) | 2 (8%) | 3 (12%) | 8 (8%) |
| Substituir Condicional Aninhada por Cláusulas de Guarda | 0 (0%) | 0 (0%) | 0 (0%) | 0 (0%) | 0 (0%) |
| Consolidar Expressão Condicional | 0 (0%) | 3 (12%) | 0 (0%) | 0 (0%) | 3 (3%) |
| Renomear Variável | 0 (0%) | 0 (0%) | 0 (0%) | 1 (4%) | 1 (1%) |
| Alterar Declaração de Função | 0 (0%) | 0 (0%) | 1 (4%) | 0 (0%) | 1 (1%) |
| Substituir Laço por Outra Estrutura | 0 (0%) | 0 (0%) | 0 (0%) | 0 (0%) | 0 (0%) |
| Remover Código Morto ou Redundante | 0 (0%) | 2 (8%) | 0 (0%) | 0 (0%) | 2 (2%) |
| Outra | 5 (20%) | 4 (16%) | 2 (8%) | 5 (20%) | 16 (16%) |
| Nenhuma | 17 (68%) | 4 (16%) | 14 (56%) | 7 (28%) | 42 (42%) |

Outras refatorações citadas: Internalizar Variável (Inline Variable: length) | Internalizar Variável (length substituída por key.isEmpty()/key.length()); Substituir Algoritmo (lista negra de caracteres trocada por lista branca alfanumérica); Laço for trocado por while com variável local (Remover Atribuições a Parâmetros) | Remover Atribuições a Parâmetros (for sobre o parâmetro start virou while com variável local current); Remover Atribuições a Parâmetros (normalizedActual/normalizedValue no lugar de reatribuir actual/value) | Remover Atribuições a Parâmetros (variáveis normalizedActual/normalizedValue); Internalizar Variável (token substituído pelo campo currentToken) | Internalizar Variável Temporária (token substituído por currentToken); Internalizar Variável (Inline Variable: length) | Internalizar Variável (length); Internalizar Variável (range); Internalizar Variável (Inline Variable: length) | Internalizar Variável (length) e adição de quatro métodos privados não utilizados; Deslizar Instruções (declaração de capped movida para perto do uso); Substituir Algoritmo (contagem por laços aninhados trocada por comparação de HashMaps) | Substituir Algoritmo (contagem por laços trocada por comparação de HashMap); Substituir Algoritmo (remoção do caminho rápido de wrap e inserção nó a nó); Internalizar Variável (dest, destAttrs, sourceTag e numDiscarded substituídos por meta.el, meta.el.attributes(), sourceEl.normalName() e meta.numAttribsDiscarded) | Internalizar Variável (sourceTag, dest, destAttrs, numDiscarded trocados por meta.el/meta.numAttribsDiscarded); Deslizar Instruções (reset/max movidos para depois do try) | Deslocar Instruções (input.reset() e input.max(origMax) movidos para depois do try-with-resources); Substituir Algoritmo (busca reescrita com matchesSequence, sem o salto pelo primeiro caractere) | Substituir Algoritmo (varredura pelo primeiro caractere trocada por comparação posição a posição); Internalizar Variável (Inline Variable: length) | Internalizar Variável (length substituída por key.isEmpty()/key.length()); Dividir Variável (c separada em firstChar e c local do laço); Internalizar Variável (length) | Internalizar Variável (length) e Dividir Variável Temporária (c reaproveitada virou firstChar e c local ao laço)

## Qualidade dos nomes (consenso)

| Condição | 1 (piores) | 2 (equivalentes) | 3 (mais claros) |
|---|---|---|---|
| Qwen3 genérico | 0 (0%) | 20 (80%) | 5 (20%) |
| Qwen3 específico | 2 (8%) | 14 (56%) | 9 (36%) |
| Llama genérico | 2 (8%) | 18 (72%) | 5 (20%) |
| Llama específico | 4 (16%) | 13 (52%) | 8 (32%) |

## Conferência manual da integração (amostra de 40 recusadas e 20 integradas)

| Grupo | Decisão do script | Conferidas | Corretas |
|---|---|---|---|
| integrada | bem_sucedida | 5 | 5 |
| integrada | insegura / compilacao | 4 | 4 |
| integrada | insegura / testes | 5 | 5 |
| integrada | sem_efeito | 6 | 5 |
| recusada | insegura / integracao (assinatura_alterada) | 1 | 1 |
| recusada | insegura / integracao (erro_sintaxe) | 2 | 2 |
| recusada | insegura / integracao (truncada) | 37 | 36 |
| integrada | total | 20 | 19 |
| recusada | total | 40 | 39 |
| total | | 60 | 58 |

Decisões consideradas incorretas:

- I018 (llama3.1-8b|HtmlTreeBuilderState.InBody.inBodyStartTag@289|especifico|r5; insegura / integracao (truncada)): Recusa como 'truncada' incorreta quanto ao código. A geração parou pelo limite (finish_reason=length, 6643/6643 tokens), mas o corte caiu só no texto explicativo final. Os dois blocos de código estão fechados (``` nas linhas 803 e 864 da resposta bruta) e com chaves equilibradas: o 1º é a classe inteira com inBodyStartTag e processStartTag; o 2º é uma versão alternativa de processStartTag. Ou seja, o script recusou pelo finish_reason, não pelo código, e a falha é do procedimento. Ressalva: a resposta provavelmente seria recusada por outro motivo, porque o 1º bloco declara inBodyStartTag duas vezes e o 2º bloco duplica processStartTag (ambiguidade de candidatos), então o efeito no resultado é provavelmente nulo.
- I053 (llama3.1-8b|HttpConnection.Response.looksLikeUtf8@1241|generico|r5; sem_efeito): Integração incorreta. A resposta tem dois blocos com looksLikeUtf8: o 1º ('Mudou-se apenas a assinatura do método para manter a mesma') é igual ao original; o 2º ('Agora, vamos refatorar o método...') é a refatoração de fato, com teste de tamanho e de BOM, junto com fixHeaderEncoding. O script registrou 2 candidatos e integrou o 1º. Por isso a classe integrada ficou idêntica à original e a decisão saiu 'sem_efeito'. O código integrado não reproduz a refatoração da resposta; o certo seria usar o último bloco ou recusar por ambiguidade.

## Números do artigo que dependem da classificação

Calculados pelo mesmo código (07_analise.py) com a classificação automática e com a final. Saídas completas em analise_automatica/ e analise_final/.

| Número | Automática | Final | Mudou |
|---|---|---|---|
| Total: bem_sucedida | 114 (6.8%) | 105 (6.2%) | **sim** |
| Total: sem_efeito | 248 (14.8%) | 243 (14.5%) | **sim** |
| Total: insegura | 1318 (78.5%) | 1332 (79.3%) | **sim** |
| Qwen3 genérico: bem_sucedida | 50 (11.9%) | 48 (11.4%) | **sim** |
| Qwen3 genérico: sem_efeito | 123 (29.3%) | 123 (29.3%) |  |
| Qwen3 genérico: insegura | 247 (58.8%) | 249 (59.3%) | **sim** |
| Qwen3 genérico: insegura por integracao | 133 (31.7%) | 133 (31.7%) |  |
| Qwen3 genérico: insegura por compilacao | 44 (10.5%) | 44 (10.5%) |  |
| Qwen3 genérico: insegura por testes | 70 (16.7%) | 70 (16.7%) |  |
| Qwen3 genérico: insegura por inspecao | 0 (0.0%) | 2 (0.5%) | **sim** |
| Qwen3 genérico: bem-sucedidas com piora na classe | 44 | 42 | **sim** |
| Qwen3 genérico: bem-sucedidas com marca misto | 5 | 5 |  |
| Qwen3 genérico: critério estrito | 41 | 39 | **sim** |
| Qwen3 genérico: soluções que preservam o comportamento (QP4) | 173 | 171 | **sim** |
| Qwen3 específico: bem_sucedida | 38 (9.0%) | 34 (8.1%) | **sim** |
| Qwen3 específico: sem_efeito | 57 (13.6%) | 57 (13.6%) |  |
| Qwen3 específico: insegura | 325 (77.4%) | 329 (78.3%) | **sim** |
| Qwen3 específico: insegura por integracao | 228 (54.3%) | 228 (54.3%) |  |
| Qwen3 específico: insegura por compilacao | 42 (10.0%) | 42 (10.0%) |  |
| Qwen3 específico: insegura por testes | 55 (13.1%) | 55 (13.1%) |  |
| Qwen3 específico: insegura por inspecao | 0 (0.0%) | 4 (1.0%) | **sim** |
| Qwen3 específico: bem-sucedidas com piora na classe | 34 | 32 | **sim** |
| Qwen3 específico: bem-sucedidas com marca misto | 1 | 1 |  |
| Qwen3 específico: critério estrito | 34 | 30 | **sim** |
| Qwen3 específico: soluções que preservam o comportamento (QP4) | 95 | 91 | **sim** |
| Llama genérico: bem_sucedida | 13 (3.1%) | 12 (2.9%) | **sim** |
| Llama genérico: sem_efeito | 42 (10.0%) | 41 (9.8%) | **sim** |
| Llama genérico: insegura | 365 (86.9%) | 367 (87.4%) | **sim** |
| Llama genérico: insegura por integracao | 100 (23.8%) | 100 (23.8%) |  |
| Llama genérico: insegura por compilacao | 169 (40.2%) | 169 (40.2%) |  |
| Llama genérico: insegura por testes | 96 (22.9%) | 96 (22.9%) |  |
| Llama genérico: insegura por inspecao | 0 (0.0%) | 2 (0.5%) | **sim** |
| Llama genérico: bem-sucedidas com piora na classe | 12 | 12 |  |
| Llama genérico: bem-sucedidas com marca misto | 3 | 3 |  |
| Llama genérico: critério estrito | 7 | 7 |  |
| Llama genérico: soluções que preservam o comportamento (QP4) | 55 | 53 | **sim** |
| Llama específico: bem_sucedida | 13 (3.1%) | 11 (2.6%) | **sim** |
| Llama específico: sem_efeito | 26 (6.2%) | 22 (5.2%) | **sim** |
| Llama específico: insegura | 381 (90.7%) | 387 (92.1%) | **sim** |
| Llama específico: insegura por integracao | 183 (43.6%) | 183 (43.6%) |  |
| Llama específico: insegura por compilacao | 143 (34.0%) | 143 (34.0%) |  |
| Llama específico: insegura por testes | 55 (13.1%) | 55 (13.1%) |  |
| Llama específico: insegura por inspecao | 0 (0.0%) | 6 (1.4%) | **sim** |
| Llama específico: bem-sucedidas com piora na classe | 12 | 11 | **sim** |
| Llama específico: bem-sucedidas com marca misto | 1 | 1 |  |
| Llama específico: critério estrito | 12 | 10 | **sim** |
| Llama específico: soluções que preservam o comportamento (QP4) | 39 | 33 | **sim** |
| QP1 sucesso: GEE qwen3-8b OR (IC 95%), p | 0.74 (0.39 a 1.40), p = 0.35 | 0.68 (0.36 a 1.29), p = 0.239 | **sim** |
| QP1 sucesso: GEE llama3.1-8b OR (IC 95%), p | 1.00 (0.37 a 2.68), p = 1 | 0.91 (0.31 a 2.72), p = 0.872 | **sim** |
| QP1 sucesso: GEE llama_vs_qwen_generico OR (IC 95%), p | 0.24 (0.10 a 0.54), p = 0.000684 | 0.23 (0.10 a 0.52), p = 0.000387 | **sim** |
| QP1 sucesso: Wilcoxon llama3.1-8b médias gen/esp, dif (IC), W, p, r | 0.031/0.031, 0.000 (-0.029 a 0.031), W = 30.0, p = 0.786, r = -0.09 | 0.029/0.026, -0.002 (-0.029 a 0.029), W = 26.0, p = 0.522, r = -0.21 | **sim** |
| QP1 sucesso: Wilcoxon qwen3-8b médias gen/esp, dif (IC), W, p, r | 0.119/0.090, -0.029 (-0.093 a 0.031), W = 97.5, p = 0.215, r = -0.29 | 0.114/0.081, -0.033 (-0.093 a 0.021), W = 87.5, p = 0.203, r = -0.31 | **sim** |
| QP3 insegura: GEE qwen3-8b OR (IC 95%), p | 2.40 (1.59 a 3.62), p = 3.14e-05 | 2.48 (1.64 a 3.77), p = 1.87e-05 | **sim** |
| QP3 insegura: GEE llama3.1-8b OR (IC 95%), p | 1.47 (0.90 a 2.40), p = 0.122 | 1.69 (1.03 a 2.78), p = 0.0375 | **sim** |
| QP3 insegura: GEE llama_vs_qwen_generico OR (IC 95%), p | 4.65 (3.09 a 6.99), p = 1.7e-13 | 4.76 (3.21 a 7.05), p = 7.63e-15 | **sim** |
| QP3 insegura: Wilcoxon llama3.1-8b médias gen/esp, dif (IC), W, p, r | 0.869/0.907, 0.038 (-0.012 a 0.083), W = 150.0, p = 0.0292, r = 0.43 | 0.874/0.921, 0.048 (0.005 a 0.090), W = 118.0, p = 0.0159, r = 0.49 | **sim** |
| QP3 insegura: Wilcoxon qwen3-8b médias gen/esp, dif (IC), W, p, r | 0.588/0.774, 0.186 (0.100 a 0.274), W = 141.0, p = 5.85e-05, r = 0.70 | 0.593/0.783, 0.190 (0.105 a 0.279), W = 115.0, p = 4.13e-05, r = 0.73 | **sim** |
| QP4 Llama específico: d_cc média (mediana) | -4.13 (-1) | -3.00 (0) | **sim** |
| QP4 Llama específico: d_cog média (mediana) | -5.44 (0) | -3.70 (0) | **sim** |
| QP4 Llama específico: d_ncss média (mediana) | -6.15 (-3) | -4.64 (-1) | **sim** |
| QP4 Llama específico: dc_cc média (mediana) | 7.41 (4) | 8.15 (4) | **sim** |
| QP4 Llama específico: dc_cog média (mediana) | 6.03 (2) | 7.79 (2) | **sim** |
| QP4 Llama específico: dc_ncss média (mediana) | 14.08 (11) | 15.03 (11) | **sim** |
| QP4 Llama específico: metodos_novos média (mediana) | 3.23 (3) | 3.06 (3) | **sim** |
| QP4 Llama específico: d_alertas_classe média (mediana) | 0.08 (0) | 0.18 (0) | **sim** |
| QP4 Llama genérico: d_cc média (mediana) | -2.35 (0) | -2.13 (0) | **sim** |
| QP4 Llama genérico: d_cog média (mediana) | -4.56 (0) | -4.47 (0) | **sim** |
| QP4 Llama genérico: d_ncss média (mediana) | -3.69 (0) | -3.64 (0) | **sim** |
| QP4 Llama genérico: dc_cc média (mediana) | 2.36 (1) | 2.49 (1) | **sim** |
| QP4 Llama genérico: dc_cog média (mediana) | 0.95 (0) | 1.09 (0) | **sim** |
| QP4 Llama genérico: dc_ncss média (mediana) | 5.45 (2) | 5.62 (2) | **sim** |
| QP4 Llama genérico: metodos_novos média (mediana) | 1.18 (1) | 1.21 (1) | **sim** |
| QP4 Llama genérico: d_alertas_classe média (mediana) | -0.05 (0) | -0.04 (0) | **sim** |
| QP4 Qwen3 específico: d_cc média (mediana) | -5.19 (-6) | -5.00 (-6) | **sim** |
| QP4 Qwen3 específico: d_cog média (mediana) | -7.85 (-5) | -7.40 (-5) | **sim** |
| QP4 Qwen3 específico: d_ncss média (mediana) | -8.53 (-9) | -7.99 (-9) | **sim** |
| QP4 Qwen3 específico: dc_cc média (mediana) | 3.82 (1) | 3.95 (1) | **sim** |
| QP4 Qwen3 específico: dc_cog média (mediana) | 1.72 (0) | 2.14 (0) | **sim** |
| QP4 Qwen3 específico: dc_ncss média (mediana) | 7.86 (3) | 8.20 (3) | **sim** |
| QP4 Qwen3 específico: metodos_novos média (mediana) | 2.32 (2) | 2.31 (2) | **sim** |
| QP4 Qwen3 específico: d_alertas_classe média (mediana) | -0.31 (0) | -0.24 (0) | **sim** |
| QP4 Qwen3 genérico: d_cc média (mediana) | -2.01 (0) | -1.94 (0) | **sim** |
| QP4 Qwen3 genérico: d_cog média (mediana) | -3.66 (0) | -3.48 (0) | **sim** |
| QP4 Qwen3 genérico: d_ncss média (mediana) | -3.50 (0) | -3.30 (0) | **sim** |
| QP4 Qwen3 genérico: dc_cc média (mediana) | 0.45 (0) | 0.44 (0) | **sim** |
| QP4 Qwen3 genérico: dc_cog média (mediana) | -0.95 (0) | -0.84 (0) | **sim** |
| QP4 Qwen3 genérico: dc_ncss média (mediana) | 1.77 (0) | 1.71 (0) | **sim** |
| QP4 Qwen3 genérico: metodos_novos média (mediana) | 0.61 (0) | 0.58 (0) | **sim** |
| QP4 Qwen3 genérico: d_alertas_classe média (mediana) | -0.34 (0) | -0.32 (0) | **sim** |
| QP4 Wilcoxon llama3.1-8b cc: n, dif (IC), W, p, r | 15, -0.19 (-2.26 a 2.07), W = 25.0, p = 0.799, r = -0.09 | 13, 0.97 (-0.86 a 3.23), W = 11.0, p = 0.688, r = 0.21 | **sim** |
| QP4 Wilcoxon llama3.1-8b cog: n, dif (IC), W, p, r | 15, 0.13 (-3.82 a 4.90), W = 26.0, p = 0.878, r = -0.05 | 13, 2.73 (-0.91 a 7.80), W = 9.0, p = 0.469, r = 0.36 | **sim** |
| QP4 Wilcoxon llama3.1-8b ncss: n, dif (IC), W, p, r | 15, -0.74 (-4.74 a 3.60), W = 36.5, p = 0.844, r = -0.06 | 13, 1.90 (-1.32 a 6.21), W = 22.5, p = 0.641, r = 0.18 | **sim** |
| QP4 Wilcoxon qwen3-8b cc: n, dif (IC), W, p, r | 28, -3.20 (-6.21 a -0.76), W = 49.0, p = 0.0365, r = -0.53 | 28, -3.06 (-6.02 a -0.64), W = 52.0, p = 0.0478, r = -0.50 | **sim** |
| QP4 Wilcoxon qwen3-8b cog: n, dif (IC), W, p, r | 28, -3.80 (-6.63 a -1.20), W = 34.0, p = 0.0141, r = -0.64 | 28, -3.70 (-6.40 a -1.18), W = 33.0, p = 0.0126, r = -0.65 | **sim** |
| QP4 Wilcoxon qwen3-8b ncss: n, dif (IC), W, p, r | 28, -6.88 (-12.56 a -2.22), W = 55.5, p = 0.0121, r = -0.60 | 28, -6.64 (-12.21 a -2.04), W = 56.0, p = 0.0126, r = -0.59 | **sim** |
