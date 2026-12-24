# Relatório da migração de assuntos V4 — 23/12/2026

**Resultado:** migração aplicada e validada no Oracle local 21c XE.

## Execução

- Exportado o schema DEVQUIZ e restaurado em um schema temporário isolado.
- Executados os quatro scripts de migração na cópia. A API empacotada passou pelos testes de catálogo, geração de partida, resposta, finalização e consulta de histórico na cópia.
- Suspensas as conexões do schema original. Uma sessão ociosa do SQL Developer foi desconectada durante a janela.
- Gerado backup atualizado, conferida a correspondência dos dados com a cópia ensaiada e executados os quatro scripts no original.
- A validação final passou, a conta DEVQUIZ foi desbloqueada e o schema temporário foi removido.

## Resultado no original

| Verificação | Resultado |
| --- | ---: |
| Assuntos | 15 |
| Perguntas | 74 |
| Vínculos legados preservados em PERGUNTA_ASSUNTO | 86 |
| Perguntas com hierarquia inconsistente | 0 |
| Novas constraints verificadas como habilitadas e validadas | 4 |

As comparações da etapa 04 confirmaram a preservação dos vínculos e atributos de alternativas e tags. A API atualizada iniciou e respondeu às consultas de categorias e níveis no original. Os testes que escrevem partidas e respostas foram realizados somente na cópia.

## Backups

Os arquivos Data Pump foram mantidos no diretório Oracle `DATA_PUMP_DIR`.

- `DQ4_MY0IUPJB.dmp` — backup restaurado para o ensaio.
- `DQ4_FINAL_MY0J1FY0.dmp` — backup atualizado antes da alteração do original.

Os logs de exportação e restauração permanecem no mesmo diretório. O backup final foi exportado com SCN consistente. A restauração ensaiada foi a do primeiro backup.

## Continuidade

O código da API no workspace e o pacote em `target/` contêm o novo mapeamento. Reinicie a API com esta versão. O teste de inicialização foi encerrado após a verificação.

`PERGUNTA_ASSUNTO` permanece como registro da transição e não recebe novas associações. Atualizar os consumidores, incluindo o MCP, para ler `PERGUNTA.ID_ASSUNTO` e `ASSUNTO.ID_CATEGORIA` antes de utilizá-los com novos dados. A retirada física da tabela legada continua pendente de aprovação própria.
