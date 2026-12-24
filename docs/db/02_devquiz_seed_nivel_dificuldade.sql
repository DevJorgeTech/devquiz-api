-- ============================================================================
-- DEVQUIZ - CARGA INICIAL DE NIVEL_DIFICULDADE
-- Necessaria antes do cadastro de perguntas (PERGUNTA.ID_NIVEL_DIFICULDADE e FK obrigatoria).
--
-- As descricoes resumem os criterios de cada nivel quando usado como nivel de PARTIDA; os
-- criterios efetivos estao em NivelDificuldadeTipo (parametros iniciais do MVP).
--
-- Pontuacao definida na SPEC: Facil = 10, Medio = 20, Dificil = 30.
-- Os pontos sao concedidos ao acerto, conforme o nivel geral da PERGUNTA (nao o das alternativas).
-- Os nomes sao gravados com acentuacao; no Java sao representados por NivelDificuldadeTipo.
--
-- Este arquivo contem caracteres acentuados: salve e execute em UTF-8
-- (o database Oracle deve usar charset AL32UTF8 ou equivalente).
-- ============================================================================

INSERT INTO NIVEL_DIFICULDADE (NM_NIVEL, NR_PONTOS_ACERTO, DS_NIVEL)
VALUES ('Fácil', 10, 'Partida Fácil: perguntas Fáceis; distratores com dificuldade 0-40 e compatibilidade 50-75');

INSERT INTO NIVEL_DIFICULDADE (NM_NIVEL, NR_PONTOS_ACERTO, DS_NIVEL)
VALUES ('Médio', 20, 'Partida Média: perguntas Médias; distratores com dificuldade 30-75 e compatibilidade 75-90');

INSERT INTO NIVEL_DIFICULDADE (NM_NIVEL, NR_PONTOS_ACERTO, DS_NIVEL)
VALUES ('Difícil', 30, 'Partida Difícil: 40% Médias e 60% Difíceis; distratores com dificuldade 60-100 e compatibilidade 85-100');

COMMIT;

-- Se o seed anterior ja foi executado, basta atualizar as descricoes:
-- UPDATE NIVEL_DIFICULDADE SET DS_NIVEL = 'Partida Fácil: perguntas Fáceis; distratores com dificuldade 0-40 e compatibilidade 50-75' WHERE NM_NIVEL = 'Fácil';
-- UPDATE NIVEL_DIFICULDADE SET DS_NIVEL = 'Partida Média: perguntas Médias; distratores com dificuldade 30-75 e compatibilidade 75-90' WHERE NM_NIVEL = 'Médio';
-- UPDATE NIVEL_DIFICULDADE SET DS_NIVEL = 'Partida Difícil: 40% Médias e 60% Difíceis; distratores com dificuldade 60-100 e compatibilidade 85-100' WHERE NM_NIVEL = 'Difícil';
-- COMMIT;
