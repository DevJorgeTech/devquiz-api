package br.com.devquiz.repository;

import br.com.devquiz.entity.PartidaPerguntaAlternativa;
import br.com.devquiz.entity.PartidaPerguntaAlternativaId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PartidaPerguntaAlternativaRepository extends JpaRepository<PartidaPerguntaAlternativa, PartidaPerguntaAlternativaId> {
}
