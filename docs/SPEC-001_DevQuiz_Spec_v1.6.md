# ESPECIFICAÇÃO DE REQUISITOS — DEVQUIZ

**Documento:** SPEC-001  
**Versão:** 1.6  
**Projeto:** DevQuiz  
**Status:** Em elaboração  
**Última atualização:** 04/12/2026

---

## Histórico de revisões

| Versão | Data | Alterações |
|---|---|---|
| 1.2 | 22/11/2026 | Versão base (preservada em `historico/SPEC-001_DevQuiz_Spec_v1.2.md`). |
| 1.3 | 28/11/2026 | *(preservada em `historico/SPEC-001_DevQuiz_Spec_v1.3.md`)* Matriz de níveis da partida (4.4); regras de geração da partida tradicional (4.5); pontuação 10/20/30 (4.6); modos de jogo, com a partida personalizada como evolução futura (4.7); estratégia de geração (5.3); requisitos de paginação, documentação da API e segurança; decisões em aberto (seção 9). |
| 1.4 | 29/11/2026 | Preparação da arquitetura para novos modos de jogo (5.3 e `docs/MODOS_DE_JOGO.md`); modo de jogo informado ao iniciar a partida (RF031); registro do modo, dos critérios aplicados e dos scores das alternativas no histórico (RNF018, V3 do banco); componentes de geração compartilhados e validação por modo (ARQ014 e ARQ015). Modos de jogo normalizados na tabela `MODO_PARTIDA` (banco V3), catálogo `GET /api/modos-jogo` com cache local Caffeine e regra de que toda chave de cache é declarada no `application.yml` com o seu ttl (RF032, RNF019). Nenhuma regra do modo personalizado foi implementada. |
| 1.5 | 04/12/2026 | Contrato polimórfico `parametros` discriminado por `modo`; validação por Strategy + Factory desacoplada da geração; consistência obrigatória das estratégias na inicialização; cache de categorias e níveis com paginação normalizada e TTL de 10 minutos; padronização dos erros e cobertura de testes de contrato e segurança. |
| 1.6 | 04/12/2026 | O campo `modo` passou a ser obrigatório em `POST /api/partidas`; ausência ou valor nulo é rejeitado e não existe fallback para `TRADICIONAL`. |

**Legenda:** `[X]` requisito definido e vigente · `[ ]` requisito planejado (evolução futura, fora do escopo atual).

**Resumo das alterações da v1.6**

- O jogador deve informar obrigatoriamente o **modo de jogo** ao iniciar a partida; campo ausente ou nulo é rejeitado, sem modo padrão.

**Resumo das alterações da v1.5**

- O jogador pode informar o **modo de jogo** ao iniciar a partida; ausente equivale ao tradicional.
- A geração foi reorganizada em componentes independentes do modo (seleção e montagem de perguntas e da partida), de modo que um novo modo exija apenas uma nova estratégia e a validação do próprio modo.
- O banco passou à **V3**: cada partida registra o modo, os critérios de seleção aplicados e os scores das alternativas apresentadas.
- Os modos de jogo passaram a ser uma **tabela de domínio** (`MODO_PARTIDA`), e o jogador pode consultar os modos disponíveis em `GET /api/modos-jogo`, com cache local. Cada modo precisa ter estratégia de validação e de geração.
- Todo cache do projeto é declarado no `application.yml` com o seu ttl. Categorias e níveis usam TTL de 10 minutos; modos usam 1 hora. A chave de categorias usa página e tamanho normalizados (página mínima 0 e tamanho entre 1 e 50).
- O frontend ainda não existe, então o contrato da API pôde ser ajustado sem preocupação com compatibilidade.
- A partida personalizada continua **apenas documentada**, sem implementação.

**Resumo das alterações da v1.3**

- Faixas de distratores revisadas e tornadas **estritas** (substituem as da v1.2, seção 4.4).
- O nível escolhido para a partida passa a determinar a composição das perguntas (Difícil = 40% Médio + 60% Difícil).
- Cada pergunta apresenta **5 alternativas** (1 correta + 4 incorretas).
- Toda partida tradicional possui **exatamente uma categoria**.
- A pontuação por acerto é definida pelo nível **original** da pergunta: 10, 20 e 30.
- Partida incompleta nunca é criada: faltando perguntas ou distratores, a geração falha com mensagem clara.
- Registro da **partida personalizada** (2 a 5 categorias) como possibilidade futura, **sem implementação prevista agora**.

---

# 1. VISÃO GERAL DO PROJETO

## 1.1. Objetivo

O DevQuiz será uma aplicação web de perguntas e respostas voltada ao aprendizado e à fixação de conhecimentos técnicos, inspirada no jogo Perguntados.

A plataforma permitirá que os usuários participem de partidas com perguntas organizadas por categorias e assuntos específicos, como Java, Spring Boot, Arquitetura de Software, Banco de Dados, Mensageria e Observabilidade.

O sistema utilizará perguntas de múltipla escolha, com seleção dinâmica das alternativas corretas e incorretas, proporcionando diferentes experiências a cada partida.

A aplicação deverá possuir uma estrutura preparada para futuras evoluções, incluindo mecanismos de recomendação de alternativas e integração com Inteligência Artificial. Essas funcionalidades não serão dependências da primeira versão.

## 1.2. Tecnologias previstas

- **Frontend:** HTML, CSS, JavaScript e Bootstrap.
- **Backend:** Java 25 com Spring Boot.
- **Banco de dados:** Oracle Database.
- **Comunicação:** API REST.
- **Persistência:** Spring Data JPA.
- **Documentação da API:** OpenAPI (Swagger UI).

---

# 2. REQUISITOS FUNCIONAIS

