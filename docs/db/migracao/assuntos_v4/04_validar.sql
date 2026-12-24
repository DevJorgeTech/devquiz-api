-- Validacao apos 03, ainda com escritores suspensos. Nao altera dados.
WHENEVER SQLERROR EXIT SQL.SQLCODE ROLLBACK
WHENEVER OSERROR EXIT FAILURE ROLLBACK
SET DEFINE OFF
SET SERVEROUTPUT ON

DECLARE
    n NUMBER;
    PROCEDURE comparar(nome VARCHAR2, atual VARCHAR2, copia VARCHAR2) IS
        diferencas NUMBER;
    BEGIN
        EXECUTE IMMEDIATE 'SELECT COUNT(*) FROM (' || atual || ' MINUS ' || copia || ')' INTO diferencas;
        IF diferencas <> 0 THEN RAISE_APPLICATION_ERROR(-20020, nome || ': registros novos ou alterados'); END IF;
        EXECUTE IMMEDIATE 'SELECT COUNT(*) FROM (' || copia || ' MINUS ' || atual || ')' INTO diferencas;
        IF diferencas <> 0 THEN RAISE_APPLICATION_ERROR(-20021, nome || ': registros removidos ou alterados'); END IF;
    END;
BEGIN
    IF SYS_CONTEXT('USERENV','SESSION_USER') <> 'DEVQUIZ' THEN
        RAISE_APPLICATION_ERROR(-20002, 'Conectar como DEVQUIZ');
    END IF;
    SELECT COUNT(*) INTO n FROM pergunta p JOIN assunto a ON a.id_assunto=p.id_assunto
      JOIN DQ4_MAP m ON m.id_pergunta=p.id_pergunta
      WHERE p.id_assunto=m.id_assunto AND p.id_categoria=m.id_categoria AND a.id_categoria=p.id_categoria;
    IF n <> 74 THEN RAISE_APPLICATION_ERROR(-20022, 'Mapa ou hierarquia divergente'); END IF;
    SELECT COUNT(*) INTO n FROM pergunta;
    IF n <> 74 THEN RAISE_APPLICATION_ERROR(-20023, 'Quantidade de perguntas divergente'); END IF;
    SELECT COUNT(*) INTO n FROM assunto a LEFT JOIN categoria c ON c.id_categoria=a.id_categoria
      WHERE c.id_categoria IS NULL;
    IF n <> 0 THEN RAISE_APPLICATION_ERROR(-20024, 'Assuntos sem categoria valida'); END IF;
    comparar('PERGUNTA_ASSUNTO', 'SELECT * FROM pergunta_assunto', 'SELECT * FROM DQ4_PAS');
    comparar('PERGUNTA_ALTERNATIVA', 'SELECT * FROM pergunta_alternativa', 'SELECT * FROM DQ4_PA');
    comparar('ALTERNATIVA_ASSUNTO', 'SELECT * FROM alternativa_assunto', 'SELECT * FROM DQ4_AA');
    comparar('PERGUNTA_TAG', 'SELECT * FROM pergunta_tag', 'SELECT * FROM DQ4_PT');
    comparar('ALTERNATIVA_TAG', 'SELECT * FROM alternativa_tag', 'SELECT * FROM DQ4_AT');
    comparar('CATEGORIAS DAS PERGUNTAS', 'SELECT id_pergunta,id_categoria FROM pergunta',
      'SELECT id_pergunta,id_categoria FROM DQ4_P');
    DBMS_OUTPUT.PUT_LINE('Hierarquia e vinculos preservados conforme o mapa.');
END;
/
EXIT SUCCESS ROLLBACK
