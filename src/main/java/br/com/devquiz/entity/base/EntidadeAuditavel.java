package br.com.devquiz.entity.base;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PreUpdate;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Base para tabelas que possuem DT_CRIACAO e DT_ATUALIZACAO.
 */
@Getter
@Setter
@MappedSuperclass
public abstract class EntidadeAuditavel extends EntidadeCriacao {

    @Column(name = "DT_ATUALIZACAO")
    private LocalDateTime dataAtualizacao;

    @PreUpdate
    protected void preencherDataAtualizacao() {
        dataAtualizacao = LocalDateTime.now();
    }
}
