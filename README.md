# DevQuiz

Aplicação de perguntas e respostas para fixação de conhecimentos técnicos (SPEC-001 v1.6).

## Stack

- Java 25
- Spring Boot 4.1.x (Spring Framework 7, Hibernate 7)
- Spring Web MVC, Spring Data JPA, Validation
- Oracle Database 12c+ (driver `ojdbc11`)
- Swagger UI / OpenAPI (springdoc 3.1.0)
- Lombok e DevTools (desenvolvimento)

## Como executar

1. Crie o schema e as tabelas executando, conectado ao usuário `DEVQUIZ`:
   - `docs/db/01_devquiz_ddl_inicial_v6.sql` (instalação nova)
   - Banco existente: consulte o [procedimento de migração](docs/db/migracao/assuntos_v4/README.md). Os scripts V4 de migração são específicos para a base local diagnosticada.
   - `docs/db/02_devquiz_seed_nivel_dificuldade.sql` (Fácil = 10, Médio = 20, Difícil = 30; executar em UTF-8)
   - `docs/db/03_devquiz_seed_modo_partida.sql` (modo `TRADICIONAL`; **não** executar em banco migrado, pois a migração já o cria)
   - `docs/db/05_dev_dados_exemplo_v6.sql` (opcional, só desenvolvimento)
2. Configure a conexão por variáveis de ambiente (ver `application.yml`):

   ```
   DEVQUIZ_DB_URL=jdbc:oracle:thin:@//localhost:1521/FREEPDB1
   DEVQUIZ_DB_USER=DEVQUIZ
   DEVQUIZ_DB_PASSWORD=...
   ```
3. `mvn spring-boot:run`
4. Documentação interativa da API:
   - Swagger UI: <http://localhost:8080/swagger-ui.html>
   - Contrato OpenAPI (JSON): <http://localhost:8080/v3/api-docs>

   Em produção, desative com `DEVQUIZ_SWAGGER_ENABLED=false`.

O Hibernate **não** altera o banco (`ddl-auto=none`); o DDL em `docs/db` é a fonte da verdade.

## Estrutura

```
br.com.devquiz
├── DevQuizApplication
├── entity           14 entidades mapeadas a partir do DDL
│   ├── base         EntidadeCriacao, EntidadeAuditavel (DT_CRIACAO / DT_ATUALIZACAO)
│   ├── converter    NumeroBooleanoConverter (Boolean <-> NUMBER(1))
│   └── enums        StatusPartida, ModoJogo, NivelDificuldadeTipo (FACIL, MEDIO, DIFICIL)
├── repository       Spring Data JPA
├── validacao        Validação específica por modo (Strategy + Factory) e consistência na inicialização
├── geracao          Geração de partidas (Strategy + Factory) e componentes compartilhados
├── selecao          Seleção de distratores e distribuição de perguntas (sem dependência das entidades)
├── service          PartidaService (orquestração e respostas), CatalogoService, DesempenhoService
├── controller       API do jogador (documentada com OpenAPI)
├── dto              Requests/responses (records)
├── exception        Exceções e tratamento global (ProblemDetail)
└── config           Propriedades de partida, CORS, aleatoriedade, OpenAPI
```

## Geração de partidas (Strategy + Factory)

```
PartidaController
      │
PartidaService.iniciar()        valida modo/usuario/nivel comuns; orquestra validacao especifica -> gera -> persiste
      │
EstrategiaValidacaoFactory       seleciona a Strategy de validacao conforme ModoJogo
      │
EstrategiaValidacaoParametrosPartida
      └── EstrategiaValidacaoTradicional   valida categoria/quantidade e monta ParametrosGeracaoTradicional
      │
GeradorDePartida                único ponto de geração
      │  obter(modo)
EstrategiaGeracaoFactory        registra as estratégias descobertas pelo Spring (1 por ModoJogo)
      │
EstrategiaGeracaoPartida        Strategy
      └── GeracaoPartidaTradicional     decide QUANTAS perguntas de cada nível (ex.: Difícil = 40/60)
                │
                ├── SelecionadorDePerguntas   elegíveis no banco -> sorteio -> monta; falha sem partida incompleta
                │       └── MontadorDePergunta    1 correta + 4 distratores nas faixas + snapshots (com scores)
                └── MontadorDePartida         mistura, numera e registra modo e critérios aplicados
```

