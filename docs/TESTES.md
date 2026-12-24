# Estratégia e matriz de testes — DevQuiz

## Objetivo

Manter os testes alinhados às responsabilidades implementadas. Testes unitários protegem regras dos serviços, estratégias e componentes de domínio; testes MVC protegem o contrato HTTP; testes de configuração verificam integrações transversais como CORS.

## Estratégias atualmente implementadas

O projeto implementa somente o modo de jogo `TRADICIONAL`. Não há, nesta versão, Strategies concretas de modo rápido, temático ou misto.

| Componente | Teste | Responsabilidade protegida |
|---|---|---|
| `EstrategiaValidacaoTradicional` | `EstrategiaValidacaoTradicionalTest` | Tipo de parâmetros, categoria obrigatória/ativa, quantidade padrão e limite |
| `EstrategiaValidacaoFactory` | `EstrategiaValidacaoFactoryTest` | Registro, duplicidade e resolução da estratégia |
| `GeracaoPartidaTradicional` | `GeracaoPartidaTradicionalTest` | Fluxo de geração tradicional e parâmetros |
| `EstrategiaGeracaoFactory` | `EstrategiaGeracaoFactoryTest` | Registro e resolução das estratégias de geração |
| `SelecaoPorFaixaDeScore` | `SelecaoPorFaixaDeScoreTest` | Faixas de score por nível de dificuldade |
| `MontadorDePergunta` | `MontadorDePerguntaTest` | Alternativa correta, distratores, quantidade de opções e snapshots |
| `ConsistenciaEstrategiasModoJogo` | `ConsistenciaEstrategiasModoJogoTest` | Coerência entre modos cadastrados e estratégias disponíveis |

Novas modalidades devem incluir, no mínimo, uma Strategy de validação, uma Strategy de geração e testes próprios para os comportamentos específicos, além dos testes das factories e da consistência.

## Serviços

| Serviço/operação | Teste | Cenários principais |
|---|---|---|
| `PartidaService.iniciar` | `PartidaServiceIniciarTest` | Modo obrigatório, validações comuns, estratégia de validação e geração |
| `PartidaService.responder` | `PartidaServiceResponderTest` | Acerto, erro, resposta repetida, partida encerrada, pergunta fora da partida, alternativa não apresentada e finalização automática |
| `PartidaService.finalizar` | `PartidaServiceFinalizarDetalharTest` | Finalização antecipada, idempotência, cancelamento e inexistência |
| `PartidaService.detalhar` | `PartidaServiceFinalizarDetalharTest` | Consulta de partida existente e inexistente |
| `DesempenhoService` | `DesempenhoServiceTest` | Histórico paginado, agregação, percentual, ausência de respostas e usuário inexistente |
| `CatalogoService` | `CatalogoServiceCacheTest`, `CatalogoServiceModosTest` | Catálogo, cache e modos disponíveis |
| `PartidaMapper` | `PartidaMapperTest` | Conversão dos snapshots e apresentação de resultados |
| `Paginacao` | `PaginacaoTest` | Normalização e limites de paginação |

## Camada HTTP

| Controller/configuração | Teste | Cenários principais |
|---|---|---|
| `CatalogoController` | `CatalogoControllerTest` | Endpoint de modos, origem CORS autorizada e preflight |
| `PartidaController` | `PartidaControllerTest` | Registro de resposta, status 201 e validação do corpo |
| `UsuarioPartidaController` | `UsuarioPartidaControllerTest` | Consulta de desempenho e JSON de resposta |
| `ApiExceptionHandler` | `ApiExceptionHandlerTest` | Mapeamento de exceções de negócio, integridade e erro inesperado |

## Como executar

Na raiz do projeto, com JDK 25 configurado:

```bash
mvn clean install
```

Os testes unitários e MVC não devem depender de uma instância Oracle. Os testes de repositório/integração, se adicionados futuramente, devem declarar explicitamente sua infraestrutura e não tornar a suíte unitária dependente do banco local.

## Limites conhecidos da cobertura

- Os testes MVC adicionados cobrem rotas representativas e o contrato HTTP principal, mas não constituem cobertura exaustiva de todos os endpoints e parâmetros de todos os controllers.
- Os testes de CORS exercitam uma origem de desenvolvimento permitida e o preflight de `POST`; a origem não permitida e todos os métodos/headers devem ser acrescentados caso a política CORS seja ampliada.
- As consultas JPQL e os mapeamentos JPA não são validados por testes com banco nesta suíte unitária.
- A Strategy de geração tradicional e as Strategies auxiliares estão testadas; não existem Strategies concretas de outros modos nesta versão.
