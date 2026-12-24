package br.com.devquiz.repository;

import br.com.devquiz.entity.NivelDificuldade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NivelDificuldadeRepository extends JpaRepository<NivelDificuldade, Long> {

    Optional<NivelDificuldade> findByNome(String nome);

    List<NivelDificuldade> findByAtivoOrderByPontosAcertoAsc(Boolean ativo);
}
