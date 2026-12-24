# Especificação de retirada do legado e de tags

**Status:** escopo aprovado pelo responsável na conversa. Execução sujeita a backup, ensaio e validação conforme o plano de migração V4.

## Escopo aprovado

- Retirar fisicamente `PERGUNTA_ASSUNTO`, preservada até aqui como registro da transição.
- Retirar `PERGUNTA_TAG`, `ALTERNATIVA_TAG` e `TAG` e seus índices e constraints próprios.
- Preservar `ALTERNATIVA_ASSUNTO`, `PERGUNTA_ALTERNATIVA`, a hierarquia atual e as tabelas `DQ4_*` de auditoria.
- Preservar backups anteriores e gerar backup atualizado antes da retirada.

## API e requisitos

A API deixa de mapear a entidade de domínio Tag e seus relacionamentos. As etiquetas da documentação OpenAPI permanecem disponíveis para organizar os endpoints.

Esta especificação substitui, na SPEC-001 v1.6, as partes de RF018, RF019, RF021, RN010, RN012, RN015 e ARQ002 que dependem de tags. As regras de classificação e busca por assunto permanecem. As referências a tags nos exemplos e nas propostas futuras ficam históricas até revisão própria.

## Aceite

1. Validar dependências e confirmar que os quatro objetos podem ser retirados sem afetar outros consumidores.
2. Restaurar um backup em cópia isolada e ensaiar a retirada e a API.
3. Aplicar a retirada no original com escritores suspensos e backup atualizado recuperável.
4. Verificar ausência das quatro tabelas, integridade da hierarquia, preservação de alternativas e auditoria, e funcionamento da API.

DDL Oracle possui commits implícitos. Em caso de falha, suspender a sequência e seguir a recuperação ensaiada. A retirada não autoriza excluir tabelas adicionais.
