# Migração de assuntos V4

Os scripts `01` a `04` destinam-se ao conjunto local diagnosticado em 23/12/2026. Estão preparados para SQL*Plus e ainda precisam ser ensaiados em uma cópia restaurada do Oracle 21c XE. A aprovação do plano permite preparar os arquivos. A execução no banco original exige autorização específica.

## Preparação do ensaio

1. Obter backup completo e testar a restauração em uma instância isolada. Confirmar o destino da conexão e o usuário `DEVQUIZ`. As tabelas `DQ4_*` são cópias de auditoria de vínculos, sem substituir o backup.
2. Suspender todos os escritores na cópia. Verificar dependências e confirmar que os dados correspondem ao diagnóstico e ao mapa aprovado.
3. Manter a API e os demais consumidores compatíveis com a versão do schema. Revisar o MCP para que consulte o novo relacionamento quando a migração entrar em vigor.

## Sequência

Executar cada arquivo separadamente em uma sessão SQL*Plus conectada ao destino confirmado. Os arquivos encerram a sessão ao terminar. Conferir a saída e o código de retorno antes de prosseguir.

1. `01_preparar.sql` verifica a estrutura e as contagens esperadas, guarda os vínculos e prepara `DQ4_MAP` com a classificação aprovada.
2. `02_expandir_preencher.sql` cria as colunas e preenche os relacionamentos.
3. `03_restricoes.sql` estabelece as restrições finais e altera a unicidade dos nomes.
4. `04_validar.sql` compara a hierarquia com o mapa e verifica os conjuntos de vínculos preservados.

Instalar a versão correspondente da API e testar geração de partidas, respostas, pontuação e histórico antes de reabrir escritas. A tabela legada `PERGUNTA_ASSUNTO` permanece como registro da transição. Ela não é sincronizada com novas perguntas. Nenhum consumidor deve usá-la como fonte atual após a troca. Sua retirada física exige revisão posterior.

## Falhas e recuperação

DDL no Oracle provoca commits implícitos. Em caso de erro, parar a sequência e manter os escritores suspensos. Não repetir scripts parcialmente executados. Registrar a etapa e os objetos criados, avaliar o estado e usar a restauração ensaiada com a versão correspondente da API. Se houver escritas após a reabertura, preservá-las antes de restaurar.

## Instalação nova

Para um schema vazio, usar `docs/db/01_devquiz_ddl_inicial_v4.sql`, os seeds de níveis e modos `02` e `03` e, apenas em desenvolvimento, `05_dev_dados_exemplo_v4.sql`. A migração de assuntos se destina ao conjunto existente e não é necessária para uma instalação V4 nova.
