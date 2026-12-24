# Registro de decisões — DevQuiz

Complementa a Spec. Cada decisão fechada entra aqui; a próxima revisão da Spec parte deste registro.
Spec vigente: [`SPEC-001_DevQuiz_Spec_v1.6.md`](SPEC-001_DevQuiz_Spec_v1.6.md). Guia de extensão: [`MODOS_DE_JOGO.md`](MODOS_DE_JOGO.md).

**Status:** Vigente (já aplicada à partida tradicional) · Planejada (documentada, não implementar agora) · Pendente

| # | Período | Decisão | Spec | Status |
|---|---|---|---|---|
| D01 | 11/2026 | Backend em Java 25 com Spring Boot; banco Oracle | 1.2 | Vigente |
| D02 | 11/2026 | A partida registra o nível de dificuldade escolhido (DDL V2) | RF011, 6 | Vigente |
| D03 | 11/2026 | Pontuação por acerto: Fácil 10, Médio 20, Difícil 30, pelo nível **original** da pergunta | 4.4.3, RN050 | Vigente |
| D04 | 11/2026 | Nomes dos níveis com acento no banco (Fácil, Médio, Difícil); identificadores Java sem acento (`FACIL`, `MEDIO`, `DIFICIL`) | 4.4 | Vigente |
| D05 | 11/2026 | Perfis `ADMIN`/`JOGADOR` e Spring Security ficam para a próxima evolução do modelo, fora da V2 do banco | 7.6 | Planejada |
| D06 | 11/2026 | Endpoints administrativos não podem ficar públicos em produção | RNF015 | Vigente |
| D07 | 11/2026 | Cadastros (categorias, perguntas, alternativas) feitos direto no banco nesta fase; sem endpoints de backoffice | 8 | Vigente |
| D08 | 11/2026 | 5 alternativas por pergunta: 1 correta e 4 incorretas | RN051 | Vigente |
| D09 | 11/2026 | Matriz da partida: Fácil → perguntas Fáceis; Médio → Médias; Difícil → 40% Médias + 60% Difíceis | 4.4.2, RN046 | Vigente |
| D10 | 11/2026 | Faixas dos distratores: Fácil comp. 50–75 / dif. 0–40; Médio 75–90 / 30–75; Difícil 85–100 / 60–100. Estritas, limites inclusivos | 4.4.1, RN047 | Vigente |
| D11 | 11/2026 | Faltando perguntas ou distratores, a partida não é criada (422), sem completar com alternativas fora das faixas | RN054 | Vigente |
| D12 | 11/2026 | Toda partida tradicional tem exatamente uma categoria (campo `categoriaId`) | RN052 | Vigente |
| D13 | 11/2026 | Categorias listadas com paginação no banco; página máxima de 50 itens | RNF013 | Vigente |
| D14 | 11/2026 | API documentada em OpenAPI/Swagger (springdoc 3.1.0); desativável com `DEVQUIZ_SWAGGER_ENABLED=false` | RNF014 | Vigente |
| D15 | 11/2026 | Geração por Strategy + Factory (`GeradorDePartida`); `PartidaService` orquestra e concentra as regras de resposta | ARQ012, ARQ013, 5.3 | Vigente |
| D16 | 11/2026 | Elegibilidade das perguntas decidida no banco, em consulta única por nível | ARQ011, RN053 | Vigente |
| D17 | 11/2026 | Partida personalizada: 2 a 5 categorias, 10 a 30 perguntas, escolhidas pelo jogador | RN057, RN058 | Planejada |
| D18 | 11/2026 | Partida personalizada: pesos relativos inteiros ou divisão igual; sobras sorteadas | RN059–RN061 | Planejada |
| D19 | 11/2026 | Partida personalizada: nível aplicado por categoria; mínimo de uma pergunta válida por categoria; cota insuficiente → prevalece o nível escolhido | RN062, RN063 | Planejada |
| D20 | 11/2026 | Partida personalizada: falta de perguntas numa categoria falha informando qual categoria | RN065 | Planejada |
| D21 | 11/2026 | Por ora, foco 100% na partida tradicional; a personalizada é apenas documentada | 4.7.2, 8 | Vigente |
| D22 | 11/2026 | Identificação do usuário (`usuarioId`) é temporária até existir autenticação; a API não deve ser exposta publicamente | RNF016 | Vigente |
| D23 | 11/2026 | O frontend ainda não existe: o contrato da API pode ser ajustado sem preocupação com compatibilidade (vale até haver um cliente) | — | Vigente |
| D24 | 11/2026 | `POST /api/partidas` recebe o `modo` (opcional, padrão `TRADICIONAL`); a partida e o histórico informam o modo; modo desconhecido retorna 400 | RF031 | Substituída por D38 |
| D25 | 11/2026 | Preparação inicial para novos modos: parâmetros em hierarquia selada e validação por `switch` exaustivo | ARQ014 | Substituída por D35 |
| D26 | 11/2026 | Componentes de geração independentes do modo e reutilizáveis: `SelecionadorDePerguntas`, `MontadorDePergunta`, `MontadorDePartida` | ARQ015, 5.3 | Vigente |
| D27 | 11/2026 | Banco V3: tabela `MODO_PARTIDA` e `PARTIDA.ID_MODO_PARTIDA`; `PARTIDA.DS_CRITERIOS_SELECAO` (JSON versionado); snapshots de compatibilidade e dificuldade das alternativas apresentadas. Migração V2→V3 (ainda não aplicada na data desta decisão), sem retrocompatibilidade com a versão anterior da aplicação | RNF018 | Vigente |
| D28 | 11/2026 | Modos de jogo normalizados em tabela (chave substituta e FK em `PARTIDA`, mesmo molde de `NIVEL_DIFICULDADE`); um novo modo entra por `INSERT`, sem `ALTER`. O modo só é oferecido se a aplicação tiver estratégias de validação e geração | RF032, 6 | Vigente |
| D29 | 11/2026 | A obrigatoriedade de `categoriaId` é validada por modo no serviço (HTTP 400), e não mais por Bean Validation global | RF031 | Vigente |
| D30 | 11/2026 | A mensagem de falta de perguntas informa categoria, nível da pergunta, nível da partida e quantidades necessária e disponível | RN054, RN065 | Vigente |
| D31 | 11/2026 | Catálogo `GET /api/modos-jogo` com cache local Caffeine (ttl de 1h, configurável); a criação de partida consulta o banco, sem usar o cache | RF032, RNF019 | Vigente |
| D32 | 11/2026 | Toda chave de cache do projeto é declarada no `application.yml` com o seu ttl; os nomes ficam em `CacheNomes`; a aplicação não sobe e o build falha se faltar declaração | RNF019 | Vigente |
| D33 | 12/2026 | Validação comum (modo, usuário e nível ativos) centralizada no `PartidaService`; Strategy + Factory validam apenas regras específicas da modalidade e preparam os parâmetros de geração, separadas da Strategy + Factory de geração | ARQ014 | Vigente |
| D34 | 12/2026 | Catálogos de categorias e níveis de dificuldade usam cache local Caffeine; categorias usam chave composta pela paginação normalizada | RNF019 | Vigente |
| D35 | 12/2026 | Validação por modalidade usa Strategy + Factory, independente da geração; na inicialização, todo valor de `ModoJogo` deve possuir estratégia de validação e de geração | ARQ014 | Vigente |
| D36 | 12/2026 | Cache de categorias e níveis usa TTL de 10 minutos; modos mantém 1 hora. Categorias normalizam página (mín. 0) e tamanho (1–50) antes de formar a chave | RNF019 | Vigente |
| D37 | 12/2026 | `POST /api/partidas` usa `parametros` polimórfico, discriminado por `modo`; compatibilidade com o corpo plano e acessores legados foi removida | RF031, ARQ014 | Vigente |
| D38 | 12/2026 | `modo` é obrigatório em `POST /api/partidas`; campo ausente ou nulo é rejeitado e não existe fallback para `TRADICIONAL` | RF031 | Vigente |
| D39 | 12/2026 | Categoria expõe `icone` no catálogo; o campo armazena somente o identificador namespaced `colecao:slug` para resolução no fornecedor pelo frontend, nunca URL ou arquivo | — | Vigente |
| P01 | — | ~~V3 do banco: modo da partida, critérios aplicados e snapshots de scores~~ | 9 | **Resolvida** (D27) |
| P02 | — | Desempenho (RF016): nível escolhido na partida (atual) ou nível original da pergunta | 9 | Pendente |
| P03 | — | Abrangência da regra "prevalece o nível escolhido" (RN063), inclusive na partida tradicional | 9 | Pendente |
| P04 | — | Confirmar parâmetros assumidos: padrão 10 e máximo 30 perguntas | 9 | Pendente |
| P05 | — | Partida personalizada: registrar cotas e pesos por categoria só no JSON de critérios ou também em tabela relacional própria | 9 | A decidir na implementação |