- [X] **RF001:** O sistema deverá permitir o cadastro e gerenciamento de categorias de perguntas.
- [X] **RF002:** O sistema deverá permitir o cadastro e gerenciamento de perguntas.
- [X] **RF003:** O sistema deverá permitir o cadastro de alternativas que poderão ser reutilizadas em diferentes perguntas.
- [X] **RF004:** O sistema deverá permitir que uma pergunta possua uma ou mais alternativas classificadas como corretas em seu cadastro.
- [X] **RF005:** Uma mesma alternativa poderá ser considerada correta em uma pergunta e incorreta em outra, conforme seu contexto.
- [X] **RF006:** O sistema deverá permitir definir os scores de compatibilidade e dificuldade de cada alternativa em relação à pergunta.
- [X] **RF007:** O sistema deverá permitir iniciar partidas selecionando perguntas de uma categoria específica ou de diferentes categorias. *(Alterado na v1.3: no modo tradicional toda partida possui exatamente uma categoria; a seleção de múltiplas categorias é prevista no modo personalizado, seção 4.7.2.)*
- [X] **RF008:** O sistema deverá selecionar aleatoriamente uma das alternativas corretas cadastradas para cada pergunta apresentada.
- [X] **RF009:** O sistema deverá selecionar alternativas incorretas compatíveis com o contexto da pergunta.
- [X] **RF010:** O sistema deverá embaralhar a ordem das alternativas apresentadas ao jogador.
- [X] **RF011:** O sistema deverá permitir selecionar um nível de dificuldade para a partida.
- [X] **RF012:** O sistema deverá apresentar o resultado da resposta selecionada pelo jogador.
- [X] **RF013:** O sistema deverá calcular a pontuação da partida considerando as respostas corretas.
- [X] **RF014:** O sistema deverá armazenar o histórico das partidas realizadas.
- [X] **RF015:** O sistema deverá registrar as perguntas e alternativas efetivamente apresentadas em cada partida.
- [X] **RF016:** O sistema deverá permitir consultar o desempenho do usuário por categoria e nível de dificuldade.
- [X] **RF017:** O sistema deverá permitir o cadastro e gerenciamento de assuntos técnicos, possibilitando uma classificação mais específica das perguntas e alternativas.
- [X] **RF018:** O sistema deverá permitir a associação de múltiplas tags às perguntas e alternativas.
- [X] **RF019:** O sistema deverá permitir localizar alternativas cadastradas que possuam assuntos ou tags relacionados a uma determinada pergunta, facilitando sua reutilização.
- [X] **RF020:** O sistema deverá permitir a revisão e confirmação das alternativas sugeridas para associação a uma pergunta.
- [X] **RF021:** O sistema deverá apresentar alternativas candidatas priorizando aquelas que possuam maior correspondência de assuntos e tags com a pergunta.
- [X] **RF022:** O sistema deverá permitir consultar as alternativas candidatas de forma paginada, evitando carregar toda a base de alternativas em uma única operação.
- [X] **RF023:** O sistema deverá permitir que o administrador cadastre uma nova alternativa quando não encontrar uma opção adequada na base existente.
- [X] **RF024:** O sistema deverá disponibilizar ao jogador a consulta paginada das categorias ativas, para escolha da categoria da partida.
- [X] **RF025:** O sistema deverá disponibilizar ao jogador a consulta dos níveis de dificuldade ativos e da pontuação concedida por acerto em cada um.
- [X] **RF026:** O sistema deverá permitir finalizar antecipadamente uma partida em andamento; as perguntas não respondidas permanecem sem resposta e sem pontuação.
- [X] **RF027:** O sistema deverá finalizar automaticamente a partida quando a última pergunta for respondida.
- [X] **RF028:** O sistema deverá permitir consultar o estado de uma partida, revelando o resultado (acerto, pontos e alternativa correta) somente das perguntas já respondidas.
- [ ] **RF029:** *(Planejado)* O sistema deverá permitir iniciar uma partida personalizada com mais de uma categoria, conforme a seção 4.7.2.
- [ ] **RF030:** *(Planejado)* O sistema deverá permitir ao jogador definir pesos para as categorias da partida personalizada ou utilizar a divisão padrão.
- [X] **RF031:** Ao iniciar uma partida, o jogador deverá informar obrigatoriamente o modo de jogo. Campos ausentes ou nulos e modos inexistentes serão rejeitados. Os campos exigidos dependem do modo (no tradicional, a categoria é obrigatória).
- [X] **RF032:** O sistema deverá disponibilizar ao jogador a consulta dos modos de jogo disponíveis, isto é, os modos ativos cadastrados para os quais o sistema possui geração de partida. O resultado poderá ser mantido em cache local.

---

# 3. REQUISITOS NÃO FUNCIONAIS

- [X] **RNF001:** O backend deverá ser desenvolvido utilizando Java e Spring Boot.
- [X] **RNF002:** O banco de dados deverá utilizar Oracle Database.
- [X] **RNF003:** O frontend deverá utilizar HTML, CSS, JavaScript e Bootstrap.
- [X] **RNF004:** A comunicação entre frontend e backend deverá ocorrer por meio de API REST.
- [X] **RNF005:** O sistema deverá garantir integridade referencial dos dados.
- [X] **RNF006:** O sistema deverá utilizar boas práticas de desenvolvimento, organização de código e separação de responsabilidades.
- [X] **RNF007:** As operações que envolvam persistência de partidas e respostas deverão garantir consistência transacional.
- [X] **RNF008:** A arquitetura deverá permitir a evolução do mecanismo de seleção de alternativas sem exigir alterações estruturais nas entidades centrais do domínio.
- [X] **RNF009:** A arquitetura deverá permitir futuras integrações com serviços externos de Inteligência Artificial sem acoplar as regras de negócio a um fornecedor ou modelo específico.
- [X] **RNF010:** O sistema deverá preservar a integridade histórica das partidas, mantendo os conteúdos apresentados ao usuário mesmo após alterações nos cadastros originais.
- [X] **RNF011:** As consultas de alternativas candidatas deverão utilizar filtros e índices adequados, evitando a leitura desnecessária de toda a base de alternativas.
- [X] **RNF012:** O sistema deverá limitar e paginar os resultados das consultas de alternativas candidatas.
- [X] **RNF013:** As consultas de listagem expostas ao jogador (categorias e histórico de partidas) deverão ser paginadas no banco de dados, com limite máximo de 50 itens por página; valores superiores deverão ser reduzidos ao limite.
- [X] **RNF014:** A API REST deverá ser documentada no padrão OpenAPI, com interface Swagger UI, e a documentação deverá poder ser desativada por configuração em ambientes de produção.
- [X] **RNF015:** Os endpoints administrativos não poderão ficar publicamente acessíveis em ambiente de produção.
- [X] **RNF016:** Enquanto a autenticação não estiver implementada, a identificação do usuário nas requisições é temporária e a API não deverá ser exposta publicamente.
- [X] **RNF017:** Os parâmetros de geração de partidas (alternativas por pergunta, quantidade padrão e máxima de perguntas) deverão ser configuráveis, sem alteração de código.
- [X] **RNF018:** O sistema deverá registrar, em cada partida, o modo de jogo, os critérios de seleção efetivamente aplicados (com a identificação da versão dos parâmetros) e, para cada alternativa apresentada, os scores de compatibilidade e dificuldade vigentes no momento da partida, de modo que o histórico seja preservado mesmo que os parâmetros sejam recalibrados.
- [X] **RNF019:** Os caches locais do sistema deverão ser configuráveis, e toda chave de cache do projeto deverá estar declarada no arquivo de configuração da aplicação, junto com o seu tempo de vida (ttl). A aplicação não deverá iniciar se uma chave de cache do projeto não estiver declarada com ttl válido, e nenhum cache poderá ser criado implicitamente sem expiração.

