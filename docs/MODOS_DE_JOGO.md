# Modos de jogo — organização da geração e como incluir um novo modo

> Este documento descreve a **preparação** da arquitetura para novos modos. Hoje existe apenas o modo
> `TRADICIONAL`. Nenhuma regra ou método de outro modo está implementado.

Referências: Spec v1.6 (seções 4.7 e 5.3), `DECISOES.md` (D23–D38).

## 1. Como a geração está organizada

```
POST /api/partidas  { "modo": "TRADICIONAL", "parametros": { ... } }  "modo" obrigatório
      │
PartidaController
      │
PartidaService.iniciar()
      │  valida dados comuns (modo ativo, usuário ativo, nível ativo)
      │  EstrategiaValidacaoFactory.obter(modo) ──► EstrategiaValidacaoParametrosPartida
      │                                               └─ EstrategiaValidacaoTradicional
      │                                                    valida categoria/quantidade e monta ParametrosGeracao
      │                                                    └─ ParametrosGeracaoTradicional
      │  geradorDePartida.gerar(parametros)
      │  partidaRepository.save(partida)
      ▼
GeradorDePartida ──► EstrategiaGeracaoFactory.obter(modo) ──► EstrategiaGeracaoPartida (Strategy)
                                                                └─ GeracaoPartidaTradicional
                                                                      │ decide QUANTAS perguntas de cada nível
                                                                      ▼
                         ┌───────────────────── componentes compartilhados (independem do modo) ─────────────────────┐
                         │ SelecionadorDePerguntas  elegíveis no banco → sorteio → monta → falha clara (sem partida     │
                         │                          incompleta). Entrada: PedidoDePerguntas                              │
                         │ MontadorDePergunta       1 correta + distratores nas faixas + snapshots (inclui scores)      │
                         │ MontadorDePartida        mistura, numera, registra modo e critérios (CriteriosSelecao)       │
                         └──────────────────────────────────────────────────────────────────────────────────────────────┘
```

| Classe | Responsabilidade | Muda com um novo modo? |
|---|---|---|
| `MODO_PARTIDA` (tabela) | Modos cadastrados; `CD_MODO` = nome do enum | **Sim** (novo `INSERT`) |
| `ModoJogo` | Modos que a aplicação sabe validar e gerar | **Sim** (novo valor) |
| `ParametrosGeracao` | Contrato comum (usuário, nível, quantidade, modo); `permits` lista os tipos | **Sim** (novo tipo em `permits`) |
| `EstrategiaValidacaoParametrosPartida` | Contrato de validação e preparação dos parâmetros por modo | **Sim** (nova classe) |
| `EstrategiaValidacaoFactory` | Registra e localiza estratégias de validação | Não |
| `PartidaService` | Valida dados comuns, orquestra estratégia específica, geração e persistência | Não |
| `EstrategiaGeracaoPartida` | Como as perguntas do modo são escolhidas | **Sim** (nova classe) |
| `EstrategiaGeracaoFactory`, `GeradorDePartida` | Escolhem e acionam a estratégia | Não |
| `SelecionadorDePerguntas`, `MontadorDePergunta`, `MontadorDePartida` | Selecionar, montar e fechar | Não |
| `DistribuicaoPerguntas`, `SelecaoDistratores` | Distribuição por nível e escolha dos distratores | Não |
| Responder, finalizar, consultar, histórico, desempenho | Operam sobre uma partida, qualquer que seja o modo | Não |

## 2. Redes de segurança e consistência na inicialização

- `ParametrosGeracao` e `ParametrosPartidaRequest` são hierarquias seladas: um subtipo não listado em
  `permits` não compila.
- `EstrategiaValidacaoFactory` e `EstrategiaGeracaoFactory` registram automaticamente os beans Spring e
  falham na inicialização se duas estratégias declararem o mesmo modo.
- `ConsistenciaEstrategiasModoJogo` verifica que todo valor de `ModoJogo` possui estratégia de validação
  **e** de geração. A aplicação não sobe se faltar uma delas.
- `GET /api/modos-jogo` lista somente modos ativos no banco e suportados pelas duas factories.

## 3. Passo a passo para incluir um novo modo

