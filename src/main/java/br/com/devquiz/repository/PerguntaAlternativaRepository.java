package br.com.devquiz.repository;

import br.com.devquiz.entity.PerguntaAlternativa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PerguntaAlternativaRepository extends JpaRepository<PerguntaAlternativa, Long> {

    List<PerguntaAlternativa> findByPerguntaId(Long idPergunta);

    boolean existsByPerguntaIdAndAlternativaId(Long idPergunta, Long idAlternativa);

    /**
     * Alternativas ja associadas a pergunta cujo cadastro esta ativo (RN007). A geracao da
     * partida usa somente estas associacoes, sem busca global (secao 4.2.3 da SPEC).
     */
    @Query("select pa from PerguntaAlternativa pa join fetch pa.alternativa a "
            + "where pa.pergunta.id = :perguntaId and a.ativo = :ativo")
    List<PerguntaAlternativa> findByPerguntaIdAndAlternativaAtiva(@Param("perguntaId") Long perguntaId,
                                                                  @Param("ativo") Boolean ativo);
}
