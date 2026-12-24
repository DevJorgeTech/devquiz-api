package br.com.devquiz.dto;

import br.com.devquiz.entity.Categoria;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Categoria de perguntas")
public record CategoriaResponse(
        @Schema(description = "Identificador da categoria", example = "1") Long id,
        @Schema(description = "Nome da categoria", example = "Java") String nome,
        @Schema(description = "Descrição da categoria", example = "Linguagem Java e seus recursos") String descricao,
        @Schema(description = "Identificador do ícone no fornecedor (colecao:slug)",
                example = "simple-icons:java") String icone) {

    public static CategoriaResponse de(Categoria categoria) {
        return new CategoriaResponse(categoria.getId(), categoria.getNome(), categoria.getDescricao(),
                categoria.getIcone());
    }
}
