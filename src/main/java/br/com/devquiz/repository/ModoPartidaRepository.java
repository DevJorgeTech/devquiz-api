package br.com.devquiz.repository;

import br.com.devquiz.entity.ModoPartida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ModoPartidaRepository extends JpaRepository<ModoPartida, Long> {

    Optional<ModoPartida> findByCodigo(String codigo);

    List<ModoPartida> findByAtivoOrderByIdAsc(Boolean ativo);
}
