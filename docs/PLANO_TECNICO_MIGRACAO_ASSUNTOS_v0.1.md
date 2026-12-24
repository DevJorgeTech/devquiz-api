# Plano técnico proposto — migração de assuntos

**Status:** plano técnico aprovado para preparação da implementação. O domínio e o [mapa das 12 perguntas](MAPA_CLASSIFICACAO_PROPOSTO_2026-12-23.md) foram aprovados. Os scripts foram preparados e aguardam ensaio em cópia. Referência de escopo na [SPEC-002 proposta](SPEC-002_PROPOSTA_v0.2.md).

## 1. Escopo

Corrigir Categoria → Assunto → Pergunta. Preservar IDs existentes de categorias, assuntos e perguntas. Preservar integralmente `PERGUNTA_ALTERNATIVA`, `ALTERNATIVA_ASSUNTO`, alternativas, tags, partidas e respostas históricas. A aplicação continua selecionando partidas por categoria e dificuldade.

## 2. Modelo técnico recomendado

- Adicionar `ASSUNTO.ID_CATEGORIA`, com FK para `CATEGORIA` e obrigatoriedade após preenchimento.
- Adicionar `PERGUNTA.ID_ASSUNTO`, com obrigatoriedade após preenchimento.
- Manter `PERGUNTA.ID_CATEGORIA` para compatibilidade com a seleção atual. Criar chave única em `ASSUNTO (ID_ASSUNTO, ID_CATEGORIA)` e FK composta de `PERGUNTA (ID_ASSUNTO, ID_CATEGORIA)` para essa chave. As duas colunas da pergunta devem ser obrigatórias.
- Substituir a unicidade global de nome pela unicidade em `(ID_CATEGORIA, NM_ASSUNTO)`. Confirmar previamente a regra de comparação de nomes e as dependências da constraint e do índice antigo.
- Manter `PERGUNTA_ASSUNTO` durante a validação e descontinuá-la em etapa posterior, após aprovação da retirada e verificação dos consumidores. Preservar os vínculos originais em backup recuperável.

## 3. Preenchimento

O [diagnóstico local](DIAGNOSTICO_ORACLE_LOCAL_2026-12-23.md) encontrou 15 assuntos com categoria inferível e 74 perguntas. Para os 62 registros com um assunto, usar o vínculo existente. Para os 12 com dois assuntos, usar o mapa aprovado. Inferir a categoria de cada assunto pelas perguntas existentes e conferir a correspondência com as categorias atuais das perguntas.

Revalidar essas condições imediatamente antes da execução. Qualquer diferença no conjunto de dados interrompe o preenchimento até revisão do mapa. Os 86 vínculos originais precisam permanecer recuperáveis. A expectativa final é de 74 perguntas com um assunto cada.

## 4. Implantação recomendada

Para o ambiente local, usar uma janela com as escritas suspensas. Confirmar todos os consumidores, inclusive o MCP, e interromper a API e outros escritores antes de modificar o schema. Caso seja necessária implantação sem interrupção, elaborar um plano específico de coexistência e sincronização.

1. Registrar a versão do schema, a configuração dos consumidores e as contagens. Preparar backup recuperável e testar a restauração em uma cópia isolada.
2. Ensaiar em cópia o plano completo, inclusive o retorno. Medir duração e verificar dependências, constraints e índices reais.
3. Com a janela autorizada, adicionar as colunas inicialmente opcionais. Preencher a categoria dos assuntos e o assunto único das perguntas conforme o mapa validado.
4. Reconciliar as relações e validar FKs, obrigatoriedade e unicidade. Retirar a unicidade global e seu índice quando necessário, após garantir a nova regra. Registrar cada etapa concluída.
5. Implantar a versão compatível da API. Manter a tabela associativa antiga preservada durante a validação e definir como mantê-la ou impedir seu uso enquanto a nova versão estiver ativa.
6. Executar testes de integridade e da API. Reabrir as escritas apenas após aprovação dos resultados. A retirada física de `PERGUNTA_ASSUNTO` exige uma etapa posterior aprovada.

## 5. API

Mapear categoria obrigatória em `Assunto` e assunto obrigatório em `Pergunta`. Manter o mapeamento de categoria da pergunta e validar a correspondência. Remover o uso da coleção antiga de assuntos quando os consumidores estiverem preparados. Revisar cargas de exemplo e testes que criam perguntas.

Preservar os contratos de partida e a seleção por categoria. Testar criação e leitura de perguntas, geração de partidas, respostas, pontuação, histórico e catálogo. Conferir que os vínculos e atributos de alternativas e tags permanecem iguais.

## 6. Recuperação e interrupção

DDL no Oracle envolve commits implícitos. Em caso de erro, interromper a sequência, manter as escritas suspensas e seguir o procedimento de restauração ensaiado. O retorno da API precisa corresponder à versão restaurada do schema. Caso as escritas já tenham sido reabertas, avaliar e preservar os novos dados antes de restaurar o backup.

## 7. Aceite

- Os 15 assuntos possuem categoria válida e as 74 perguntas possuem exatamente um assunto da mesma categoria, conforme o mapa.
- A nova unicidade está validada e não há vínculos incompatíveis.
- Os 86 vínculos originais estão recuperáveis e as 12 escolhas são rastreáveis.
- Os conjuntos de vínculos de alternativas e tags e seus atributos permanecem iguais, conferidos antes e depois.
- A API passa nos testes e a recuperação foi demonstrada em cópia.

## 8. Aprovação de execução

O responsável aprovou o plano para preparação dos scripts e ajustes da API. A execução no banco original requer autorização específica após o ensaio e a validação do backup.