---

# 4. REGRAS DE NEGÓCIO

## 4.1. Perguntas, alternativas e classificação

- [X] **RN001:** Uma pergunta deverá estar vinculada a uma categoria.
- [X] **RN002:** Toda pergunta deverá possuir obrigatoriamente pelo menos uma alternativa correta cadastrada.
- [X] **RN003:** Uma pergunta poderá possuir diversas alternativas incorretas.
- [X] **RN004:** Uma alternativa poderá estar associada a diferentes perguntas.
- [X] **RN005:** A veracidade de uma alternativa deverá ser determinada pelo seu relacionamento com a pergunta, e não pelo seu cadastro global.
- [X] **RN006:** Uma pergunta inativa não poderá ser utilizada em novas partidas.
- [X] **RN007:** Alternativas inativas não poderão ser selecionadas para novas partidas.
- [X] **RN008:** Uma pergunta poderá estar associada a um ou mais assuntos técnicos.
- [X] **RN009:** Uma alternativa poderá estar associada a um ou mais assuntos técnicos.
- [X] **RN010:** Perguntas e alternativas poderão possuir múltiplas tags para facilitar sua classificação e localização.
- [X] **RN011:** As categorias deverão representar agrupamentos mais amplos de perguntas, enquanto os assuntos deverão permitir uma classificação técnica mais específica.
- [X] **RN012:** As tags deverão representar características, conceitos ou palavras-chave que facilitem a identificação de conteúdos relacionados.

## 4.2. Reutilização de alternativas

- [X] **RN013:** As alternativas deverão compor uma base global de conteúdo, permitindo sua reutilização em diferentes perguntas e categorias.
- [X] **RN014:** A associação de uma alternativa a uma pergunta deverá ser independente de sua classificação global.
- [X] **RN015:** A identificação de alternativas candidatas à reutilização deverá considerar assuntos e tags relacionados à pergunta.
- [X] **RN016:** A localização de alternativas candidatas não deverá determinar automaticamente sua veracidade.
- [X] **RN017:** Toda alternativa candidata deverá ser avaliada no contexto da pergunta antes de ser efetivamente associada a ela.
- [X] **RN018:** A mesma alternativa poderá apresentar diferentes scores de compatibilidade e dificuldade dependendo da pergunta à qual estiver associada.

### 4.2.1. Processamento de localização de alternativas candidatas

O processo de localização deverá ocorrer durante o cadastro ou edição de uma pergunta, quando o administrador solicitar alternativas já existentes que possam ser reutilizadas.

O sistema não deverá percorrer e analisar individualmente todas as alternativas cadastradas. Deverá utilizar os relacionamentos de assuntos e tags para reduzir o universo de busca.

O processamento deverá seguir as seguintes etapas:

**Etapa 1 — Classificação da pergunta**

A pergunta deverá possuir assuntos e tags associados.

Essas classificações serão utilizadas como critérios para localizar alternativas relacionadas.

**Etapa 2 — Filtragem inicial no banco de dados**

O backend deverá consultar as alternativas cadastradas utilizando os assuntos e tags associados à pergunta.

A busca deverá considerar:

- Alternativas que compartilhem um ou mais assuntos com a pergunta.
- Alternativas que compartilhem uma ou mais tags com a pergunta.
- Alternativas que atendam a ambos os critérios, quando aplicável.

A busca deverá utilizar os relacionamentos entre as tabelas de perguntas, alternativas, assuntos e tags.

Alternativas inativas não deverão ser apresentadas como candidatas.

Alternativas já associadas à pergunta não deverão aparecer novamente como opções de associação.

**Etapa 3 — Priorização dos resultados**

Após a filtragem, o sistema deverá calcular uma pontuação de relevância para ordenar as alternativas candidatas.

A pontuação deverá considerar a correspondência entre os assuntos e as tags da pergunta e os assuntos e tags de cada alternativa.

Como critério inicial:

- Alternativas que compartilhem assuntos deverão receber maior relevância.
- Alternativas que compartilhem tags também deverão receber relevância.
- Alternativas que apresentem maior correspondência entre as classificações deverão ser priorizadas.

A pontuação de relevância será utilizada exclusivamente para ordenar os resultados da busca.

Ela não deverá ser confundida com o score de compatibilidade da associação PERGUNTA_ALTERNATIVA e não deverá determinar se uma alternativa é correta ou incorreta.

Os pesos e critérios exatos dessa pontuação poderão ser definidos durante a implementação do mecanismo de busca.

**Etapa 4 — Apresentação dos candidatos**

O sistema deverá apresentar os resultados ordenados por relevância.

A consulta deverá utilizar paginação e limite de resultados, permitindo que o administrador navegue pelas alternativas encontradas sem carregar toda a base de dados.

**Etapa 5 — Validação e associação**

O administrador deverá analisar as alternativas apresentadas e selecionar aquelas que deseja reutilizar.

Para cada alternativa selecionada, deverá definir:

- Se é correta ou incorreta para aquela pergunta.
- Score de compatibilidade.
- Score de dificuldade.

