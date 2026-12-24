package br.com.devquiz.validacao;

import br.com.devquiz.config.PartidaProperties;
import br.com.devquiz.dto.IniciarPartidaRequest;
import br.com.devquiz.dto.ParametrosTradicionalRequest;
import br.com.devquiz.entity.Categoria;
import br.com.devquiz.entity.enums.ModoJogo;
import br.com.devquiz.exception.RegraNegocioException;
import br.com.devquiz.exception.RecursoNaoEncontradoException;
import br.com.devquiz.exception.RequisicaoInvalidaException;
import br.com.devquiz.geracao.ParametrosGeracao;
import br.com.devquiz.geracao.ParametrosGeracaoTradicional;
import br.com.devquiz.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Regras de validacao e preparacao dos parametros da modalidade TRADICIONAL. */
@Component
@RequiredArgsConstructor
public class EstrategiaValidacaoTradicional implements EstrategiaValidacaoParametrosPartida {

    private final PartidaProperties propriedades;
    private final CategoriaRepository categoriaRepository;

    @Override
    public ModoJogo modo() {
        return ModoJogo.TRADICIONAL;
    }

    @Override
    public ParametrosGeracao validar(IniciarPartidaRequest request, ContextoValidacaoPartida contexto) {
        if (!(request.parametros() instanceof ParametrosTradicionalRequest parametros)) {
            throw new RequisicaoInvalidaException(
                    "Os parâmetros informados não correspondem ao modo TRADICIONAL.");
        }

        if (parametros.categoriaId() == null) {
            throw new RequisicaoInvalidaException(
                    "O campo categoriaId é obrigatório no modo TRADICIONAL.");
        }

        int quantidade = resolverQuantidade(parametros.quantidadePerguntas());
        Categoria categoria = buscarCategoriaAtiva(parametros.categoriaId());

        return new ParametrosGeracaoTradicional(
                contexto.modoPartida(), contexto.usuario(), contexto.nivelDificuldade(),
                contexto.nivelDificuldade().tipo(), quantidade, categoria);
    }

    /** RN055: aplica o padrao e o limite configurados para a partida tradicional. */
    private int resolverQuantidade(Integer solicitada) {
        int quantidade = solicitada != null ? solicitada : propriedades.perguntasPadrao();
        if (quantidade > propriedades.perguntasMaximo()) {
            throw new RegraNegocioException(
                    "A quantidade máxima de perguntas por partida é " + propriedades.perguntasMaximo() + ".");
        }
        return quantidade;
    }

    private Categoria buscarCategoriaAtiva(Long categoriaId) {
        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada: " + categoriaId));
        if (!Boolean.TRUE.equals(categoria.getAtivo())) {
            throw new RegraNegocioException("Categoria inativa.");
        }
        return categoria;
    }
}
