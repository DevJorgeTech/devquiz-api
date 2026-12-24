# API do jogador (consumida pelo frontend)

Base: `/api`. JSON. Erros no formato RFC 9457 (`ProblemDetail`: `status`, `title`, `detail`). Erros de validacao incluem
`erros[]` com `campo` e `mensagem`; erros inesperados retornam mensagem generica e `correlationId` para
correlacionar com o log, sem expor detalhes internos.

**Documentação interativa (Swagger):** <http://localhost:8080/swagger-ui.html> · contrato OpenAPI em
<http://localhost:8080/v3/api-docs>. Para desativar (ex.: produção): `DEVQUIZ_SWAGGER_ENABLED=false`.

> **Identificação do usuário (temporária):** enquanto não há autenticação, o `usuarioId` é enviado
> no corpo/URL. Ele será substituído pelo usuário autenticado com o Spring Security. Até lá, esta API
> não deve ser exposta publicamente.

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/categorias?page=0&size=20` | Categorias ativas, paginadas (ordem alfabética; máx. 50 por página; cache por paginação normalizada) |
| GET | `/api/niveis-dificuldade` | Níveis ativos com pontos por acerto (com cache local) |
| GET | `/api/modos-jogo` | Modos de jogo disponíveis (com cache local) |
| POST | `/api/partidas` | Inicia partida e devolve as perguntas |
| GET | `/api/partidas/{partidaId}` | Estado da partida (retomar / revisar) |
| POST | `/api/partidas/{partidaId}/perguntas/{partidaPerguntaId}/resposta` | Responde uma pergunta |
| POST | `/api/partidas/{partidaId}/finalizar` | Encerra antes de responder tudo |
| GET | `/api/usuarios/{usuarioId}/partidas?page=0&size=10` | Histórico paginado (máx. 50 por página) |
| GET | `/api/usuarios/{usuarioId}/desempenho` | Desempenho por categoria e nível |

Cada categoria inclui `icone`, um identificador namespaced no formato `colecao:slug` (por exemplo, `simple-icons:java`) que o frontend resolve no fornecedor de ícones. O campo pode ser nulo para categorias ainda sem ícone; a API não transfere URLs nem arquivos de imagem.

## Paginação

Listagens paginadas (`/api/categorias`, `/api/usuarios/{id}/partidas`) aceitam `page` (base 0) e `size`, e
respondem com:

```json
{ "conteudo": [ ... ], "pagina": 0, "tamanho": 20, "totalElementos": 135, "totalPaginas": 7 }
```

`size` é limitado a 50 no servidor (valores maiores são reduzidos; menores que 1 viram 1). A paginação
é feita no banco (`OFFSET ... FETCH NEXT`), nunca em memória.

## Fluxo

1. `GET /api/categorias` (paginado) e `GET /api/niveis-dificuldade` para montar a tela de início.
2. `POST /api/partidas`:
   ```json
   {
     "modo": "TRADICIONAL",
     "usuarioId": 1,
     "nivelDificuldadeId": 2,
     "parametros": { "categoriaId": 1, "quantidadePerguntas": 5 }
   }
   ```
   `modo` é obrigatório (hoje, o único valor aceito é `TRADICIONAL`). Requisições sem `modo` ou com `modo: null` são rejeitadas com HTTP 400.
   `categoriaId` é **obrigatório no modo tradicional**, em que toda partida tem exatamente uma categoria.
   `quantidadePerguntas` omitido = padrão (10). Os parâmetros específicos ficam dentro de `parametros`;
   o campo `modo` seleciona o subtipo JSON correspondente. Não há valor padrão nem fallback quando o campo é omitido.
   Resposta `201` com `perguntas[]`, cada uma com `alternativas[]` já embaralhadas e **sem** indicar a correta.
3. Para cada pergunta, `POST .../perguntas/{id}/resposta` com `{ "alternativaId": 123 }`. Resposta `201`:
   ```json
   {
     "resultado": { "partidaPerguntaId": 10, "alternativaSelecionadaId": 123, "correta": true,
                    "pontosObtidos": 20.00, "alternativaCorretaId": 123, "dataResposta": "..." },
     "pontuacaoTotal": 20.00, "perguntasRespondidas": 1, "totalPerguntas": 5,
     "partidaFinalizada": false, "statusPartida": "EM_ANDAMENTO"
   }
   ```
   Ao responder a última pergunta a partida é finalizada automaticamente.
4. `GET /api/partidas/{id}` devolve o mesmo formato do passo 2; `resposta` só vem preenchida nas perguntas já respondidas.

## Códigos de erro

| Status | Quando |
|---|---|
| 400 | Corpo inválido (campo obrigatório ausente, `modo` desconhecido, `parametros` ausente, `categoriaId` ausente no modo tradicional, `quantidadePerguntas < 1`); erros de Bean Validation incluem `erros[]` |
| 404 | Usuário, nível, categoria, partida ou pergunta inexistente |
| 409 | Pergunta já respondida (RN036); partida já encerrada (RN039) |
| 422 | Usuário/nível/categoria inativo; alternativa fora das opções apresentadas (RN043); perguntas ou distratores insuficientes para os critérios (partida não criada); quantidade acima do máximo |

Exemplo de erro de validação (HTTP 400):

```json
{
  "title": "Erro de validação",
  "status": 400,
  "detail": "Existem campos inválidos na requisição.",
  "erros": [
    { "campo": "parametros.quantidadePerguntas", "mensagem": "must be greater than or equal to 1" }
  ]
}
```

Erros inesperados (HTTP 500) retornam uma mensagem genérica e `correlationId`; a causa completa fica somente no log.

## Regras aplicadas na geração

Matriz do nível escolhido para a partida (parâmetros iniciais do MVP, a calibrar):

| Partida | Perguntas sorteadas | Distratores: dificuldade | Distratores: compatibilidade |
|---|---|---|---|
| Fácil | só Fácil | 0 a 40 | 50 a 75 |
| Média | só Médio | 30 a 75 | 75 a 90 |
| Difícil | 40% Médio + 60% Difícil | 60 a 100 | 85 a 100 |

- Limites inclusivos. A proporção é calculada pelo back-end (método dos maiores restos: 10 perguntas = 4 + 6;
  7 = 3 + 4) e as perguntas de níveis diferentes são misturadas na ordem de apresentação.
- Cada pergunta tem 5 opções: 1 correta, sorteada entre as cadastradas como corretas (RN028), e 4 incorretas
  sorteadas entre as que atendem **às duas** faixas do nível da partida. Ordem embaralhada (RN031).
- Só perguntas ativas (RN006) e alternativas ativas já associadas à pergunta (RN007, seção 4.2.3).
- A elegibilidade é decidida **no banco** em uma única consulta por nível: ativa, do nível e da categoria da
  partida, com ao menos 1 correta e 4 distratores dentro das faixas (RN034). Só então as perguntas são sorteadas.
  Se não for possível
  completar a quantidade de **algum** nível, a partida **não é criada** (`422` com a mensagem indicando o nível
  e quantas perguntas faltam).
- **Pontuação** ao acertar = pontos do nível **original da pergunta** (Fácil 10, Médio 20, Difícil 30), independente
  do nível da partida. Uma pergunta Média numa partida Difícil vale 20.
- O nível da partida não altera o nível cadastrado da pergunta.
- Snapshots de enunciado, nível, pontos e das opções apresentadas preservam o histórico (RN041/RN042).

## Configuração

`devquiz.partida.alternativas-por-pergunta` (5), `devquiz.partida.perguntas-padrao` (10),
`devquiz.partida.perguntas-maximo` (30), `devquiz.cors.allowed-origin-patterns`.

## Modo de jogo

- `modo` (obrigatório em `POST /api/partidas`): hoje apenas `TRADICIONAL`. Campo ausente, nulo ou valor desconhecido retorna 400.
- A resposta da partida e as linhas do histórico trazem o `modo` (código, por exemplo `TRADICIONAL`).
- `GET /api/modos-jogo` devolve `codigo`, `nome` e `descricao` de cada modo disponível; `codigo` é o valor de `modo`
  em `POST /api/partidas`. O resultado fica em cache (Caffeine, TTL de 1 hora em `devquiz.cache.caches.modos-jogo`); mudanças
  na tabela de modos aparecem após o TTL.
- Detalhes da arquitetura e de como incluir novos modos: [`MODOS_DE_JOGO.md`](MODOS_DE_JOGO.md).
- O frontend ainda não existe; o contrato pode ser ajustado livremente até haver um cliente.


## Cache dos catálogos

Os três catálogos usam cache local Caffeine. `modos-jogo` mantém TTL de 1 hora; `categorias` e
`niveis-dificuldade` mantêm TTL de 10 minutos. Os valores são configurados em
`devquiz.cache.caches` no `application.yml`. O cache de categorias normaliza `page` (mínimo 0) e
`size` (mínimo 1 e máximo 50) antes de formar a chave; requisições equivalentes compartilham a mesma entrada.
Como os cadastros são feitos diretamente no banco nesta fase, alterações podem levar até o TTL do catálogo
para aparecerem. O cache é local a cada instância da aplicação.