Somente após essa validação a alternativa deverá ser associada à pergunta por meio da entidade PERGUNTA_ALTERNATIVA.

**Etapa 6 — Ausência de alternativas candidatas**

Caso a busca não encontre alternativas adequadas, o administrador poderá cadastrar uma nova alternativa.

A nova alternativa deverá ser incorporada à base global e poderá ser reutilizada em outras perguntas futuramente.

### 4.2.2. Estratégia de processamento do MVP

A primeira versão deverá utilizar exclusivamente recursos convencionais de consulta e indexação do Oracle Database.

Não serão utilizadas Inteligência Artificial, embeddings ou busca vetorial para localizar alternativas.

A estratégia inicial deverá contemplar:

1. Filtragem por assuntos e tags.
2. Ordenação por correspondência das classificações.
3. Paginação dos resultados.
4. Associação mediante validação do administrador.

O banco de dados deverá possuir índices adequados nas colunas utilizadas para localizar os relacionamentos de assuntos e tags.

A implementação deverá evitar consultas que carreguem toda a tabela ALTERNATIVA para realizar a filtragem diretamente na aplicação Java.

### 4.2.3. Separação entre busca e geração de partidas

A localização de alternativas candidatas será um processo utilizado na manutenção da base de conhecimento, principalmente durante o cadastro de perguntas.

A geração de partidas não deverá executar novamente a busca global de alternativas.

Durante uma partida, o sistema deverá consultar exclusivamente as alternativas previamente associadas à pergunta por meio de PERGUNTA_ALTERNATIVA.

Dessa forma:

- A busca global será utilizada para localizar alternativas que poderão ser reutilizadas.
- A associação validada será utilizada para determinar quais alternativas pertencem à pergunta.
- O mecanismo de seleção da partida utilizará somente as associações já existentes.

Essa separação deverá evitar processamento desnecessário durante a execução das partidas.

## 4.3. Score de compatibilidade e dificuldade

- [X] **RN019:** O score de compatibilidade deverá representar o nível de relação e coerência de uma alternativa com o contexto da pergunta.
- [X] **RN020:** O score de compatibilidade não deverá determinar se uma alternativa é correta ou incorreta.
- [X] **RN021:** A veracidade da alternativa deverá ser determinada exclusivamente pelo atributo que identifica sua condição de correta ou incorreta na associação com a pergunta.
- [X] **RN022:** O score de dificuldade deverá representar o nível de complexidade para identificar se determinada alternativa está correta ou incorreta.
- [X] **RN023:** Os scores de compatibilidade e dificuldade deverão ser independentes.
- [X] **RN024:** Os scores deverão utilizar uma escala numérica de 0 a 100.
- [X] **RN025:** Os scores deverão ser utilizados como critérios para seleção das alternativas durante a geração das partidas.
- [X] **RN026:** Para cada pergunta apresentada em uma partida, o sistema deverá selecionar exatamente uma alternativa correta entre as alternativas classificadas como verdadeiras no cadastro.

## 4.4. Níveis de dificuldade

O sistema deverá possuir três níveis iniciais de dificuldade: **FÁCIL**, **MÉDIO** e **DIFÍCIL**.

Cada nível atua em dois contextos independentes:

- **Nível original da pergunta:** cadastrado em cada pergunta; define a pontuação concedida ao acerto (4.4.3).
- **Nível da partida:** escolhido pelo jogador ao iniciar a partida; define a composição das perguntas (4.4.2) e os critérios de seleção dos distratores (4.4.1).

*(Revisado na v1.3. Os valores desta seção substituem os da v1.2.)*

### 4.4.1. Critérios de seleção dos distratores por nível da partida

| Nível da partida | Compatibilidade dos distratores | Dificuldade dos distratores |
|---|---|---|
| **FÁCIL** | 50 a 75 | 0 a 40 |
| **MÉDIO** | 75 a 90 | 30 a 75 |
| **DIFÍCIL** | 85 a 100 | 60 a 100 |

- **FÁCIL:** as alternativas incorretas deverão apresentar relação com o contexto da pergunta, mas deverão ser relativamente fáceis de identificar.
- **MÉDIO:** as alternativas incorretas deverão apresentar maior proximidade conceitual com o assunto, exigindo conhecimento mais aprofundado.
- **DIFÍCIL:** as alternativas incorretas deverão apresentar elevada semelhança conceitual com as corretas, exigindo maior domínio do assunto.

Os limites das faixas são **inclusivos**. Uma alternativa incorreta só poderá ser apresentada como distrator se atender, simultaneamente, às duas faixas. Na v1.2 a faixa de compatibilidade era apenas "preferencial"; a partir da v1.3 ela é obrigatória.

### 4.4.2. Composição das perguntas por nível da partida

| Nível da partida | Níveis das perguntas sorteadas |
|---|---|
| **FÁCIL** | 100% Fácil |
| **MÉDIO** | 100% Médio |
| **DIFÍCIL** | 40% Médio e 60% Difícil |

- A distribuição deverá ser calculada pelo back-end.
- Quando o percentual não resultar em quantidade inteira, deverá ser aplicado o método dos **maiores restos**: o total solicitado é sempre respeitado e as sobras são atribuídas à parte com o maior resto (empate: a que aparece primeiro na matriz). Exemplos para a partida Difícil: 10 perguntas = 4 Médias + 6 Difíceis; 7 = 3 + 4; 5 = 2 + 3.
- O nível da partida **não altera** o nível original cadastrado na pergunta.

### 4.4.3. Pontuação por nível original da pergunta

| Nível original da pergunta | Pontos por acerto |
|---|---|
| **FÁCIL** | 10 |
| **MÉDIO** | 20 |
| **DIFÍCIL** | 30 |

A pontuação depende exclusivamente do nível original da pergunta, independentemente do nível da partida. Uma pergunta Média apresentada em uma partida Difícil continua valendo 20 pontos.

### 4.4.4. Regras

