-- Executar somente apos backup recuperavel, ensaio e verificacao de dependencias.
-- A retirada e definitiva. Nao usar CASCADE CONSTRAINTS.
WHENEVER SQLERROR EXIT FAILURE ROLLBACK
WHENEVER OSERROR EXIT FAILURE ROLLBACK
SET DEFINE OFF
SET SERVEROUTPUT ON

DECLARE
    n NUMBER;
BEGIN
    IF SYS_CONTEXT('USERENV','SESSION_USER') <> 'DEVQUIZ' THEN
        RAISE_APPLICATION_ERROR(-20030, 'Conectar como DEVQUIZ');
    END IF;
    SELECT COUNT(*) INTO n FROM user_tables WHERE table_name IN
      ('PERGUNTA_ASSUNTO','TAG','PERGUNTA_TAG','ALTERNATIVA_TAG');
    IF n <> 4 THEN RAISE_APPLICATION_ERROR(-20031, 'Estrutura inesperada'); END IF;
    SELECT COUNT(*) INTO n FROM pergunta_assunto;
    IF n <> 86 THEN RAISE_APPLICATION_ERROR(-20032, 'Legado alterado'); END IF;
    SELECT COUNT(*) INTO n FROM tag;
    IF n <> 33 THEN RAISE_APPLICATION_ERROR(-20033, 'Tags alteradas'); END IF;
    SELECT COUNT(*) INTO n FROM pergunta_tag;
    IF n <> 75 THEN RAISE_APPLICATION_ERROR(-20034, 'Vinculos de pergunta alterados'); END IF;
    SELECT COUNT(*) INTO n FROM alternativa_tag;
    IF n <> 300 THEN RAISE_APPLICATION_ERROR(-20035, 'Vinculos de alternativa alterados'); END IF;
    SELECT COUNT(*) INTO n FROM pergunta p LEFT JOIN assunto a ON a.id_assunto=p.id_assunto
      WHERE a.id_assunto IS NULL OR a.id_categoria<>p.id_categoria;
    IF n <> 0 THEN RAISE_APPLICATION_ERROR(-20036, 'Hierarquia inconsistente'); END IF;
END;
/

DROP TABLE pergunta_assunto PURGE;
DROP TABLE pergunta_tag PURGE;
DROP TABLE alternativa_tag PURGE;
DROP TABLE tag PURGE;

DECLARE
    n NUMBER;
BEGIN
    SELECT COUNT(*) INTO n FROM user_tables WHERE table_name IN
      ('PERGUNTA_ASSUNTO','TAG','PERGUNTA_TAG','ALTERNATIVA_TAG');
    IF n <> 0 THEN RAISE_APPLICATION_ERROR(-20037, 'Retirada incompleta'); END IF;
    DBMS_OUTPUT.PUT_LINE('Retirada concluida.');
END;
/
EXIT SUCCESS ROLLBACK
