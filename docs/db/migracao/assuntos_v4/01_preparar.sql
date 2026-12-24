-- Executar como DEVQUIZ, com escritores suspensos e backup externo validado.
-- Exclusivo para a base diagnosticada. DDL possui commits implicitos.
WHENEVER SQLERROR EXIT SQL.SQLCODE ROLLBACK
WHENEVER OSERROR EXIT FAILURE ROLLBACK
SET DEFINE OFF
SET SERVEROUTPUT ON

DECLARE
    n NUMBER;
    PROCEDURE exigir(valor NUMBER, esperado NUMBER, rotulo VARCHAR2) IS
    BEGIN
        IF valor <> esperado THEN
            RAISE_APPLICATION_ERROR(-20001, rotulo || ': encontrado ' || valor || ', esperado ' || esperado);
        END IF;
    END;
BEGIN
    IF SYS_CONTEXT('USERENV','SESSION_USER') <> 'DEVQUIZ' THEN
        RAISE_APPLICATION_ERROR(-20002, 'Conectar como DEVQUIZ');
    END IF;
    SELECT COUNT(*) INTO n FROM user_objects WHERE object_name LIKE 'DQ4\_%' ESCAPE '\';
    exigir(n, 0, 'Objetos DQ4 existentes');
    SELECT COUNT(*) INTO n FROM user_tab_columns WHERE
      (table_name = 'ASSUNTO' AND column_name = 'ID_CATEGORIA') OR
      (table_name = 'PERGUNTA' AND column_name = 'ID_ASSUNTO');
    exigir(n, 0, 'Colunas novas existentes');
    SELECT COUNT(*) INTO n FROM categoria; exigir(n, 2, 'Categorias');
    SELECT COUNT(*) INTO n FROM assunto; exigir(n, 15, 'Assuntos');
    SELECT COUNT(*) INTO n FROM pergunta; exigir(n, 74, 'Perguntas');
    SELECT COUNT(*) INTO n FROM pergunta_assunto; exigir(n, 86, 'Vinculos originais');
    SELECT COUNT(*) INTO n FROM (
      SELECT p.id_pergunta FROM pergunta p LEFT JOIN pergunta_assunto pa ON pa.id_pergunta=p.id_pergunta
      GROUP BY p.id_pergunta HAVING COUNT(pa.id_assunto) NOT IN (1,2));
    exigir(n, 0, 'Perguntas fora da cardinalidade observada');
    SELECT COUNT(*) INTO n FROM (
      SELECT a.id_assunto FROM assunto a LEFT JOIN pergunta_assunto pa ON pa.id_assunto=a.id_assunto
      LEFT JOIN pergunta p ON p.id_pergunta=pa.id_pergunta
      GROUP BY a.id_assunto HAVING COUNT(DISTINCT p.id_categoria) <> 1);
    exigir(n, 0, 'Assuntos sem categoria unica inferivel');
    SELECT COUNT(*) INTO n FROM user_tab_columns
      WHERE table_name='PERGUNTA' AND column_name='ID_CATEGORIA' AND nullable='N';
    exigir(n, 1, 'Categoria obrigatoria');
END;
/

-- Copias de auditoria dos vinculos. Nao substituem o backup completo.
CREATE TABLE DQ4_PAS AS SELECT * FROM pergunta_assunto;
CREATE TABLE DQ4_PA AS SELECT * FROM pergunta_alternativa;
CREATE TABLE DQ4_AA AS SELECT * FROM alternativa_assunto;
CREATE TABLE DQ4_PT AS SELECT * FROM pergunta_tag;
CREATE TABLE DQ4_AT AS SELECT * FROM alternativa_tag;
CREATE TABLE DQ4_P AS SELECT id_pergunta, id_categoria FROM pergunta;
CREATE TABLE DQ4_A AS SELECT id_assunto FROM assunto;

-- Para perguntas com dois vinculos, usar exclusivamente o mapa aprovado.
CREATE TABLE DQ4_MAP AS
SELECT p.id_pergunta, p.id_categoria,
       CASE WHEN COUNT(pa.id_assunto)=1 THEN MIN(pa.id_assunto)
            ELSE CASE p.id_pergunta
              WHEN 2 THEN 2 WHEN 3 THEN 2 WHEN 4 THEN 3 WHEN 9 THEN 4
              WHEN 11 THEN 7 WHEN 16 THEN 14 WHEN 17 THEN 12 WHEN 19 THEN 10
              WHEN 20 THEN 11 WHEN 22 THEN 12 WHEN 23 THEN 11 WHEN 24 THEN 11
            END END AS id_assunto
FROM pergunta p LEFT JOIN pergunta_assunto pa ON pa.id_pergunta=p.id_pergunta
GROUP BY p.id_pergunta, p.id_categoria;

DECLARE
    n NUMBER;
BEGIN
    SELECT COUNT(*) INTO n FROM DQ4_MAP m WHERE m.id_assunto IS NULL OR NOT EXISTS
      (SELECT 1 FROM DQ4_PAS pa WHERE pa.id_pergunta=m.id_pergunta AND pa.id_assunto=m.id_assunto);
    IF n <> 0 THEN RAISE_APPLICATION_ERROR(-20003, 'Mapa invalido ou dados divergentes'); END IF;
    SELECT COUNT(*) INTO n FROM DQ4_MAP;
    IF n <> 74 THEN RAISE_APPLICATION_ERROR(-20004, 'Mapa incompleto'); END IF;
END;
/
PROMPT Preparacao concluida. Revisar DQ4_MAP antes da etapa 02.
EXIT SUCCESS ROLLBACK
