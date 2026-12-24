package br.com.devquiz.repository;

import br.com.devquiz.dto.DesempenhoProjecao;
import br.com.devquiz.entity.RespostaPartida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RespostaPartidaRepository extends JpaRepository<RespostaPartida, Long> {

    Optional<RespostaPartida> findByPartidaPerguntaId(Long idPartidaPergunta);

    boolean existsByPartidaPerguntaId(Long idPartidaPergunta);

    @Query("select r from RespostaPartida r where r.partidaPergunta.partida.id = :partidaId")
    List<RespostaPartida> findByPartidaId(@Param("partidaId") Long partidaId);

    @Query("select count(r) from RespostaPartida r where r.partidaPergunta.partida.id = :partidaId")
    long countByPartidaId(@Param("partidaId") Long partidaId);

    /** Desempenho do usuario por categoria da pergunta e nivel de dificuldade da partida (RF016). */
    @Query("select new br.com.devquiz.dto.DesempenhoProjecao("
            + "c.id, c.nome, n.nome, count(r), count(case when r.correta = :correta then 1 end), sum(r.pontosObtidos)) "
            + "from RespostaPartida r "
            + "join r.partidaPergunta pp join pp.partida pa join pa.nivelDificuldade n "
            + "join pp.pergunta pe join pe.assunto a join a.categoria c "
            + "where pa.usuario.id = :usuarioId "
            + "group by c.id, c.nome, n.id, n.nome, n.pontosAcerto "
            + "order by c.nome, n.pontosAcerto")
    List<DesempenhoProjecao> findDesempenhoByUsuarioId(@Param("usuarioId") Long usuarioId,
                                                       @Param("correta") Boolean correta);
}
