package br.com.devquiz.controller;

import br.com.devquiz.dto.DesempenhoResponse;
import br.com.devquiz.dto.PaginaResponse;
import br.com.devquiz.dto.PartidaResumoResponse;
import br.com.devquiz.service.DesempenhoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Consultas do jogador. O {@code usuarioId} na URL e temporario e sera substituido pelo
 * usuario autenticado quando o Spring Security for implementado.
 */
@Tag(name = "Histórico e desempenho")
@RestController
@RequestMapping("/api/usuarios/{usuarioId}")
@RequiredArgsConstructor
public class UsuarioPartidaController {

    private final DesempenhoService desempenhoService;

    @Operation(summary = "Histórico de partidas do usuário",
            description = "Partidas do usuário, da mais recente para a mais antiga, com pontuação e acertos. Paginado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de partidas"),
            @ApiResponse(responseCode = "404", description = "Usuário inexistente",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/partidas")
    public PaginaResponse<PartidaResumoResponse> historico(
            @Parameter(description = "Id do usuário (temporário, até existir autenticação)", example = "1")
            @PathVariable Long usuarioId,
            @Parameter(description = "Número da página (base 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Itens por página (máximo 50; valores maiores são reduzidos)", example = "10")
            @RequestParam(defaultValue = "10") int size) {
        return desempenhoService.historico(usuarioId, page, size);
    }

    @Operation(summary = "Desempenho do usuário",
            description = "Respostas, acertos, taxa de acerto e pontos por categoria da pergunta e nível de "
                    + "dificuldade escolhido na partida.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Desempenho agregado"),
            @ApiResponse(responseCode = "404", description = "Usuário inexistente",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/desempenho")
    public DesempenhoResponse desempenho(
            @Parameter(description = "Id do usuário (temporário, até existir autenticação)", example = "1")
            @PathVariable Long usuarioId) {
        return desempenhoService.desempenho(usuarioId);
    }
}
