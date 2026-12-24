package br.com.devquiz.repository;

import br.com.devquiz.entity.Pergunta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PerguntaRepository extends JpaRepository<Pergunta, Long> {

    /**
     * Ids das perguntas ELEGIVEIS para uma partida: ativas, do nivel e da categoria informados,
     * com ao menos uma alternativa correta ativa e ao menos {@code distratores} alternativas
     * incorretas ativas dentro das faixas de compatibilidade e dificuldade (limites inclusivos).
     * Decide no banco, em uma unica consulta, o que antes exigia 2 consultas por pergunta.
     */
    @Query("select pa.pergunta.id from PerguntaAlternativa pa "
            + "where pa.pergunta.ativo = :ativo "
            + "and pa.pergunta.nivelDificuldade.id = :nivelId "
            + "and pa.pergunta.assunto.categoria.id = :categoriaId "
            + "and pa.alternativa.ativo = :ativo "
            + "group by pa.pergunta.id "
            + "having sum(case when pa.correta = :correta then 1 else 0 end) >= 1 "
            + "and sum(case when pa.correta = :incorreta "
            + "and pa.compatibilidade between :compatibilidadeMin and :compatibilidadeMax "
            + "and pa.dificuldade between :dificuldadeMin and :dificuldadeMax then 1 else 0 end) >= :distratores")
    List<Long> findIdsElegiveis(@Param("ativo") Boolean ativo,
                                @Param("correta") Boolean correta,
                                @Param("incorreta") Boolean incorreta,
                                @Param("nivelId") Long nivelId,
                                @Param("categoriaId") Long categoriaId,
                                @Param("compatibilidadeMin") BigDecimal compatibilidadeMin,
                                @Param("compatibilidadeMax") BigDecimal compatibilidadeMax,
                                @Param("dificuldadeMin") BigDecimal dificuldadeMin,
                                @Param("dificuldadeMax") BigDecimal dificuldadeMax,
                                @Param("distratores") long distratores);

    @Query("select p from Pergunta p join fetch p.nivelDificuldade where p.id = :id")
    Optional<Pergunta> findComNivelById(@Param("id") Long id);
}