- `modo` é obrigatório em `POST /api/partidas`; não existe modo padrão. Hoje existe apenas `TRADICIONAL`.
- Os componentes de seleção e montagem **independem do modo** e são reutilizados por qualquer estratégia.
- A elegibilidade das perguntas é decidida no banco por `PerguntaRepository.findIdsElegiveis`.
- Cada partida grava o modo e os critérios aplicados (`CriteriosSelecao`, JSON versionado), além dos
  scores de cada alternativa apresentada.
- A hierarquia de parâmetros é selada. A validação e a geração usam Strategies e Factories independentes,
  cada uma com responsabilidade própria. Passo a passo em [`docs/MODOS_DE_JOGO.md`](docs/MODOS_DE_JOGO.md).

## Cache (Caffeine)

Cache local Caffeine para catálogos que mudam raramente: modos de jogo, categorias e níveis de dificuldade.

**Regra do projeto:** toda chave de cache deve ser declarada no `application.yml`, com o seu `ttl`:

```yaml
devquiz:
  cache:
    caches:
      modos-jogo:
        ttl: 1h
        maximum-size: 100
      categorias:
        ttl: 10m
        maximum-size: 500
      niveis-dificuldade:
        ttl: 10m
        maximum-size: 100
```

- Os nomes ficam em `config/CacheNomes.java`; usar `@Cacheable(cacheNames = CacheNomes.X)`.
- A aplicação **não sobe** se um nome de `CacheNomes.TODOS` não estiver declarado com `ttl` positivo, e o
  teste `CachesDeclaradosNoYmlTest` garante a mesma regra no build.
- Um nome não declarado nunca cria cache implícito (sem expiração): a chamada falha.
- `GET /api/categorias` normaliza `page` (mínimo 0) e `size` (entre 1 e 50) antes de formar a chave; parâmetros equivalentes compartilham entrada.
- Modos usam TTL de 1h; categorias e níveis usam TTL de 10m. Alterações em `CATEGORIA`, `NIVEL_DIFICULDADE` e `MODO_PARTIDA` aparecem após o TTL (ou ao reiniciar).
- A criação de partida **não** usa o cache: consulta o banco, para respeitar a situação atual do modo.

## Decisões de mapeamento

- Flags `FL_*` (`NUMBER(1)`) → `Boolean`, via conversor `autoApply`.
- IDs → `GenerationType.IDENTITY` (colunas `GENERATED BY DEFAULT AS IDENTITY`).
- `DS_*` do tipo CLOB → `String` com `@Lob`.
- Scores e pontos → `BigDecimal`.
- Datas → `LocalDateTime`, preenchidas em `@PrePersist` / `@PreUpdate`.
- Todas as associações `@ManyToOne` são `LAZY`.
- `Alternativa` não tem coleção inversa de perguntas (evita carregar a base global; RNF011/RNF012).
- As FKs compostas de `PARTIDA_PERGUNTA` e `RESPOSTA_PARTIDA` são garantidas pelo banco; no JPA
  as associações são simples.

## Níveis de dificuldade

- No banco: `Fácil`, `Médio`, `Difícil` (com acentuação) em `NIVEL_DIFICULDADE.NM_NIVEL`.
- No Java: enum `NivelDificuldadeTipo` (`FACIL`, `MEDIO`, `DIFICIL`); `NivelDificuldade.tipo()` faz a ponte.
  O enum concentra os critérios de cada nível de partida (composição das perguntas e faixas dos distratores).
- Pontuação (10 / 20 / 30) concedida ao acertar, pelo nível original da `PERGUNTA`, nunca pelo nível da partida.
- Matriz de seleção e regras completas: `docs/API.md`.

## Pendências planejadas

- **Perfis `ADMIN` e `JOGADOR` + Spring Security:** ficam para a próxima evolução do modelo (fora da V2 do banco).
- **Restrição de segurança:** os endpoints administrativos não podem ficar públicos em produção. Até a
  autenticação existir, nenhum ambiente de produção deve expor a API administrativa.

## Banco de dados (V6)

