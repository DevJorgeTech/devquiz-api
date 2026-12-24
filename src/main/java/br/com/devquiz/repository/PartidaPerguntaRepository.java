package br.com.devquiz.repository;

import br.com.devquiz.entity.PartidaPergunta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PartidaPerguntaRepository extends JpaRepository<PartidaPergunta, Long> {

    Optional<PartidaPergunta> findByIdAndPartidaId(Long id, Long partidaId);

    long countByPartidaId(Long partidaId);

    /** Perguntas da partida com as opcoes apresentadas, em uma unica consulta. */
    @Query("select pp from PartidaPergunta pp left join fetch pp.alternativasApresentadas "
            + "where pp.partida.id = :partidaId order by pp.ordem")
    List<PartidaPergunta> findDetalhadasByPartidaId(@Param("partidaId") Long partidaId);
}
