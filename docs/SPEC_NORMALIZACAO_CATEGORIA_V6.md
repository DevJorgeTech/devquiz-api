# Normalização da categoria da pergunta — V6

**Status:** aprovada pelo responsável para aplicação no Oracle local.

## Modelo final

`PERGUNTA` possui `ID_ASSUNTO` obrigatório, com FK para `ASSUNTO`. A categoria é obtida por `PERGUNTA → ASSUNTO → CATEGORIA`. `ASSUNTO.ID_CATEGORIA` permanece obrigatório.

Retirar `PERGUNTA.ID_CATEGORIA`, as constraints e os índices redundantes associados. Preservar os dados de negócio, incluindo alternativas, partidas e respostas. Retirar as oito tabelas temporárias de auditoria `DQ4_*` da migração anterior para concluir o schema. Manter os backups externos.

## API

Filtrar a geração de partidas e agrupar o desempenho pela categoria do assunto. Os contratos públicos que recebem categoria permanecem válidos. A API deixa de mapear a categoria diretamente em `Pergunta`.

## Aceite e execução

1. Confirmar a estrutura e as dependências no Oracle local. Criar backup atualizado e testar sua restauração em schema isolado.
2. Ensaiar a migração e validar a API na cópia, incluindo partidas e desempenho.
3. Suspender escritas, gerar backup final e aplicar a migração no original após conferir os dados.
4. Verificar a ausência da coluna redundante e dos objetos temporários, a integridade das FKs e a preservação dos dados de negócio. Validar a API e reabrir conexões.

DDL Oracle provoca commits implícitos. Em caso de falha, interromper a sequência e usar o procedimento de recuperação ensaiado.
