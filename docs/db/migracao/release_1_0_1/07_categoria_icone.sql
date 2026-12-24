-- DevQuiz release 1.0.1: identificador namespaced de ícone por categoria.
-- O frontend resolve colecao:slug no fornecedor; nenhum URL ou arquivo é armazenado no Oracle.
-- Categorias existentes ficam com NULL e podem receber identificadores depois.

ALTER TABLE CATEGORIA ADD CD_ICONE VARCHAR2(100 CHAR);