1. **Enum:** acrescentar o valor em `entity/enums/ModoJogo`.
2. **Banco:** inserir o modo em `MODO_PARTIDA` (`CD_MODO` igual ao nome do enum) em um script de migração.
3. **DTO de parâmetros:** criar `Parametros<Modo>Request` (record), implementar `ParametrosPartidaRequest`,
   adicioná-lo ao `permits` da interface e registrá-lo em `@JsonSubTypes` com o código do modo.
4. **Contrato:** documentar os campos do novo DTO em `@Schema`. O JSON mantém um único endpoint e um objeto
   `parametros`; o campo externo `modo` seleciona o subtipo concreto.
5. **Validação:** criar `EstrategiaValidacao<Modo>` (`@Component`) que implemente
   `EstrategiaValidacaoParametrosPartida`. Ela declara o modo em `modo()`, valida apenas as regras específicas
   da modalidade e converte os parâmetros em `ParametrosGeracao<Modo>`. Recebe `ContextoValidacaoPartida`,
   com modo, usuário e nível já validados pelo `PartidaService`.
6. **Geração:** criar `Geracao<Modo>` (`@Component`) que implemente `EstrategiaGeracaoPartida`. Ela decide
   quantos `PedidoDePerguntas` fazer e delega a `SelecionadorDePerguntas`; ao final chama `MontadorDePartida`.
7. **Critérios:** gravar em `CriteriosSelecao` o que for específico do modo. Ao acrescentar campos, incrementar
   `CriteriosSelecao.VERSAO_ATUAL`.
8. **Testes:** cobrir desserialização JSON do novo subtipo, regras da estratégia de validação, estratégia de
   geração, factories e consistência na inicialização.
9. **Documentação:** atualizar `API.md`, Spec, `DECISOES.md` e este guia.

## 4. Pontos de atenção para a partida personalizada (Spec 4.7.2)

Registrados aqui para quando o modo for implementado. **Nada disto está implementado.**

- **Requisição:** além de `categoriaId`, o modo exigirá uma lista de categorias com pesos opcionais.
  `categoriaId` deixa de ser exigido nesse modo (a validação já é feita por modo, não globalmente).
- **Cotas por categoria:** é uma regra nova (divisão igual com sorteio das sobras, ou por pesos), a ser
  implementada junto com a estratégia. A `DistribuicaoPerguntas` atual trata apenas a divisão por nível.
- **Pedidos:** o `SelecionadorDePerguntas` já recebe a categoria em cada `PedidoDePerguntas`, então a
  estratégia personalizada fará um pedido por combinação de categoria e nível.
- **Falha por categoria:** a mensagem do selecionador já informa a categoria (RN065).
- **Registro das categorias:** decidir se as cotas e os pesos ficam apenas em `DS_CRITERIOS_SELECAO` (JSON)
  ou também em uma tabela relacional própria (ver Spec, seção 9).
- **Carga:** serão até 10 consultas de elegíveis (5 categorias × 2 níveis), em vez de 1 ou 2.

## 5. Contrato da API

- `modo` é obrigatório em `POST /api/partidas`; campo ausente ou nulo é rejeitado com HTTP 400. Não existe modo padrão nem fallback automático. Os parâmetros da modalidade ficam no objeto `parametros`, cujo subtipo é selecionado pelo campo externo `modo`.
- Um valor desconhecido é rejeitado com **400**. Hoje `PERSONALIZADA` também é rejeitado, pois ainda não
  existe no enum.
- `PartidaResponse` e as linhas do histórico informam o `modo` (o código) da partida.
- `GET /api/modos-jogo` lista os modos disponíveis (ativos em `MODO_PARTIDA` **e** com estratégias de validação e geração na aplicação). A aplicação falha na inicialização se algum valor do enum não tiver ambas as estratégias. O resultado fica em cache local (Caffeine, TTL de 1 hora); categorias e níveis usam TTL de 10 minutos.
- A criação de partida valida o modo diretamente no banco (`PartidaService`): um modo desativado em
  `MODO_PARTIDA` (`FL_ATIVO = 0`) deixa de aceitar novas partidas imediatamente, mesmo que o cache ainda o liste.
- O frontend ainda não existe, então o contrato pôde ser ajustado sem preocupação com compatibilidade
  (decisão D23). Quando houver um cliente, mudanças de contrato passam a exigir cuidado.
