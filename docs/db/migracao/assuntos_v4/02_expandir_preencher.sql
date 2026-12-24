-- Executar apos 01, com todos os escritores suspensos.
WHENEVER SQLERROR EXIT SQL.SQLCODE ROLLBACK
WHENEVER OSERROR EXIT FAILURE ROLLBACK
SET DEFINE OFF

DECLARE
    n NUMBER;
BEGIN
    IF SYS_CONTEXT('USERENV','SESSION_USER') <> 'DEVQUIZ' THEN
        RAISE_APPLICATION_ERROR(-20002, 'Conectar como DEVQUIZ');
    END IF;
    SELECT COUNT(*) INTO n FROM (
      SELECT id_pergunta,id_assunto FROM pergunta_assunto MINUS
      SELECT id_pergunta,id_assunto FROM DQ4_PAS);
    IF n <> 0 THEN RAISE_APPLICATION_ERROR(-20005, 'Vinculos novos apos preparacao'); END IF;
    SELECT COUNT(*) INTO n FROM (
      SELECT id_pergunta,id_assunto FROM DQ4_PAS MINUS
      SELECT id_pergunta,id_assunto FROM pergunta_assunto);
    IF n <> 0 THEN RAISE_APPLICATION_ERROR(-20006, 'Vinculos removidos apos preparacao'); END IF;
    SELECT COUNT(*) INTO n FROM (
      SELECT id_pergunta,id_categoria FROM pergunta MINUS
      SELECT id_pergunta,id_categoria FROM DQ4_P);
    IF n <> 0 THEN RAISE_APPLICATION_ERROR(-20007, 'Perguntas alteradas apos preparacao'); END IF;
    SELECT COUNT(*) INTO n FROM DQ4_MAP;
    IF n <> 74 THEN RAISE_APPLICATION_ERROR(-20008, 'Mapa incompleto'); END IF;
END;
/

ALTER TABLE assunto ADD (id_categoria NUMBER);
ALTER TABLE pergunta ADD (id_assunto NUMBER);

UPDATE assunto a SET id_categoria = (
    SELECT MIN(p.id_categoria)
    FROM DQ4_PAS pa JOIN DQ4_P p ON p.id_pergunta=pa.id_pergunta
    WHERE pa.id_assunto=a.id_assunto
);

UPDATE pergunta p SET id_assunto = (
    SELECT m.id_assunto FROM DQ4_MAP m WHERE m.id_pergunta=p.id_pergunta
);

DECLARE
    n NUMBER;
BEGIN
    SELECT COUNT(*) INTO n FROM assunto WHERE id_categoria IS NULL;
    IF n <> 0 THEN RAISE_APPLICATION_ERROR(-20009, 'Assuntos sem categoria'); END IF;
    SELECT COUNT(*) INTO n FROM pergunta p LEFT JOIN assunto a ON a.id_assunto=p.id_assunto
      WHERE p.id_assunto IS NULL OR a.id_assunto IS NULL OR a.id_categoria <> p.id_categoria;
    IF n <> 0 THEN RAISE_APPLICATION_ERROR(-20010, 'Perguntas inconsistentes'); END IF;
END;
/
COMMIT;
PROMPT Preenchimento concluido. Executar a etapa 03 antes de reabrir escritas.
EXIT SUCCESS ROLLBACK
