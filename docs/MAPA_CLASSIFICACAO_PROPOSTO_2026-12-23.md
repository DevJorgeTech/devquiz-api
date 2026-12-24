# Proposta de classificação das 12 perguntas — 23/12/2026

**Status:** mapa aprovado pelo responsável na conversa. Nenhum vínculo foi alterado. A proposta usa os enunciados e os nomes dos dois assuntos atuais, consultados no Oracle local em transação somente leitura. A categoria de cada pergunta é preservada. O conteúdo das alternativas não foi consultado para esta classificação.

| ID pergunta | Enunciado | Assuntos atuais (ID e nome) | Assunto único proposto | Justificativa | Confiança |
| ---: | --- | --- | --- | --- | --- |
| 2 | No Kafka, o que representa um tópico (topic)? | 1 Fundamentos do Kafka · 2 Brokers e tópicos | 2 Brokers e tópicos | O conceito central é tópico. | Alta |
| 3 | O que é um broker em um cluster Kafka? | 1 Fundamentos do Kafka · 2 Brokers e tópicos | 2 Brokers e tópicos | O enunciado trata diretamente de broker. | Alta |
| 4 | Qual é o papel de uma partição (partition) em um tópico Kafka? | 2 Brokers e tópicos · 3 Partições e replicação | 3 Partições e replicação | O foco é a função da partição. | Alta |
| 9 | Em que cenário a idempotência do produtor Kafka é especialmente importante? | 4 Produtores · 6 Entrega e processamento | 4 Produtores | A idempotência é apresentada no contexto do produtor. Entrega e processamento também é plausível se a resposta enfatizar reenvios e duplicatas. | Média |
| 11 | Em um fluxo de consumo, qual abordagem é adequada para tratar falhas transitórias e falhas permanentes de processamento? | 6 Entrega e processamento · 7 Resiliência e recuperação | 7 Resiliência e recuperação | O foco é o tratamento de falhas. | Alta |
| 16 | Qual alternativa representa melhor um critério de aceite? | 12 Especificação · 14 Requisitos e regras de negócio | 14 Requisitos e regras de negócio | Critérios de aceite tornam verificáveis os requisitos. Especificação também é plausível conforme a organização do plano. | Média |
| 17 | Por que ambiguidades devem ser resolvidas antes de delegar a implementação a um agente de IA? | 10 Implementação com IA · 12 Especificação | 12 Especificação | O foco proposto é eliminar ambiguidades na especificação antes de implementar. | Média |
| 19 | Ao utilizar IA para implementar uma funcionalidade, qual prática está mais alinhada ao SDD? | 9 Validação e testes · 10 Implementação com IA | 10 Implementação com IA | O contexto explícito é implementar com IA. A resposta correta pode deslocar o foco para validação e testes. | Baixa |
| 20 | O que deve acontecer quando uma mudança de escopo altera o comportamento esperado do sistema? | 11 Evolução e rastreabilidade · 12 Especificação | 11 Evolução e rastreabilidade | A mudança de escopo exige evolução controlada e rastreabilidade. | Média |
| 22 | Uma especificação deve descrever obrigatoriamente cada classe, método e linha de código da solução? | 12 Especificação · 15 Fundamentos do SDD | 12 Especificação | O foco é o nível de detalhe de uma especificação. | Alta |
| 23 | Em um processo iterativo de SDD, como a equipe deve lidar com uma lacuna descoberta durante a implementação? | 11 Evolução e rastreabilidade · 13 Planejamento e tarefas | 11 Evolução e rastreabilidade | A lacuna pede revisão controlada da especificação. | Média |
| 24 | Qual prática fortalece a rastreabilidade em um projeto orientado por especificações? | 9 Validação e testes · 11 Evolução e rastreabilidade | 11 Evolução e rastreabilidade | O enunciado pergunta diretamente sobre rastreabilidade. | Alta |

## Aprovação e reconciliação

- O responsável aprovou as escolhas propostas, incluindo as de confiança média e baixa. As indicações de confiança registram a incerteza da análise inicial.
- Para cada pergunta, manter no mapa o assunto escolhido e registrar o vínculo excedente antes de qualquer alteração. Os vínculos de `ALTERNATIVA_ASSUNTO` precisam ser reconciliados separadamente após a escolha.
- As outras 62 perguntas têm um único assunto conforme o diagnóstico anterior. A seleção proposta para estas 12 resultaria em 74 vínculos pergunta–assunto no modelo final, preservando os 86 vínculos originais no registro de migração.
- A aprovação do mapa não autoriza escrita no Oracle. A execução depende da aprovação do plano técnico e da janela de mudança.
