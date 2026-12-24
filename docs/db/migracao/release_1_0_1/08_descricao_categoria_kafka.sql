-- DevQuiz release 1.0.1: reduzir a descrição exibida para a categoria Kafka.
UPDATE CATEGORIA
SET DS_CATEGORIA = 'Mensageria distribuída e streaming de eventos com Apache Kafka.',
    DT_ATUALIZACAO = SYSTIMESTAMP
WHERE UPPER(NM_CATEGORIA) = 'KAFKA';
