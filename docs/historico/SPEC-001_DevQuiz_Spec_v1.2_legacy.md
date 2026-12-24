# ESPECIFICAÇÃO DE REQUISITOS — DEVQUIZ

**Documento:** SPEC-001  
**Versão:** 1.2  
**Projeto:** DevQuiz  
**Status:** Em elaboração  
**Última atualização:** 22/11/2026

---

# 1. VISÃO GERAL DO PROJETO

## 1.1. Objetivo

O DevQuiz será uma aplicação web de perguntas e respostas voltada ao aprendizado e à fixação de conhecimentos técnicos, inspirada no jogo Perguntados.

A plataforma permitirá que os usuários participem de partidas com perguntas organizadas por categorias e assuntos específicos, como Java, Spring Boot, Arquitetura de Software, Banco de Dados, Mensageria e Observabilidade.

O sistema utilizará perguntas de múltipla escolha, com seleção dinâmica das alternativas corretas e incorretas, proporcionando diferentes experiências a cada partida.

A aplicação deverá possuir uma estrutura preparada para futuras evoluções, incluindo mecanismos de recomendação de alternativas e integração com Inteligência Artificial. Essas funcionalidades não serão dependências da primeira versão.

## 1.2. Tecnologias previstas

- **Frontend:** HTML, CSS, JavaScript e Bootstrap.
- **Backend:** Java com Spring Boot.
- **Banco de dados:** Oracle Database.
- **Comunicação:** API REST.
- **Persistência:** Spring Data JPA.

---

# 2. REQUISITOS FUNCIONAIS

- [X] **RF001:** O sistema deverá permitir o cadastro e gerenciamento de categorias de perguntas.
- [X] **RF002:** O sistema deverá permitir o cadastro e gerenciamento de perguntas.
- [X] **RF003:** O sistema deverá permitir o cadastro de alternativas que poderão ser reutilizadas em diferentes perguntas.
- [X] **RF004:** O sistema deverá permitir que uma pergunta possua uma ou mais alternativas classificadas como corretas em seu cadastro.
- [X] **RF005:** Uma mesma alternativa poderá ser considerada correta em uma pergunta e incorreta em outra, conforme seu contexto.
- [X] **RF006:** O sistema deverá permitir definir os scores de compatibilidade e dificuldade de cada alternativa em relação à pergunta.
- [X] **RF007:** O sistema deverá permitir iniciar partidas selecionando perguntas de uma categoria específica ou de diferentes categorias.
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

O sistema deverá possuir três níveis iniciais de dificuldade:

**FÁCIL**

- Compatibilidade dos distratores: preferencialmente entre 50 e 75.
- Dificuldade dos distratores: entre 0 e 40.
- As alternativas incorretas deverão apresentar relação com o contexto da pergunta, mas deverão ser relativamente fáceis de identificar.

**MÉDIO**

- Compatibilidade dos distratores: preferencialmente entre 75 e 90.
- Dificuldade dos distratores: entre 40 e 70.
- As alternativas incorretas deverão apresentar maior proximidade conceitual com o assunto, exigindo conhecimento mais aprofundado.

**DIFÍCIL**

- Compatibilidade dos distratores: preferencialmente entre 90 e 100.
- Dificuldade dos distratores: entre 70 e 100.
- As alternativas incorretas deverão apresentar elevada semelhança conceitual com as corretas, exigindo maior domínio do assunto.

**Observações:**

As faixas apresentadas são parâmetros iniciais para a seleção dos distratores e poderão ser ajustadas conforme a evolução do projeto e os resultados obtidos nas partidas.

A dificuldade geral da pergunta deverá ser independente da dificuldade individual das alternativas.

Os scores representam critérios de classificação e seleção, não probabilidades matemáticas de acerto.

## 4.5. Geração das partidas

- [X] **RN027:** Cada pergunta apresentada em uma partida deverá possuir exatamente uma alternativa definida como correta para aquela rodada.
- [X] **RN028:** A alternativa correta deverá ser selecionada aleatoriamente entre as alternativas verdadeiras associadas à pergunta.
- [X] **RN029:** As alternativas incorretas deverão ser selecionadas considerando os scores de compatibilidade e dificuldade.
- [X] **RN030:** O sistema deverá evitar a apresentação de alternativas incorretas com baixa compatibilidade quando existirem opções mais adequadas.
- [X] **RN031:** A ordem das alternativas deverá ser aleatória.
- [X] **RN032:** O sistema deverá registrar a alternativa correta definida para cada pergunta da partida.
- [X] **RN033:** O sistema deverá registrar todas as alternativas efetivamente apresentadas ao jogador.
- [X] **RN034:** O mecanismo de seleção deverá considerar a disponibilidade de alternativas suficientes para compor as opções da pergunta.
- [X] **RN035:** O sistema deverá impedir que uma mesma alternativa seja apresentada mais de uma vez na mesma pergunta de uma partida.

