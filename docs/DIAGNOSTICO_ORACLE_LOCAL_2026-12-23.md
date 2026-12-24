# Diagnóstico Oracle local — 23/12/2026

**Escopo autorizado:** desenvolvimento local, metadados e contagens agregadas. Consultas executadas via JDBC em transação `READ ONLY`. Nenhum DDL ou DML foi executado. Não foram consultados textos de perguntas, dados pessoais ou identificadores individuais.

## Ambiente e estrutura

- Oracle Database 21c Express Edition, versão informada `21.0.0.0.0`.
- `ASSUNTO` não possui `ID_CATEGORIA` e mantém `UK_ASSUNTO_NOME` global.
- `PERGUNTA` possui `ID_CATEGORIA` obrigatório e não possui `ID_ASSUNTO`.
- `PERGUNTA_ASSUNTO` e `ALTERNATIVA_ASSUNTO` existem. As PKs, FKs e a unicidade de nome inspecionadas estavam `ENABLED` e `VALIDATED`.
- O primeiro acesso no ambiente restrito falhou com `ORA-12541`. Com acesso autorizado ao host, o listener e a instância estavam ativos e o diagnóstico concluiu com sucesso.

## Contagens

| Objeto | Registros |
| --- | ---: |
| CATEGORIA | 2 |
| ASSUNTO | 15 |
| PERGUNTA | 74 |
| ALTERNATIVA | 671 |
| PERGUNTA_ASSUNTO | 86 |
| ALTERNATIVA_ASSUNTO | 144 |
| PERGUNTA_ALTERNATIVA | 671 |
| TAG | 33 |
| PERGUNTA_TAG | 75 |
| ALTERNATIVA_TAG | 300 |

| Verificação | Resultado |
| --- | ---: |
| Perguntas com um assunto | 62 |
| Perguntas com dois assuntos | 12 |
| Perguntas sem assunto | 0 |
| Assuntos sem perguntas | 0 |
| Assuntos utilizados em mais de uma categoria de pergunta | 0 |
| Assuntos com uma única categoria inferível pelas perguntas | 15 |
| Assuntos ligados apenas a alternativas | 0 |
| Alternativas usadas em perguntas de mais de uma categoria | 0 |
| Vínculos alternativa–assunto sem nenhuma pergunta compatível | 0 |

Entre as 96 alternativas com assunto, 48 possuem um assunto e 48 possuem dois. Um vínculo alternativa–assunto foi considerado compatível quando existe pelo menos uma pergunta ligada à alternativa e ao mesmo assunto. Isso não comprova compatibilidade em todas as utilizações da alternativa.

## Consequências para a proposta

Os 15 assuntos têm categoria inferível a partir das perguntas. O mapeamento pode ser preparado para validação, sem necessidade aparente de dividir assuntos entre categorias neste conjunto. As 12 perguntas com dois assuntos exigem uma decisão explícita sobre qual será o assunto único. Preservar os 86 vínculos originais para auditoria e recuperação.

Os 144 vínculos de alternativas precisam ser preservados até esclarecer a finalidade de `ALTERNATIVA_ASSUNTO`. Nenhuma alternativa apresentou uso em perguntas de categorias diferentes nas contagens realizadas. A escolha do assunto único pode afetar a compatibilidade de vínculos após a mudança e deve ser verificada na reconciliação.

## Próximo passo

Revisar as 12 perguntas com múltiplos assuntos em um procedimento autorizado para consulta individual de conteúdo de ensino. Definir o assunto único de cada uma e o tratamento dos vínculos excedentes. O escopo desta execução cobriu apenas contagens agregadas.

Após aprovar o mapeamento e as decisões técnicas da [proposta v0.2](SPEC-002_PROPOSTA_v0.2.md), planejar o ensaio em cópia recuperável. A execução de migração continua pendente de aprovação.

As contagens representam o momento da consulta. Revalidá-las antes da migração se houver alterações no ambiente.