| Versão | Alteração |
|---|---|
| V6 | `PERGUNTA` referencia apenas `ASSUNTO`. A categoria é obtida por `ASSUNTO.ID_CATEGORIA`. As tabelas temporárias foram retiradas. |
| V5 | Retirada de `PERGUNTA_ASSUNTO`, `TAG`, `PERGUNTA_TAG` e `ALTERNATIVA_TAG`. |
| V4 | `ASSUNTO` pertence a uma categoria; `PERGUNTA` possui um assunto obrigatório, da mesma categoria. A associação antiga `PERGUNTA_ASSUNTO` permanece durante a migração. |
| V2 | `PARTIDA.ID_NIVEL_DIFICULDADE` (`NOT NULL`, FK `FK_PARTIDA_NIVEL`): nível escolhido para a partida. Independe do nível geral de cada `PERGUNTA`, que continua definindo a pontuação por acerto. |
| V3 | Tabela `MODO_PARTIDA` (modos de jogo) e `PARTIDA.ID_MODO_PARTIDA` (FK); `PARTIDA.DS_CRITERIOS_SELECAO` (JSON versionado com os critérios aplicados); `PARTIDA_PERGUNTA_ALTERNATIVA.NR_COMPATIBILIDADE_SNAPSHOT` e `NR_DIFICULDADE_SNAPSHOT`. |

- Instalação nova: `docs/db/01_devquiz_ddl_inicial_v6.sql`.
- Normalização V6: [relatório](docs/RELATORIO_NORMALIZACAO_CATEGORIA_V6_2026-12-23.md).
- Retirada V5: [relatório](docs/RELATORIO_RETIRADA_LEGADO_TAGS_V5_2026-12-23.md).
- Banco local diagnosticado na V3: seguir o [procedimento V4](docs/db/migracao/assuntos_v4/README.md) após ensaio em cópia e autorização de execução.
- Banco na V2: `docs/db/migracao/migracao_v2_para_v3.sql` (retrocompatível, com reversão comentada).
- A V2 completa está preservada em `docs/db/historico/`.
- Um novo modo entra por `INSERT` em `MODO_PARTIDA`, sem `ALTER`; a linha só é oferecida pelo catálogo se a aplicação tiver estratégias de validação e geração do modo. A aplicação não sobe se faltar qualquer uma.
- A V3 não é compatível com a versão anterior da aplicação (`PARTIDA` passa a exigir `ID_MODO_PARTIDA`): aplique a migração junto com esta versão.
- Partidas anteriores à V3 ficam com `DS_CRITERIOS_SELECAO` e os scores nulos.

## Regras que ainda dependem da camada de serviço

Conforme as observações do DDL e a SPEC: RN002 (ao menos uma alternativa correta por pergunta),
`FL_CORRETA = 1` na alternativa sorteada, consistência entre snapshots, respostas e pontuação.

## Documentação

- Swagger UI (`/swagger-ui.html`) — contrato interativo da API
- `docs/API.md` — endpoints do jogador, fluxo e códigos de erro

- `docs/SPEC-001_DevQuiz_Spec_v1.6.md` — especificação vigente (as versões anteriores estão preservadas em `docs/historico/`)
- `docs/DECISOES.md` — registro de decisões e itens pendentes
- `docs/db/`


### Contrato atual de início de partida

`POST /api/partidas` recebe os parâmetros específicos no objeto `parametros`, discriminado pelo campo externo `modo`. Para o modo tradicional: `{"modo":"TRADICIONAL","usuarioId":1,"nivelDificuldadeId":2,"parametros":{"categoriaId":1,"quantidadePerguntas":10}}`. O formato plano legado foi removido. O campo `modo` é obrigatório e não há fallback automático para `TRADICIONAL`.

Os catálogos usam Caffeine local: modos com TTL de 1 hora; categorias e níveis com TTL de 10 minutos. A chave de cache das categorias usa os parâmetros de paginação normalizados.

## Testes

A matriz de cobertura, o mapeamento das Strategies e os limites conhecidos da suíte estão documentados em [`docs/TESTES.md`](docs/TESTES.md). Execute `mvn clean install` com JDK 25 para validar compilação e testes.
