-- ============================================================================
-- DEVQUIZ - DADOS DE EXEMPLO (SOMENTE DESENVOLVIMENTO)
-- Permite testar o fluxo do jogador sem backoffice. Execute depois de 01_devquiz_ddl_inicial_v6.sql, 02_devquiz_seed_nivel_dificuldade.sql e 03_devquiz_seed_modo_partida.sql, em UTF-8.
-- NAO execute em producao: o hash de senha abaixo e ficticio.
--
-- Cria 1 pergunta Facil, 1 Media e 1 Dificil. Cada uma tem distratores dentro das faixas
-- das partidas em que pode aparecer (a partida exige 4 distratores validos por pergunta):
--   Partida Facil   -> pergunta Facil
--   Partida Media   -> pergunta Media
--   Partida Dificil -> perguntas Media e Dificil (40/60). Com este exemplo use
--                      quantidadePerguntas = 2 (1 Media + 1 Dificil) ou 1 (so Dificil).
-- Para partidas maiores, cadastre mais perguntas.
-- ============================================================================
DECLARE
    v_usuario   NUMBER;
    v_categoria NUMBER;
    v_assunto   NUMBER;
    v_pergunta  NUMBER;

    PROCEDURE criar_pergunta(p_nivel VARCHAR2, p_enunciado VARCHAR2) IS
        v_nivel NUMBER;
    BEGIN
        SELECT ID_NIVEL_DIFICULDADE INTO v_nivel FROM NIVEL_DIFICULDADE WHERE NM_NIVEL = p_nivel;
        INSERT INTO PERGUNTA (ID_ASSUNTO, ID_NIVEL_DIFICULDADE, DS_PERGUNTA)
        VALUES (v_assunto, v_nivel, p_enunciado)
        RETURNING ID_PERGUNTA INTO v_pergunta;
    END;

    PROCEDURE add_alternativa(p_texto VARCHAR2, p_correta NUMBER, p_comp NUMBER, p_dif NUMBER) IS
        v_alt NUMBER;
    BEGIN
        INSERT INTO ALTERNATIVA (DS_ALTERNATIVA) VALUES (p_texto)
            RETURNING ID_ALTERNATIVA INTO v_alt;
        INSERT INTO PERGUNTA_ALTERNATIVA
            (ID_PERGUNTA, ID_ALTERNATIVA, FL_CORRETA, NR_COMPATIBILIDADE, NR_DIFICULDADE)
        VALUES (v_pergunta, v_alt, p_correta, p_comp, p_dif);
    END;
BEGIN
    INSERT INTO USUARIO (NM_USUARIO, DS_EMAIL, DS_SENHA_HASH)
    VALUES ('Jogador Exemplo', 'jogador.exemplo@devquiz.local', 'HASH_FICTICIO_NAO_USAR')
    RETURNING ID_USUARIO INTO v_usuario;

    INSERT INTO CATEGORIA (NM_CATEGORIA, DS_CATEGORIA, CD_ICONE)
    VALUES ('Java', 'Linguagem Java e seus recursos', 'simple-icons:java')
    RETURNING ID_CATEGORIA INTO v_categoria;

    INSERT INTO ASSUNTO (ID_CATEGORIA, NM_ASSUNTO) VALUES (v_categoria, 'Fundamentos de Java')
    RETURNING ID_ASSUNTO INTO v_assunto;

    -- ---------------------------------------------------------------- FACIL
    -- distratores validos: compatibilidade 50-75 e dificuldade 0-40
    criar_pergunta('Fácil', 'Qual palavra-chave declara uma constante em Java?');
    add_alternativa('final', 1, 100, 0);
    add_alternativa('const', 0, 70, 20);
    add_alternativa('static', 0, 60, 10);
    add_alternativa('readonly', 0, 65, 30);
    add_alternativa('immutable', 0, 55, 35);
    add_alternativa('constant', 0, 52, 15);
    add_alternativa('A linguagem Java não possui constantes.', 0, 20, 90);   -- fora das faixas

    -- ---------------------------------------------------------------- MEDIO
    -- partida Media   (compat. 75-90, dif. 30-75): 7 distratores validos
    -- partida Dificil (compat. 85-100, dif. 60-100): 5 distratores validos
    criar_pergunta('Médio', 'Qual afirmação descreve corretamente um record em Java?');
    add_alternativa('Records são classes concisas para transportar dados imutáveis, com acessores, equals, hashCode e toString gerados.', 1, 95, 30);
    add_alternativa('Um record declara seus componentes no cabeçalho e o compilador gera os métodos acessores.', 1, 90, 40);
    add_alternativa('Records são mutáveis e geram um setter para cada componente.', 0, 78, 35);                         -- Media
    add_alternativa('Records podem estender qualquer classe concreta.', 0, 82, 50);                                      -- Media
    add_alternativa('Records não podem implementar interfaces.', 0, 80, 45);                                             -- Media
    add_alternativa('Records permitem declarar campos de instância adicionais além dos componentes.', 0, 88, 65);        -- Media e Dificil
    add_alternativa('Records não podem declarar métodos próprios.', 0, 86, 70);                                          -- Media e Dificil
    add_alternativa('Records têm equals baseado na identidade do objeto, como classes comuns.', 0, 90, 62);              -- Media e Dificil
    add_alternativa('O construtor canônico de um record não pode ser personalizado.', 0, 87, 72);                        -- Media e Dificil
    add_alternativa('Records são serializados automaticamente em JSON pela JVM.', 0, 92, 80);                            -- so Dificil
    add_alternativa('Records só funcionam em aplicações Spring Boot.', 0, 20, 10);                                       -- fora das faixas

    -- -------------------------------------------------------------- DIFICIL
    -- distratores validos: compatibilidade 85-100 e dificuldade 60-100
    criar_pergunta('Difícil', 'O que garante o modificador volatile em um campo Java?');
    add_alternativa('Visibilidade das escritas entre threads e ordenação (happens-before) nas leituras e escritas do campo.', 1, 100, 55);
    add_alternativa('Que a escrita do campo é visível para outras threads, sem garantir atomicidade de operações compostas como i++.', 1, 95, 70);
    add_alternativa('Exclusão mútua no acesso ao campo, equivalente a um bloco synchronized.', 0, 92, 75);
    add_alternativa('Atomicidade de operações compostas como incremento sobre o campo.', 0, 96, 80);
    add_alternativa('Que o campo nunca será movido para registradores, mas sem relação com ordenação de memória.', 0, 88, 85);
    add_alternativa('Que o campo é inicializado de forma preguiçosa e thread-safe pela JVM.', 0, 90, 65);
    add_alternativa('Que o campo não pode ser serializado.', 0, 40, 20);   -- fora das faixas

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('USUARIO=' || v_usuario || ' CATEGORIA=' || v_categoria);
END;
/
