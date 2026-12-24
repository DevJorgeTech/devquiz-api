-- Executar como DEVQUIZ apos backup, ensaio e suspensao de escritores.
WHENEVER SQLERROR EXIT FAILURE ROLLBACK
WHENEVER OSERROR EXIT FAILURE ROLLBACK
SET DEFINE OFF
SET SERVEROUTPUT ON

DECLARE
    n NUMBER;
BEGIN
    IF SYS_CONTEXT('USERENV','SESSION_USER') <> 'DEVQUIZ' THEN
        RAISE_APPLICATION_ERROR(-20040, 'Conectar como DEVQUIZ');
    END IF;
    SELECT COUNT(*) INTO n FROM user_tab_columns WHERE table_name='PERGUNTA'
      AND column_name='ID_CATEGORIA' AND nullable='N';
    IF n <> 1 THEN RAISE_APPLICATION_ERROR(-20041, 'Coluna de origem inesperada'); END IF;
    SELECT COUNT(*) INTO n FROM pergunta p LEFT JOIN assunto a ON a.id_assunto=p.id_assunto
      WHERE a.id_assunto IS NULL OR a.id_categoria<>p.id_categoria;
    IF n <> 0 THEN RAISE_APPLICATION_ERROR(-20042, 'Hierarquia inconsistente'); END IF;
    SELECT COUNT(*) INTO n FROM user_tables WHERE table_name IN
      ('DQ4_PAS','DQ4_PA','DQ4_AA','DQ4_PT','DQ4_AT','DQ4_P','DQ4_A','DQ4_MAP');
    IF n <> 8 THEN RAISE_APPLICATION_ERROR(-20043, 'Auditoria inesperada'); END IF;
END;
/

ALTER TABLE pergunta ADD CONSTRAINT FK_PERGUNTA_ASSUNTO
    FOREIGN KEY (id_assunto) REFERENCES assunto (id_assunto);
ALTER TABLE pergunta DROP CONSTRAINT FK_PERGUNTA_ASSUNTO_CAT;
ALTER TABLE pergunta DROP CONSTRAINT FK_PERGUNTA_CATEGORIA;
DROP INDEX IX_PERGUNTA_ASSUNTO_CAT;
DROP INDEX IX_PERGUNTA_CATEGORIA;
CREATE INDEX IX_PERGUNTA_ASSUNTO ON pergunta (id_assunto);
ALTER TABLE pergunta DROP COLUMN id_categoria;
ALTER TABLE assunto DROP CONSTRAINT UK_ASSUNTO_ID_CAT DROP INDEX;

-- Copias temporarias da migracao anterior. Backups externos sao mantidos.
DROP TABLE DQ4_PAS PURGE;
DROP TABLE DQ4_PA PURGE;
DROP TABLE DQ4_AA PURGE;
DROP TABLE DQ4_PT PURGE;
DROP TABLE DQ4_AT PURGE;
DROP TABLE DQ4_P PURGE;
DROP TABLE DQ4_A PURGE;
DROP TABLE DQ4_MAP PURGE;

DECLARE
    n NUMBER;
BEGIN
    SELECT COUNT(*) INTO n FROM user_tab_columns WHERE table_name='PERGUNTA' AND column_name='ID_CATEGORIA';
    IF n <> 0 THEN RAISE_APPLICATION_ERROR(-20044, 'Coluna ainda presente'); END IF;
    SELECT COUNT(*) INTO n FROM user_constraints WHERE constraint_name='FK_PERGUNTA_ASSUNTO'
      AND status='ENABLED' AND validated='VALIDATED';
    IF n <> 1 THEN RAISE_APPLICATION_ERROR(-20045, 'FK nao validada'); END IF;
    SELECT COUNT(*) INTO n FROM user_tables WHERE table_name LIKE 'DQ4\_%' ESCAPE '\';
    IF n <> 0 THEN RAISE_APPLICATION_ERROR(-20046, 'Auditoria temporaria ainda presente'); END IF;
    DBMS_OUTPUT.PUT_LINE('Normalizacao concluida.');
END;
/
EXIT SUCCESS ROLLBACK
