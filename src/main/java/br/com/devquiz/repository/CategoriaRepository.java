package br.com.devquiz.repository;

import br.com.devquiz.entity.Categoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    List<Categoria> findByAtivoOrderByNomeAsc(Boolean ativo);

    /** Paginado no banco (OFFSET/FETCH); a ordenacao vem do {@link Pageable}. */
    Page<Categoria> findByAtivo(Boolean ativo, Pageable pageable);
}