- [X] **RN046:** O nível selecionado para a partida deverá determinar a composição das perguntas (4.4.2) e os critérios de seleção dos distratores (4.4.1).
- [X] **RN047:** Os distratores deverão atender simultaneamente às faixas de compatibilidade e de dificuldade do nível da partida, com limites inclusivos. Não deverão ser utilizadas alternativas fora das faixas para completar as opções.
- [X] **RN048:** A distribuição das perguntas entre os níveis deverá ser controlada pelo back-end, respeitando sempre a quantidade total solicitada (4.4.2).
- [X] **RN049:** O nível da partida não deverá alterar o nível de dificuldade original cadastrado na pergunta.
- [X] **RN050:** A pontuação por acerto deverá considerar exclusivamente o nível original da pergunta (4.4.3).

**Observações:**

As faixas e os percentuais apresentados são parâmetros iniciais do MVP e poderão ser calibrados conforme a evolução do banco de questões.

A dificuldade geral da pergunta deverá ser independente da dificuldade individual das alternativas.

Os scores representam critérios de classificação e seleção, não probabilidades matemáticas de acerto.

## 4.5. Geração das partidas

- [X] **RN027:** Cada pergunta apresentada em uma partida deverá possuir exatamente uma alternativa definida como correta para aquela rodada.
- [X] **RN028:** A alternativa correta deverá ser selecionada aleatoriamente entre as alternativas verdadeiras associadas à pergunta.
- [X] **RN029:** As alternativas incorretas deverão ser selecionadas considerando os scores de compatibilidade e dificuldade.
- [X] **RN030:** O sistema não deverá apresentar alternativas incorretas fora das faixas de compatibilidade e dificuldade do nível da partida (RN047). *(Redação alterada na v1.3: substitui o critério "evitar quando existirem opções mais adequadas", que admitia completar com alternativas fora do perfil.)*
- [X] **RN031:** A ordem das alternativas deverá ser aleatória.
- [X] **RN032:** O sistema deverá registrar a alternativa correta definida para cada pergunta da partida.
- [X] **RN033:** O sistema deverá registrar todas as alternativas efetivamente apresentadas ao jogador.
- [X] **RN034:** O mecanismo de seleção deverá considerar a disponibilidade de alternativas suficientes para compor as opções da pergunta. *(Complementado na v1.3: perguntas sem alternativas suficientes dentro dos critérios não são utilizadas; ver RN053 e RN054.)*
- [X] **RN035:** O sistema deverá impedir que uma mesma alternativa seja apresentada mais de uma vez na mesma pergunta de uma partida.
- [X] **RN051:** Cada pergunta apresentada em uma partida deverá possuir 5 alternativas: 1 correta e 4 incorretas. A quantidade deverá ser parametrizável.
- [X] **RN052:** Toda partida deverá possuir uma categoria. No modo tradicional, a partida possui exatamente uma categoria.
- [X] **RN053:** Uma pergunta só poderá compor a partida se estiver ativa, pertencer ao nível e à categoria considerados, possuir ao menos uma alternativa correta ativa e quantidade suficiente de alternativas incorretas ativas dentro das faixas do nível da partida (RN047).
- [X] **RN054:** Se não houver perguntas elegíveis suficientes para atender à quantidade e à composição solicitadas, o sistema não deverá criar uma partida incompleta e deverá informar o nível de pergunta, a quantidade necessária e a quantidade disponível.
- [X] **RN055:** A quantidade de perguntas de uma partida tradicional deverá ser de no mínimo 1 e no máximo 30, com valor padrão de 10 quando não informada. *(Parâmetros iniciais; ver seção 9.)*
- [X] **RN056:** As perguntas de níveis diferentes de uma mesma partida deverão ser apresentadas em ordem aleatória, sem agrupamento por nível.

## 4.6. Respostas e pontuação

- [X] **RN036:** Cada pergunta deverá permitir apenas uma resposta por partida.
- [X] **RN037:** A resposta deverá ser comparada com a alternativa definida como correta naquela rodada.
- [X] **RN038:** Uma resposta deverá ser identificada como correta ou incorreta.
- [X] **RN039:** Uma partida finalizada não poderá receber novas respostas.
- [X] **RN040:** A pontuação da partida deverá considerar a quantidade de respostas corretas e o nível de dificuldade das respectivas perguntas, atribuindo pontuações diferenciadas conforme a complexidade (valores definidos em 4.4.3).
- [X] **RN041:** O histórico deverá preservar as respostas realizadas, independentemente de alterações posteriores no cadastro das perguntas e alternativas.
- [X] **RN042:** O sistema deverá preservar o conteúdo textual da pergunta e das alternativas efetivamente apresentadas em cada partida.
- [X] **RN043:** A alternativa selecionada pelo jogador deverá obrigatoriamente pertencer ao conjunto de alternativas apresentado naquela pergunta.
- [X] **RN044:** A alternativa definida como correta para a rodada deverá obrigatoriamente pertencer ao conjunto de alternativas apresentado ao jogador.
- [X] **RN045:** O sistema deverá utilizar critérios de pontuação previamente definidos para cada nível de dificuldade, garantindo que perguntas mais difíceis concedam maior pontuação quando respondidas corretamente (valores definidos em 4.4.3).

## 4.7. Modos de jogo

Um **modo de jogo** define como as perguntas de uma partida são escolhidas e a partida é montada. Hoje existe somente o modo tradicional.

### 4.7.1. Partida tradicional (vigente)

- Possui exatamente **uma categoria** (RN052).
- O jogador escolhe o nível da partida, que define a composição das perguntas e os critérios dos distratores (RN046 a RN049).
- Cada pergunta apresenta 5 alternativas: 1 correta e 4 incorretas (RN051).
- Quantidade de perguntas: de 1 a 30, padrão 10 (RN055).
- Apenas perguntas elegíveis são utilizadas; se faltarem, a partida não é criada (RN053 e RN054).

### 4.7.2. Partida personalizada (planejada — fora do escopo atual)

> **Esta seção documenta uma possibilidade de evolução. Nenhuma funcionalidade aqui descrita está prevista para implementação nesta fase.**

Modo em que o jogador monta uma partida com **categorias mistas**.

