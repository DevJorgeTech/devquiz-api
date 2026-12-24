# Proposta de evolução do Oracle DEVQUIZ — v0.2

**Status:** proposta para revisão e incorporação à SPEC-002 do projeto MCP. As decisões de domínio abaixo foram confirmadas pelo responsável. O plano técnico foi aprovado para preparação da implementação. A execução depende de autorização específica.

**Escopo confirmado nesta revisão:** corrigir a hierarquia de assuntos entre categorias e perguntas. Preservar os relacionamentos entre perguntas e alternativas e os atributos dessa associação. Preservar `ALTERNATIVA_ASSUNTO`. As tags e a tabela legada foram retiradas posteriormente conforme a [especificação de limpeza](SPEC_LIMPEZA_LEGADO_TAGS_v1.0.md). O [mapa das 12 perguntas](MAPA_CLASSIFICACAO_PROPOSTO_2026-12-23.md) foi aprovado pelo responsável. A execução da migração permanece pendente de autorização específica.

**Fontes:** SPEC-002 v0.1 e SPEC-001 v0.9 em `C:/devquiz-mcp-server/docs/`, DDL exportado em `docs/database/DEVQUIZ_schema.sql` nesse projeto e mapeamentos da API principal. A análise é estática. O diagnóstico posterior do ambiente local está registrado em [relatório próprio](DIAGNOSTICO_ORACLE_LOCAL_2026-12-23.md).

## 1. Objetivo e decisões de domínio

Representar o plano de ensino por Categoria → Assunto → Pergunta → Alternativas. Cada assunto pertence a exatamente uma categoria; cada pergunta possui exatamente um assunto. Uma categoria pode ter vários assuntos e um assunto pode ter várias perguntas. Categorias e assuntos podem existir antes de receber perguntas.

Alternativas continuam reutilizáveis por meio de `PERGUNTA_ALTERNATIVA`. Correção, compatibilidade e dificuldade permanecem atributos da associação. O mesmo nome de assunto pode existir em categorias diferentes, com IDs próprios.

O primeiro incremento MCP permanece somente leitura. A migração do banco é uma iniciativa separada. Tags ficam fora do escopo funcional do MCP e suas tabelas permanecem nesta etapa. A finalidade de `ALTERNATIVA_ASSUNTO` ainda precisa ser esclarecida.

## 2. Modelo técnico proposto

| Objeto | Estado proposto |
| --- | --- |
| `CATEGORIA` | Preservar a chave e os registros. |
| `ASSUNTO` | Adicionar `ID_CATEGORIA`, FK para `CATEGORIA`, obrigatório no estado final. Substituir a unicidade global do nome por `UNIQUE (ID_CATEGORIA, NM_ASSUNTO)`. |
| `PERGUNTA` | Adicionar `ID_ASSUNTO`, obrigatório no estado final. Preservar inicialmente `ID_CATEGORIA` para compatibilidade. |
| `PERGUNTA_ASSUNTO` | Preservar durante a transição. Descontinuar somente após reconciliação e retirada dos consumidores. |
| `PERGUNTA_ALTERNATIVA`, `ALTERNATIVA` | Preservar o modelo atual e seus atributos. |
| `ALTERNATIVA_ASSUNTO` | Preservar até decidir o significado dos vínculos e seus consumidores. |
| `TAG`, `PERGUNTA_TAG`, `ALTERNATIVA_TAG` | Preservar nesta migração. |

**Proposta para a categoria da pergunta.** Enquanto `PERGUNTA.ID_CATEGORIA` existir, garantir que corresponda à categoria do assunto por uma FK composta de `PERGUNTA (ID_ASSUNTO, ID_CATEGORIA)` para uma chave única de `ASSUNTO (ID_ASSUNTO, ID_CATEGORIA)`. A FK direta de categoria da pergunta permanece inicialmente. No estado final dessa etapa, ambas as colunas da pergunta devem ser não nulas, pois uma FK composta com componente nulo não garante a correspondência completa. A chave única adicional em assunto serve como alvo da FK.

O modelo normalizado poderia remover a categoria da pergunta e obtê-la pelo assunto. Isso exige adaptar as consultas e consumidores existentes. A retirada fica para decisão posterior. Na transição, definir um único caminho de escrita para manter os dois campos consistentes e impedir que versões antigas gravem dados incompletos após a ativação das restrições.

Avaliar índices para FKs e consultas por categoria e assunto conforme o volume e os planos de execução. Confirmar nomes, tipos e índices existentes no ambiente antes de produzir DDL. A regra de comparação de nomes, incluindo caixa e acentos, deve ser definida antes de alterar a unicidade.

## 3. Dados existentes e decisões de tratamento

O DDL atual permite vários assuntos por pergunta, assuntos compartilhados entre categorias e assuntos sem perguntas. A categoria da pergunta é obrigatória. A categoria de um assunto pode ser inferida das perguntas somente quando há uma única categoria distinta. Essa inferência deve ser registrada no mapeamento aprovado.

