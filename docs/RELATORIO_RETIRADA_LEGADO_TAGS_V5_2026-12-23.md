# Retirada do legado e das tags — V5

**Resultado:** concluída e validada no Oracle local.

## Objetos retirados

- `PERGUNTA_ASSUNTO`
- `PERGUNTA_TAG`
- `ALTERNATIVA_TAG`
- `TAG`

Os mapeamentos de tags foram retirados da API. As etiquetas OpenAPI continuam organizando os endpoints.

## Validação

- Backup exportado e restaurado em schema temporário para ensaio.
- Retirada e fluxo de partida, resposta, finalização e consulta testados na cópia.
- 144 testes Maven passaram.
- No original, as quatro tabelas foram removidas. As 74 perguntas mantêm hierarquia consistente.
- Os 671 vínculos de perguntas com alternativas, os 144 vínculos de alternativas com assuntos e as oito tabelas de auditoria foram preservados.
- A API atualizada iniciou e respondeu às consultas no original. A conta foi desbloqueada e o schema temporário removido.

## Recuperação

O backup `DQ5_FINAL_MY0JIFJ7.dmp` foi exportado antes da retirada e permanece em `DATA_PUMP_DIR`, junto ao log de exportação. O ensaio usou o backup anterior `DQ5_MY0JEDNL.dmp`. A recuperação dos objetos retirados exige restauração a partir de backup.

## Referências

- [Especificação aprovada](SPEC_LIMPEZA_LEGADO_TAGS_v1.0.md)
- [Script de retirada](db/migracao/assuntos_v5/05_retirar_legado_tags.sql)
- [DDL para instalação nova](db/01_devquiz_ddl_inicial_v5.sql)