- [ ] **RN057:** O jogador deverá escolher de **2 a 5 categorias**.
- [ ] **RN058:** A partida personalizada deverá possuir de **10 a 30 perguntas**.
- [ ] **RN059:** O jogador poderá definir **pesos relativos inteiros** (maiores ou iguais a 1) para as categorias ou optar pelo modo "padrão".
- [ ] **RN060:** No modo "padrão", as perguntas deverão ser divididas **igualmente** entre as categorias; quando houver resto, o sistema deverá **sortear** quais categorias recebem uma pergunta adicional.
- [ ] **RN061:** Com pesos definidos, as cotas deverão ser calculadas pelo método dos maiores restos, com empates resolvidos por sorteio.
- [ ] **RN062:** Cada categoria escolhida deverá contribuir com **pelo menos uma pergunta válida** (5 alternativas, sendo ao menos uma correta). Se a cota proporcional resultar em zero, prevalece a cota mínima de 1 e a diferença é retirada das categorias de maior cota.
- [ ] **RN063:** O nível da partida deverá ser aplicado **por categoria**: a composição da matriz 4.4.2 é aplicada dentro da cota de cada categoria. Nos cenários em que a cota não permitir aplicar a composição do nível (por exemplo, uma única pergunta), prevalecerão perguntas do **nível escolhido para a partida**. *(Abrangência da regra a confirmar; ver seção 9.)*
- [ ] **RN064:** Os critérios de seleção dos distratores do nível da partida (4.4.1) continuam valendo para todas as categorias.
- [ ] **RN065:** Se uma categoria não possuir perguntas elegíveis suficientes, a geração deverá falhar com mensagem clara informando **qual categoria** (e o nível de pergunta) não atende; nenhuma partida incompleta deverá ser criada.

**Observação sobre a proporção entre níveis:** como a composição é aplicada separadamente em cada cota, o total de perguntas por nível pode diferir ligeiramente do que uma única categoria produziria. Em simulação das combinações permitidas (2 a 5 categorias, 10 a 30 perguntas, partida Difícil, divisão igual), a diferença máxima observada foi de **2 perguntas**, o que foi considerado aceitável. Com os limites de 2 a 5 categorias e no mínimo 10 perguntas, a divisão igual garante ao menos 2 perguntas por categoria.

A arquitetura de geração (5.3) permite incluir este modo sem alterar o fluxo da partida tradicional. Os pontos de extensão e o passo a passo estão em `docs/MODOS_DE_JOGO.md`; o modo entrará no banco por cadastro em `MODO_PARTIDA`, sem alteração de estrutura.

---

# 5. DIRETRIZES ARQUITETURAIS

## 5.1. Separação de responsabilidades

A arquitetura deverá considerar três responsabilidades principais:

**1. Base de conhecimento**

Responsável pelo armazenamento e gerenciamento dos conteúdos utilizados pelo jogo:

- Categorias.
- Assuntos.
- Tags.
- Perguntas.
- Alternativas.
- Relacionamentos entre perguntas e alternativas.
- Scores de compatibilidade e dificuldade.

**2. Mecanismo de seleção**

Responsável pela geração das perguntas e alternativas apresentadas durante as partidas:

- Localização das perguntas disponíveis.
- Identificação das alternativas corretas.
- Seleção dos distratores.
- Aplicação dos critérios de dificuldade.
- Embaralhamento das alternativas.
- Registro das opções apresentadas.

**3. Integrações externas e Inteligência Artificial**

Responsável por futuras funcionalidades de apoio à criação, classificação e avaliação dos conteúdos.

Essa responsabilidade deverá permanecer desacoplada das regras centrais do domínio, permitindo substituir ou evoluir os serviços utilizados sem comprometer o funcionamento do jogo.

## 5.2. Diretrizes de evolução

- [X] **ARQ001:** As alternativas deverão compor uma base global reutilizável, sem segmentação obrigatória por categoria.
- [X] **ARQ002:** A classificação por assuntos e tags deverá facilitar a localização de conteúdos relacionados.
- [X] **ARQ003:** A veracidade de uma alternativa deverá pertencer exclusivamente à associação entre pergunta e alternativa.
- [X] **ARQ004:** Compatibilidade e dificuldade deverão permanecer como critérios independentes.
- [X] **ARQ005:** O mecanismo de seleção deverá permitir evolução sem acoplamento às entidades de cadastro.
- [X] **ARQ006:** Integrações com Inteligência Artificial deverão permanecer desacopladas do domínio principal.
- [X] **ARQ007:** Conteúdos sugeridos por Inteligência Artificial deverão passar por validação antes de serem disponibilizados nas partidas.
- [X] **ARQ008:** O sistema deverá permitir rastrear a origem e o histórico de avaliação dos conteúdos, conforme a evolução do projeto.
- [X] **ARQ009:** A busca de alternativas candidatas deverá ser independente da geração de partidas.
- [X] **ARQ010:** O mecanismo inicial de localização deverá utilizar filtros estruturados e índices do banco de dados, permitindo evolução futura para mecanismos de busca mais sofisticados.
- [X] **ARQ011:** A elegibilidade das perguntas para uma partida (RN053) deverá ser determinada no banco de dados, em consulta única por nível, e não pergunta a pergunta, para limitar o número de consultas independentemente do tamanho da base.
- [X] **ARQ012:** A geração de partidas deverá ser organizada por modo de jogo, utilizando uma estratégia de geração por modo, escolhida por uma fábrica, de forma que novos modos possam ser incluídos sem alterar os existentes.
- [X] **ARQ013:** A geração da partida deverá ser responsabilidade exclusiva de um componente próprio; a validação da requisição, a persistência e a montagem da resposta deverão permanecer na camada de serviço.
- [X] **ARQ014:** Cada modo de jogo deverá possuir seu próprio tipo de parâmetros e estratégias independentes de validação e geração. A aplicação deverá validar na inicialização se todo valor de `ModoJogo` possui exatamente uma estratégia de validação e uma estratégia de geração; a ausência ou duplicidade deverá impedir a inicialização.
- [X] **ARQ015:** A seleção das perguntas, a montagem de cada pergunta e o fechamento da partida deverão ser independentes do modo de jogo e reutilizáveis por qualquer estratégia de geração.

## 5.3. Validação dos parâmetros por estratégia

