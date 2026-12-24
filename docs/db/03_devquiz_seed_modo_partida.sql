-- SEQUENCIA ATUAL (instalacao nova):
-- 01_devquiz_ddl_inicial_v3.sql -> 02_devquiz_seed_nivel_dificuldade.sql ->
-- 03_devquiz_seed_modo_partida.sql (este arquivo) -> 04_dev_dados_exemplo.sql.
-- ============================================================================
-- DEVQUIZ - CARGA INICIAL DE MODO_PARTIDA
-- Necessaria antes da criacao de qualquer partida (PARTIDA.ID_MODO_PARTIDA e FK
-- obrigatoria). Execute depois de 01_devquiz_ddl_inicial_v3.sql.
--
-- Em bancos migrados de V2 para V3 este registro ja e criado por
-- migracao/migracao_v2_para_v3.sql; NAO execute este arquivo nesse caso.
--
-- CD_MODO e o codigo estavel usado pela aplicacao e pela API (igual ao enum ModoJogo).
-- Somente modos ja implementados na aplicacao devem ser cadastrados: a linha de um
-- modo sem estrategia de geracao nao e oferecida pelo catalogo (GET /api/modos-jogo).
--
-- Este arquivo contem caracteres acentuados: salve e execute em UTF-8.
-- ============================================================================

INSERT INTO MODO_PARTIDA (CD_MODO, NM_MODO, DS_MODO)
VALUES ('TRADICIONAL', 'Tradicional',
        'Partida com uma única categoria e perguntas escolhidas conforme o nível da partida');

COMMIT;
