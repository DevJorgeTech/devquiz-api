package br.com.devquiz.repository;

import br.com.devquiz.entity.Assunto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssuntoRepository extends JpaRepository<Assunto, Long> {

    List<Assunto> findByCategoriaIdOrderByNomeAscIdAsc(Long categoriaId);
}