O `PartidaService` valida os dados comuns a qualquer modalidade (modo cadastrado e ativo, usuário ativo e nível ativo). Em seguida, `EstrategiaValidacaoFactory` seleciona a `EstrategiaValidacaoParametrosPartida` correspondente ao modo. Cada estratégia valida apenas as regras específicas da modalidade e converte o DTO polimórfico em `ParametrosGeracao`. A validação é independente da estratégia de geração.

Na inicialização, `ConsistenciaEstrategiasModoJogo` verifica se cada valor de `ModoJogo` possui uma estratégia de validação e uma estratégia de geração. Se faltar qualquer uma, a aplicação não inicia. O catálogo de modos lista somente modos ativos no banco e suportados pelas duas factories.

## 5.4. Geração de partidas por estratégia

```
Serviço de partida        valida a requisição conforme o modo, persiste a partida e monta a resposta
        │
Gerador de partida        ponto único de geração
        │
Fábrica de estratégias    escolhe a estratégia pelo modo de jogo
        │
Estratégia de geração     uma por modo (hoje: tradicional); decide QUANTAS perguntas de cada nível
        │
Selecionador de perguntas elegíveis no banco, sorteio e montagem; falha sem criar partida incompleta
        │
Montador de pergunta      monta UMA pergunta: correta, distratores, embaralhamento e snapshots
        │
Seleção de distratores    aplica as faixas do nível da partida

Montador de partida       mistura, numera e registra modo e critérios aplicados (passo final)
```

- A **estratégia** define como as perguntas do modo são escolhidas.
- O **selecionador de perguntas**, o **montador de pergunta** e o **montador de partida** são independentes do modo e podem ser reutilizados por qualquer estratégia (ARQ015).
- A **seleção de distratores** é uma política substituível (RNF008, ARQ005).
- Os **parâmetros de geração** formam uma hierarquia selada, com um tipo por modo. A validação dos parâmetros é feita por Strategy + Factory, independente da geração (ARQ014); a aplicação verifica a cobertura de todas as modalidades na inicialização.
- Hoje existe apenas a estratégia do modo tradicional. Incluir um novo modo exige: o cadastro do modo na tabela de modos, um novo valor de modo, o tipo de parâmetros, os campos da requisição, a validação do modo e a estratégia de geração. Não é preciso alterar a fábrica, o gerador nem os componentes compartilhados. O passo a passo está em `docs/MODOS_DE_JOGO.md`.

---

# 6. MODELAGEM CONCEITUAL PRELIMINAR

As principais entidades inicialmente identificadas são:

1. **CATEGORIA:** responsável por organizar as perguntas em agrupamentos mais amplos.
2. **ASSUNTO:** representa conceitos técnicos específicos, como JVM, Threads, Spring Security e Kafka.
3. **TAG:** representa palavras-chave utilizadas para classificar e localizar conteúdos relacionados.
4. **PERGUNTA:** armazena os enunciados apresentados aos jogadores.
5. **ALTERNATIVA:** armazena as afirmações que poderão ser reutilizadas em diferentes perguntas.
6. **PERGUNTA_ALTERNATIVA:** entidade associativa que determina se uma alternativa é correta ou incorreta para determinada pergunta, além de armazenar seus scores de compatibilidade e dificuldade.
7. **PERGUNTA_TAG:** entidade associativa responsável por relacionar perguntas e tags.
8. **ALTERNATIVA_TAG:** entidade associativa responsável por relacionar alternativas e tags.
9. **USUARIO:** representa os participantes do sistema.
10. **PARTIDA:** representa uma sessão de jogo realizada por um usuário e registra o nível de dificuldade escolhido e o modo de jogo da partida.
11. **PARTIDA_PERGUNTA:** registra as perguntas utilizadas em cada partida e a alternativa definida como correta naquela rodada.
12. **PARTIDA_PERGUNTA_ALTERNATIVA:** registra todas as alternativas apresentadas em cada pergunta de uma partida.
13. **RESPOSTA_PARTIDA:** registra a alternativa selecionada pelo jogador e o resultado obtido.
14. **MODO_PARTIDA:** tabela de domínio dos modos de jogo. Cada modo possui um código estável (igual ao identificador usado pela aplicação), nome, descrição e indicador de ativo. Um novo modo é incluído por cadastro, sem alteração da estrutura do banco, mas só é oferecido quando o sistema possui a geração de partida correspondente.

## 6.1. Relacionamentos conceituais

- Uma categoria poderá possuir diversas perguntas.
- Uma pergunta poderá possuir diversas alternativas por meio de PERGUNTA_ALTERNATIVA.
- Uma alternativa poderá estar associada a diversas perguntas.
- Uma pergunta poderá possuir diversos assuntos.
- Uma alternativa poderá possuir diversos assuntos.
- Uma pergunta poderá possuir diversas tags por meio de PERGUNTA_TAG.
- Uma alternativa poderá possuir diversas tags por meio de ALTERNATIVA_TAG.
- Um usuário poderá possuir diversas partidas.
- Uma partida pertence a exatamente um modo de jogo; um modo poderá possuir diversas partidas.
- Uma partida poderá possuir diversas perguntas.
- Uma pergunta de uma partida poderá possuir diversas alternativas apresentadas.
- Uma pergunta de uma partida poderá possuir no máximo uma resposta registrada pelo jogador.

## 6.2. Considerações sobre integridade histórica

O histórico das partidas deverá preservar os conteúdos efetivamente apresentados ao jogador.

Portanto, o modelo lógico deverá considerar mecanismos para armazenar cópias dos enunciados e das alternativas apresentados, evitando que alterações posteriores nos cadastros modifiquem a interpretação de partidas antigas.

Também deverá garantir que a alternativa selecionada pelo jogador e a alternativa definida como correta pertençam ao conjunto de opções daquela ocorrência da pergunta.

A estrutura definitiva será estabelecida durante a elaboração do modelo lógico e físico do banco de dados.

**Situação atual (v1.4, banco V3):** o modelo físico registra o nível escolhido para a partida, o modo de jogo (por referência à tabela de modos), os critérios de seleção aplicados (JSON versionado), os snapshots do enunciado, do nível e dos pontos e, para cada alternativa apresentada, o texto, a ordem, a veracidade e os scores de compatibilidade e dificuldade. Partidas anteriores à V3 são associadas ao modo tradicional e não possuem critérios nem scores.