| Situação | Tratamento proposto |
| --- | --- |
| Assunto usado em uma única categoria | Candidato a receber a categoria observada, após validação do mapeamento. |
| Assunto usado em várias categorias | Avaliar uma cópia por categoria, preservando o ID original em uma categoria definida e registrando os novos IDs. Reassociar perguntas conforme sua categoria. Não escolher a categoria original arbitrariamente. |
| Assunto sem perguntas | Classificação manual ou por fonte de domínio aprovada. Incluir os ligados apenas a alternativas e os sem vínculos. |
| Pergunta com vários assuntos | O responsável define o assunto único por pergunta ou aprova um mapeamento explícito. Preservar todos os vínculos originais no registro de migração. |
| Pergunta sem assunto | Classificar com aprovação. Bloquear a obrigatoriedade final enquanto houver pendências. |
| Colisão de nome na categoria de destino | Revisar se os registros representam o mesmo tópico. Qualquer fusão exige aprovação e rastreabilidade dos IDs e referências. |
| Alternativa ligada a assunto compartilhado | Verificar seu uso em perguntas de diferentes categorias. Definir se a classificação é global ou contextual antes de redistribuir vínculos. |

Não descartar vínculos excedentes, fundir registros ou criar uma categoria genérica automaticamente. Registrar correspondências de IDs antigos e novos, origem, justificativa e aprovação. Preservar também as associações não escolhidas para auditoria e recuperação conforme o plano aprovado.

## 4. Diagnóstico proposto

As consultas abaixo são exemplos de leitura agregada. **Não foram executadas.** Definir ambiente, acesso autorizado somente leitura, janela e limites de carga antes da execução. Confirmar o schema real e a versão do Oracle. Não compartilhar credenciais nem dados pessoais.

Assuntos utilizados em mais de uma categoria:

```sql
SELECT COUNT(*) AS total
FROM (
  SELECT pa.id_assunto
  FROM devquiz.pergunta_assunto pa
  JOIN devquiz.pergunta p ON p.id_pergunta = pa.id_pergunta
  GROUP BY pa.id_assunto
  HAVING COUNT(DISTINCT p.id_categoria) > 1
);
```

Perguntas com múltiplos assuntos e perguntas sem assunto:

```sql
SELECT COUNT(*) AS total
FROM (
  SELECT id_pergunta FROM devquiz.pergunta_assunto
  GROUP BY id_pergunta HAVING COUNT(*) > 1
);

SELECT COUNT(*) AS total
FROM devquiz.pergunta p
WHERE NOT EXISTS (
  SELECT 1 FROM devquiz.pergunta_assunto pa
  WHERE pa.id_pergunta = p.id_pergunta
);
```

Assuntos sem perguntas, incluindo os utilizados apenas por alternativas:

```sql
SELECT COUNT(*) AS sem_perguntas
FROM devquiz.assunto a
WHERE NOT EXISTS (
  SELECT 1 FROM devquiz.pergunta_assunto pa
  WHERE pa.id_assunto = a.id_assunto
);

SELECT COUNT(*) AS apenas_alternativas
FROM devquiz.assunto a
WHERE EXISTS (
  SELECT 1 FROM devquiz.alternativa_assunto aa
  WHERE aa.id_assunto = a.id_assunto
)
AND NOT EXISTS (
  SELECT 1 FROM devquiz.pergunta_assunto pa
  WHERE pa.id_assunto = a.id_assunto
);
```

Alternativas reutilizadas em perguntas de categorias diferentes:

```sql
SELECT COUNT(*) AS total
FROM (
  SELECT pa.id_alternativa
  FROM devquiz.pergunta_alternativa pa
  JOIN devquiz.pergunta p ON p.id_pergunta = pa.id_pergunta
  GROUP BY pa.id_alternativa
  HAVING COUNT(DISTINCT p.id_categoria) > 1
);
```

Complementar com contagens por tabela, vínculos de tags e alternativas, status das constraints e índices, objetos dependentes e versões dos consumidores. A análise de colisões na categoria de destino depende do mapeamento e da regra de comparação aprovados. Para resolver casos individuais, definir acesso e procedimento próprios, mantendo os resultados fora do chat quando contiverem dados sensíveis.

## 5. Impacto na API principal

