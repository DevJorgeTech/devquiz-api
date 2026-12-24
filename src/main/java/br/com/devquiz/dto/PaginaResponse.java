package br.com.devquiz.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;

@Schema(description = "Página de resultados")
public record PaginaResponse<T>(
        @Schema(description = "Itens da página") List<T> conteudo,
        @Schema(description = "Número da página (base 0)", example = "0") int pagina,
        @Schema(description = "Tamanho da página aplicado", example = "20") int tamanho,
        @Schema(description = "Total de itens", example = "135") long totalElementos,
        @Schema(description = "Total de páginas", example = "7") int totalPaginas) {

    public static <T> PaginaResponse<T> de(Page<T> page) {
        return new PaginaResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