---

# 7. EVOLUÇÕES FUTURAS

As seguintes funcionalidades poderão ser consideradas em versões posteriores.

## 7.1. Inteligência Artificial

- Utilização de Inteligência Artificial para sugerir perguntas e alternativas.
- Sugestão automática de assuntos e tags.
- Sugestão de scores de compatibilidade e dificuldade.
- Identificação de alternativas potencialmente duplicadas.
- Identificação de conteúdos semanticamente relacionados, mesmo quando não possuírem tags em comum.
- Apoio à identificação de ambiguidades ou inconsistências nas perguntas e alternativas.

As sugestões geradas por IA deverão ser submetidas à validação antes de serem incorporadas à base de conhecimento.

A IA não deverá determinar autonomamente a veracidade de uma alternativa nem substituir a validação das regras de negócio.

## 7.2. Busca semântica

A evolução do mecanismo de localização de alternativas poderá considerar técnicas de busca semântica e embeddings.

Essa abordagem permitirá identificar alternativas relacionadas pelo significado do conteúdo, mesmo quando não houver correspondência direta entre palavras-chave ou tags.

A adoção de mecanismos de busca vetorial dependerá da avaliação da infraestrutura e dos recursos disponíveis no ambiente Oracle.

## 7.3. Evolução do mecanismo de dificuldade

- Ajuste dinâmico da dificuldade com base no desempenho dos usuários.
- Personalização das partidas conforme o histórico de acertos e erros.
- Evolução dos critérios de seleção de distratores.
- Análise da efetividade dos scores cadastrados.

## 7.4. Funcionalidades adicionais

- Dashboard de desempenho e evolução dos estudos.
- Ranking de pontuação.
- Modo de revisão de perguntas respondidas incorretamente.
- Estatísticas de acertos e erros por assunto.
- Identificação de assuntos com maior dificuldade de aprendizado.

## 7.5. Modos de jogo

- Partida personalizada com categorias mistas, descrita em 4.7.2.
- Outros modos (por exemplo, campanha, partidas rápidas ou infinitas) são apenas ideias e não possuem requisitos definidos.

## 7.6. Autenticação e autorização

- Perfis de usuário (`ADMIN` e `JOGADOR`) para diferenciar usuários administrativos de jogadores, planejados para a próxima evolução do modelo de dados.
- Autenticação e autorização com Spring Security, substituindo a identificação temporária do usuário (RNF016).
- Endpoints administrativos protegidos, nunca públicos em produção (RNF015).

## 7.7. Controle de repetição de perguntas

- Controle de repetição de perguntas já apresentadas ao mesmo jogador em partidas anteriores.
- O registro do modo, dos critérios de geração e dos scores das alternativas, antes previsto nesta seção, foi implementado na v1.4 (RNF018).

---

# 8. OBJETIVO DA PRIMEIRA VERSÃO (MVP)

A primeira versão do DevQuiz deverá contemplar:

- Gerenciamento de categorias, assuntos e tags.
- Gerenciamento de perguntas e alternativas.
- Associação de alternativas às perguntas, com definição de veracidade e scores.
- Reutilização de alternativas cadastradas.
- Localização de alternativas candidatas por meio de assuntos e tags.
- Priorização das alternativas candidatas por correspondência de classificações.
- Consulta paginada das alternativas candidatas.
- Possibilidade de cadastrar novas alternativas quando não houver opções adequadas.
- Geração de partidas com seleção dinâmica das respostas (modo tradicional, seção 4.7.1).
- Controle de dificuldade por nível da partida, com pontuação por nível da pergunta.
- Consulta paginada de categorias e níveis de dificuldade para montar a partida.
- API documentada em OpenAPI.
- Registro das perguntas e alternativas apresentadas.
- Registro das respostas e cálculo de pontuação.
- Consulta ao histórico das partidas.

A primeira versão deverá utilizar filtros estruturados e índices no Oracle Database para localizar alternativas reutilizáveis.

A integração com Inteligência Artificial e a busca semântica avançada não serão dependências do MVP, mas deverão ser consideradas nas decisões arquiteturais para permitir sua incorporação futura.

**Escopo atual de implementação:** o foco é a partida tradicional. O cadastro de categorias, perguntas e alternativas é realizado diretamente no banco de dados nesta fase; os endpoints de backoffice serão avaliados posteriormente. A partida personalizada (4.7.2) está documentada, mas não está prevista para implementação agora.

O desenvolvimento deverá seguir uma abordagem orientada por especificações (Specification-Driven Development — SDD), utilizando este documento como referência para as decisões de modelagem, implementação e testes automatizados.

---

---

# 9. DECISÕES EM ABERTO

| # | Tema | Situação |
|---|---|---|
| 1 | **Modelo físico (V3):** colunas para o modo da partida, os critérios de geração aplicados e os snapshots de compatibilidade e dificuldade das alternativas apresentadas | **Resolvido na v1.4** (RNF018; scripts em `docs/db`) |
| 2 | **Desempenho (RF016):** agrupar por nível escolhido na partida (implementação atual) ou por nível original da pergunta | Pendente de confirmação |
| 3 | **RN063:** a regra "prevalece o nível escolhido" vale apenas quando a cota é insuficiente para dividir os níveis, ou também nos arredondamentos (inclusive na partida tradicional) | Pendente de confirmação |
| 4 | **Parâmetros assumidos:** quantidade padrão (10) e máxima (30) de perguntas por partida tradicional | A validar |
| 5 | Cadastro de usuários e autenticação (RNF016, seção 7.6) | Planejado |
| 6 | Cancelamento de partida (o status existe no banco, sem funcionalidade exposta) | Não definido |
| 7 | Repetição de perguntas entre partidas do mesmo jogador | Sem controle atual |
| 8 | Alternativas com texto idêntico na mesma pergunta (RN035 considera apenas a identidade da alternativa) | Sem controle atual |
| 9 | Partida personalizada: registrar as cotas e os pesos por categoria apenas nos critérios (JSON) ou também em uma tabela relacional própria | A decidir na implementação do modo |

---

**Fim da especificação — SPEC-001 v1.6**
---
