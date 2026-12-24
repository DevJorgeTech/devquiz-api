package br.com.devquiz.geracao;

import br.com.devquiz.entity.NivelDificuldade;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo;
import br.com.devquiz.exception.RegraNegocioException;

import java.util.Map;

/**
 * Niveis de dificuldade ativos, indexados pelo tipo. Carregados uma unica vez por geracao.
 */
public record NiveisAtivos(Map<NivelDificuldadeTipo, NivelDificuldade> porTipo) {

    public NiveisAtivos {
        porTipo = Map.copyOf(porTipo);
    }

    /** @throws RegraNegocioException se o nivel nao estiver cadastrado ou estiver inativo */
    public NivelDificuldade exigir(NivelDificuldadeTipo tipo) {
        NivelDificuldade nivel = porTipo.get(tipo);
        if (nivel == null) {
            throw new RegraNegocioException("O nível de dificuldade " + tipo.getNomeExibicao()
                    + " não está cadastrado ou está inativo; não é possível montar a partida.");
        }
        return nivel;
    }
}
