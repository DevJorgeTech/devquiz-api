-- Executar apos 02. Escritores continuam suspensos.
WHENEVER SQLERROR EXIT SQL.SQLCODE ROLLBACK
WHENEVER OSERROR EXIT FAILURE ROLLBACK
SET DEFINE OFF

DECLARE
    n NUMBER;
BEGIN
    IF SYS_CONTEXT('USERENV','SESSION_USER') <> 'DEVQUIZ' THEN
        RAISE_APPLICATION_ERROR(-20002, 'Conectar como DEVQUIZ');
    END IF;
    SELECT COUNT(*) INTO n FROM assunto a LEFT JOIN categoria c ON c.id_categoria=a.id_categoria
      WHERE c.id_categoria IS NULL;
    IF n <> 0 THEN RAISE_APPLICATION_ERROR(-20011, 'Categoria invalida'); END IF;
    SELECT COUNT(*) INTO n FROM pergunta p LEFT JOIN assunto a ON a.id_assunto=p.id_assunto
      WHERE a.id_assunto IS NULL OR a.id_categoria <> p.id_categoria;
    IF n <> 0 THEN RAISE_APPLICATION_ERROR(-20012, 'Hierarquia invalida'); END IF;
    SELECT COUNT(*) INTO n FROM (
      SELECT id_categoria,nm_assunto FROM assunto GROUP BY id_categoria,nm_assunto HAVING COUNT(*)>1);
    IF n <> 0 THEN RAISE_APPLICATION_ERROR(-20013, 'Nomes duplicados na categoria'); END IF;
END;
/

ALTER TABLE assunto MODIFY (id_categoria NOT NULL);
ALTER TABLE pergunta MODIFY (id_assunto NOT NULL);
ALTER TABLE assunto ADD CONSTRAINT FK_ASSUNTO_CATEGORIA
    FOREIGN KEY (id_categoria) REFERENCES categoria (id_categoria);
ALTER TABLE assunto ADD CONSTRAINT UK_ASSUNTO_ID_CAT UNIQUE (id_assunto,id_categoria);
ALTER TABLE pergunta ADD CONSTRAINT FK_PERGUNTA_ASSUNTO_CAT
    FOREIGN KEY (id_assunto,id_categoria) REFERENCES assunto (id_assunto,id_categoria);
ALTER TABLE assunto ADD CONSTRAINT UK_ASSUNTO_CAT_NOME UNIQUE (id_categoria,nm_assunto);
ALTER TABLE assunto DROP CONSTRAINT UK_ASSUNTO_NOME DROP INDEX;
CREATE INDEX IX_PERGUNTA_ASSUNTO_CAT ON pergunta (id_assunto,id_categoria);
PROMPT Restricoes concluidas. Executar a validacao 04.
EXIT SUCCESS ROLLBACK
