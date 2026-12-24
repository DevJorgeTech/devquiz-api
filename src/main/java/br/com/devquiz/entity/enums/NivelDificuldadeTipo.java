package br.com.devquiz.entity.enums;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;

/**
 * Identificadores Java dos niveis de dificuldade (sem acentuacao, por convencao da linguagem).
 *
 * <p>No banco, NIVEL_DIFICULDADE.NM_NIVEL guarda o nome de exibicao com acentuacao
 * (Fácil, Médio, Difícil). Os pontos por acerto ficam em NIVEL_DIFICULDADE.NR_PONTOS_ACERTO e
 * dependem somente do nivel original da pergunta, nunca do nivel da partida.
 *
 * <p>Quando usado como nivel de uma PARTIDA, o tipo define dois criterios (parametros iniciais
 * do MVP, passiveis de calibracao):
 * <ul>
 *   <li>quais niveis de pergunta compoem a partida e em que proporcao
 *       ({@link #distribuicaoPerguntas()});</li>
 *   <li>as faixas de compatibilidade e dificuldade dos distratores.</li>
 * </ul>
 */
public enum NivelDificuldadeTipo {

    FACIL("Fácil", new FaixaScore(50, 75), new FaixaScore(0, 40)),
    MEDIO("Médio", new FaixaScore(75, 90), new FaixaScore(30, 75)),
    DIFICIL("Difícil", new FaixaScore(85, 100), new FaixaScore(60, 100));

    /** Intervalo fechado de scores (escala de 0 a 100). */
    public record FaixaScore(double minimo, double maximo) {

        /** Limites inclusivos. */
        public boolean contem(double valor) {
            return valor >= minimo && valor <= maximo;
        }
    }

    /** Parte da partida composta por perguntas de determinado nivel original. */
    public record ParteDistribuicao(NivelDificuldadeTipo nivelPergunta, int percentual) {
    }

    private final String nomeExibicao;
    private final FaixaScore faixaCompatibilidade;
    private final FaixaScore faixaDificuldade;

    NivelDificuldadeTipo(String nomeExibicao, FaixaScore faixaCompatibilidade, FaixaScore faixaDificuldade) {
        this.nomeExibicao = nomeExibicao;
        this.faixaCompatibilidade = faixaCompatibilidade;
        this.faixaDificuldade = faixaDificuldade;
    }

    /** Valor gravado em NIVEL_DIFICULDADE.NM_NIVEL. */
    public String getNomeExibicao() {
        return nomeExibicao;
    }

    /** Faixa preferencial de compatibilidade dos distratores. */
    public FaixaScore faixaCompatibilidade() {
        return faixaCompatibilidade;
    }

    /** Faixa de dificuldade dos distratores. */
    public FaixaScore faixaDificuldade() {
        return faixaDificuldade;
    }

    /**
     * Niveis das perguntas sorteadas para uma partida deste nivel, com seus percentuais
     * (a soma e sempre 100). Partida Facil: so Facil; Media: so Medio; Dificil: 40% Medio e 60% Dificil.
     */
    public List<ParteDistribuicao> distribuicaoPerguntas() {
        return switch (this) {
            case FACIL -> List.of(new ParteDistribuicao(FACIL, 100));
            case MEDIO -> List.of(new ParteDistribuicao(MEDIO, 100));
            case DIFICIL -> List.of(new ParteDistribuicao(MEDIO, 40), new ParteDistribuicao(DIFICIL, 60));
        };
    }

    /**
     * Resolve o tipo a partir do nome gravado no banco, ignorando acentos e caixa.
     *
     * @throws IllegalArgumentException se o nome nao corresponder a nenhum nivel conhecido
     */
    public static NivelDificuldadeTipo deNomeExibicao(String nome) {
        if (nome == null) {
            throw new IllegalArgumentException("Nome do nivel de dificuldade nao informado");
        }
        String normalizado = semAcentos(nome.trim());
        return Arrays.stream(values())
                .filter(tipo -> semAcentos(tipo.nomeExibicao).equalsIgnoreCase(normalizado))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Nivel de dificuldade desconhecido: " + nome));
    }

    private static String semAcentos(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }
}
