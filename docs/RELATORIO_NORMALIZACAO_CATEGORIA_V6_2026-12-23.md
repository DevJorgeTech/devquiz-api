# Normalização da categoria — V6

**Resultado:** aplicada e validada no Oracle original local.

- `PERGUNTA.ID_CATEGORIA` foi removida.
- `PERGUNTA.ID_ASSUNTO` permanece obrigatório, com FK validada para `ASSUNTO`.
- `ASSUNTO.ID_CATEGORIA` permanece como origem da categoria.
- As oito tabelas temporárias `DQ4_*` foram retiradas.
- As 74 perguntas possuem assunto válido. Os 671 vínculos de perguntas com alternativas e os 144 vínculos de alternativas com assuntos foram preservados.

## Validação

O backup foi restaurado em schema temporário. A migração, a geração de partida, a resposta, a finalização e a consulta de desempenho passaram na cópia. Os 144 testes Maven passaram. No original, a API respondeu às consultas de catálogo e desempenho.

## Recuperação

O backup final `DQ6_FINAL_MY0JWFIE.dmp` permanece em `DATA_PUMP_DIR`. O ensaio utilizou `DQ6_MY0JSNSO.dmp`. A conta original foi desbloqueada e o schema temporário removido.

## Referências

- [Especificação V6](SPEC_NORMALIZACAO_CATEGORIA_V6.md)
- [Script de normalização](db/migracao/normalizacao_v6/06_normalizar_categoria.sql)
- [DDL inicial V6](db/01_devquiz_ddl_inicial_v6.sql)