- `Assunto.java` passa a mapear uma categoria obrigatória com `@ManyToOne` no estado final.
- `Pergunta.java` mapeia um assunto com `@ManyToOne`. A tabela `PERGUNTA_ASSUNTO` permanece no banco durante a transição, sem sincronização com novas perguntas.
- `PerguntaRepository.findIdsElegiveis` já filtra por `pa.pergunta.categoria.id`. A manutenção da coluna permite preservar essa consulta na transição. Se a coluna for removida futuramente, migrar o filtro para o caminho pelo assunto.
- `AssuntoRepository` poderá oferecer filtros por categoria e atividade. Expor assuntos em `CatalogoService` e `CatalogoController` somente se o contrato da API for aprovado.
- A validação do modo tradicional e a seleção de perguntas podem continuar recebendo categoria. Introduzir filtro por assunto no jogo depende de requisito próprio.
- Revisar serviços, importações, cargas de exemplo e testes que criem perguntas ou vínculos. Verificar a persistência da categoria e do assunto de forma atômica. Preservar partidas, respostas e snapshots históricos.
- Não alterar o mapeamento nem os dados de `PERGUNTA_ALTERNATIVA` ou `ALTERNATIVA_ASSUNTO` nesta etapa. Validar que seus vínculos e atributos permanecem iguais após a migração de assuntos.
- A configuração atual usa `ddl-auto: none`. As mudanças no schema exigem processo explícito de migração.

## 6. Sequência de migração proposta

1. **Descoberta autorizada.** Confirmar ambiente, versão, schema, volume, consumidores e resultados dos diagnósticos. Produzir o mapa de dados e resolver ambiguidades.
2. **Aprovação.** Consolidar a SPEC e ADRs, incluindo tratamento de alternativas, nomes e categoria redundante. Aprovar critérios, janela, backup, recuperação e plano técnico antes de implementar scripts.
3. **Ensaio em cópia.** Restaurar uma cópia representativa e testar a expansão com colunas inicialmente opcionais, preenchimento pelo mapa aprovado e validação dos dados. Preservar estruturas antigas.
4. **Compatibilidade.** Preparar a versão da API que lê e grava a nova hierarquia. Definir a estratégia de convivência, inclusive escritas concorrentes, ou suspender escritas na janela. Testar o caminho de leitura e escrita de cada versão suportada.
5. **Consolidação.** Após reconciliação, validar FKs, unicidade e obrigatoriedade. Ativar as restrições finais somente quando os consumidores forem compatíveis. Avaliar bloqueios e duração no ensaio.
6. **Retirada posterior.** Descontinuar `PERGUNTA_ASSUNTO` e a unicidade global antiga apenas após verificar dependências e aprovar a retirada. Manter `ALTERNATIVA_ASSUNTO` e tags até decisão específica.
7. **Ambiente principal.** Executar apenas com autorização específica, backup recuperável verificado, janela definida e critérios de interrupção. Monitorar a aplicação e reconciliar os resultados.

O Oracle realiza commits implícitos associados a DDL. Um `ROLLBACK` comum não desfaz a evolução estrutural. O plano deve definir pontos de parada, cópia dos vínculos originais, restauração testada, procedimento de retorno da API e tratamento das escritas ocorridas após o backup. Se houver falha, interromper a sequência e aplicar a recuperação aprovada. [Referência Oracle](https://docs.oracle.com/en/database/oracle/oracle-database/19/sqlrf/Types-of-SQL-Statements.html).

## 7. Critérios de aceite propostos

- Todo assunto possui uma categoria válida e todo registro de pergunta possui um assunto válido da mesma categoria.
- Nomes de assuntos respeitam a unicidade aprovada dentro de cada categoria.
- Todas as ambiguidades têm resolução aprovada. Contagens e vínculos são reconciliados com o mapa de migração, incluindo cópias e vínculos originais preservados para auditoria.
- Alternativas, atributos de correção e vínculos preservados são conferidos. Nenhuma alteração em tags ocorre nesta etapa.
- Testes da API cobrem geração de partidas por categoria e dificuldade, respostas, pontuação, histórico e catálogo. Contratos existentes permanecem compatíveis ou têm evolução aprovada.
- A recuperação foi ensaiada em cópia. O MCP mantém acesso somente leitura e menor privilégio.

## 8. Registro de decisões e execução

1. A manutenção de `PERGUNTA.ID_CATEGORIA` com FK composta foi aprovada. Sua retirada futura depende de revisão própria.
2. `ALTERNATIVA_ASSUNTO` foi preservada. A regra de comparação de nomes segue a configuração do Oracle.
3. O diagnóstico local foi autorizado e concluído.
4. O mapa de classificação das 12 perguntas foi aprovado.
5. A migração foi ensaiada e aplicada no Oracle local. Consultar o [relatório](RELATORIO_MIGRACAO_ASSUNTOS_V4_2026-12-23.md) e o [relatório de retirada](RELATORIO_RETIRADA_LEGADO_TAGS_V5_2026-12-23.md).

A aprovação permite preparar os scripts e ajustes da API. A execução no Oracle exige autorização específica.

## 9. Plano técnico aprovado

Consultar [plano técnico](PLANO_TECNICO_MIGRACAO_ASSUNTOS_v0.1.md) para modelo, sequência, recuperação e critérios. A aprovação permite preparar scripts e ajustes da API. O ensaio e a execução no ambiente principal devem seguir as autorizações específicas e os procedimentos documentados.
