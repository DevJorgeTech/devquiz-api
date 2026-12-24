package br.com.devquiz.repository;

import br.com.devquiz.dto.PartidaResumoResponse;
import br.com.devquiz.entity.Partida;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PartidaRepository extends JpaRepository<Partida, Long> {

    List<Partida> findByUsuarioIdOrderByDataInicioDesc(Long idUsuario);

    @Query("select p from Partida p join fetch p.nivelDificuldade join fetch p.modoPartida where p.id = :id")
    Optional<Partida> findComNivelById(@Param("id") Long id);

    /** Bloqueia a partida para serializar respostas concorrentes (pontuacao e finalizacao). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Partida p where p.id = :id")
    Optional<Partida> findParaAtualizacaoById(@Param("id") Long id);

    @Query(value = "select new br.com.devquiz.dto.PartidaResumoResponse("
            + "p.id, m.codigo, n.nome, p.status, p.dataInicio, p.dataFim, p.pontuacaoTotal, "
            + "(select count(pp) from PartidaPergunta pp where pp.partida = p), "
            + "(select count(r) from RespostaPartida r where r.partidaPergunta.partida = p and r.correta = :correta)) "
            + "from Partida p join p.nivelDificuldade n join p.modoPartida m "
            + "where p.usuario.id = :usuarioId "
            + "order by p.dataInicio desc, p.id desc",
            countQuery = "select count(p) from Partida p where p.usuario.id = :usuarioId")
    Page<PartidaResumoResponse> findHistoricoByUsuarioId(@Param("usuarioId") Long usuarioId,
                                                         @Param("correta") Boolean correta,
                                                         Pageable pageable);
}
