-- DevQuiz release 1.0.1: associar identificadores Iconify às categorias existentes.
UPDATE CATEGORIA
SET CD_ICONE = 'simple-icons:springboot',
    DT_ATUALIZACAO = SYSTIMESTAMP
WHERE NM_CATEGORIA = 'Ciclo de Vida do Spring Boot';

UPDATE CATEGORIA
SET CD_ICONE = 'simple-icons:apachekafka',
    DT_ATUALIZACAO = SYSTIMESTAMP
WHERE NM_CATEGORIA = 'Kafka';

UPDATE CATEGORIA
SET CD_ICONE = 'simple-icons:kubernetes',
    DT_ATUALIZACAO = SYSTIMESTAMP
WHERE NM_CATEGORIA = 'Kubernetes';

UPDATE CATEGORIA
SET CD_ICONE = 'material-symbols:fact-check',
    DT_ATUALIZACAO = SYSTIMESTAMP
WHERE NM_CATEGORIA = 'Princípios do SDD';