## 4.6. Respostas e pontuação

- [X] **RN036:** Cada pergunta deverá permitir apenas uma resposta por partida.
- [X] **RN037:** A resposta deverá ser comparada com a alternativa definida como correta naquela rodada.
- [X] **RN038:** Uma resposta deverá ser identificada como correta ou incorreta.
- [X] **RN039:** Uma partida finalizada não poderá receber novas respostas.
- [X] **RN040:** A pontuação da partida deverá considerar a quantidade de respostas corretas e o nível de dificuldade das respectivas perguntas, atribuindo pontuações diferenciadas conforme a complexidade.
- [X] **RN041:** O histórico deverá preservar as respostas realizadas, independentemente de alterações posteriores no cadastro das perguntas e alternativas.
- [X] **RN042:** O sistema deverá preservar o conteúdo textual da pergunta e das alternativas efetivamente apresentadas em cada partida.
- [X] **RN043:** A alternativa selecionada pelo jogador deverá obrigatoriamente pertencer ao conjunto de alternativas apresentado naquela pergunta.
- [X] **RN044:** A alternativa definida como correta para a rodada deverá obrigatoriamente pertencer ao conjunto de alternativas apresentado ao jogador.
- [X] **RN045:** O sistema deverá utilizar critérios de pontuação previamente definidos para cada nível de dificuldade, garantindo que perguntas mais difíceis concedam maior pontuação quando respondidas corretamente.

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
10. **PARTIDA:** representa uma sessão de jogo realizada por um usuário.
11. **PARTIDA_PERGUNTA:** registra as perguntas utilizadas em cada partida e a alternativa definida como correta naquela rodada.
12. **PARTIDA_PERGUNTA_ALTERNATIVA:** registra todas as alternativas apresentadas em cada pergunta de uma partida.
13. **RESPOSTA_PARTIDA:** registra a alternativa selecionada pelo jogador e o resultado obtido.

## 6.1. Relacionamentos conceituais

- Uma categoria poderá possuir diversas perguntas.
- Uma pergunta poderá possuir diversas alternativas por meio de PERGUNTA_ALTERNATIVA.
- Uma alternativa poderá estar associada a diversas perguntas.
- Uma pergunta poderá possuir diversos assuntos.
- Uma alternativa poderá possuir diversos assuntos.
- Uma pergunta poderá possuir diversas tags por meio de PERGUNTA_TAG.
- Uma alternativa poderá possuir diversas tags por meio de ALTERNATIVA_TAG.
- Um usuário poderá possuir diversas partidas.
- Uma partida poderá possuir diversas perguntas.
- Uma pergunta de uma partida poderá possuir diversas alternativas apresentadas.
- Uma pergunta de uma partida poderá possuir no máximo uma resposta registrada pelo jogador.

## 6.2. Considerações sobre integridade histórica

O histórico das partidas deverá preservar os conteúdos efetivamente apresentados ao jogador.

Portanto, o modelo lógico deverá considerar mecanismos para armazenar cópias dos enunciados e das alternativas apresentados, evitando que alterações posteriores nos cadastros modifiquem a interpretação de partidas antigas.

Também deverá garantir que a alternativa selecionada pelo jogador e a alternativa definida como correta pertençam ao conjunto de opções daquela ocorrência da pergunta.

A estrutura definitiva será estabelecida durante a elaboração do modelo lógico e físico do banco de dados.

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
- Geração de partidas com seleção dinâmica das respostas.
- Controle de dificuldade.
- Registro das perguntas e alternativas apresentadas.
- Registro das respostas e cálculo de pontuação.
- Consulta ao histórico das partidas.

A primeira versão deverá utilizar filtros estruturados e índices no Oracle Database para localizar alternativas reutilizáveis.

A integração com Inteligência Artificial e a busca semântica avançada não serão dependências do MVP, mas deverão ser consideradas nas decisões arquiteturais para permitir sua incorporação futura.

O desenvolvimento deverá seguir uma abordagem orientada por especificações (Specification-Driven Development — SDD), utilizando este documento como referência para as decisões de modelagem, implementação e testes automatizados.

---

**Fim da especificação — SPEC-001 v1.2**
---

> **Nota de alinhamento (nov/2026):** a matriz de níveis de partida (composição de perguntas e faixas de
> distratores) e a regra de 5 alternativas por pergunta foram atualizadas por decisão de produto e substituem
> o que estiver divergente na seção 4.4. Detalhes em `docs/API.md`. Esta nota deve ser incorporada à Spec oficial.
