package br.com.devquiz.controller;

import br.com.devquiz.dto.IniciarPartidaRequest;
import br.com.devquiz.dto.PartidaResponse;
import br.com.devquiz.dto.ResponderRequest;
import br.com.devquiz.dto.RespostaRegistradaResponse;
import br.com.devquiz.service.PartidaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@Tag(name = "Partidas")
@RestController
@RequestMapping("/api/partidas")
@RequiredArgsConstructor
public class PartidaController {

    private final PartidaService partidaService;

    @Operation(summary = "Inicia uma partida",
            description = """
                    Gera a partida conforme o modo de jogo obrigatório (`modo`) e o nível escolhido. Os dados \
                    específicos do modo são enviados dentro de `parametros`, discriminados por `modo`, e já \
                    devolve as perguntas com as opções embaralhadas (1 correta + 4 incorretas), sem indicar qual \
                    é a correta. Hoje existe apenas o modo TRADICIONAL, com exatamente uma categoria (`categoriaId`).

                    - **Fácil:** perguntas Fáceis.
                    - **Médio:** perguntas Médias.
                    - **Difícil:** 40% Médias e 60% Difíceis.

                    Se não houver perguntas ou distratores suficientes para os critérios, a partida não é criada (422).""")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Partida criada"),
            @ApiResponse(responseCode = "400", description = "Corpo inválido, modo inexistente ou campo obrigatório do modo ausente",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Usuário, nível ou categoria inexistente",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "422",
                    description = "Usuário/nível/categoria inativo, quantidade acima do máximo ou perguntas/distratores insuficientes",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "Erro interno com correlationId",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    public ResponseEntity<PartidaResponse> iniciar(@Valid @RequestBody IniciarPartidaRequest request) {
        PartidaResponse partida = partidaService.iniciar(request);
        return ResponseEntity.created(URI.create("/api/partidas/" + partida.id())).body(partida);
    }

    @Operation(summary = "Consulta uma partida",
            description = "Estado atual da partida. O resultado (acerto, pontos e alternativa correta) só "
                    + "aparece nas perguntas já respondidas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Partida encontrada"),
            @ApiResponse(responseCode = "404", description = "Partida inexistente",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{partidaId}")
    public PartidaResponse detalhar(
            @Parameter(description = "Id da partida", example = "1") @PathVariable Long partidaId) {
        return partidaService.detalhar(partidaId);
    }

    @Operation(summary = "Responde uma pergunta da partida",
            description = "Registra a alternativa escolhida e informa se acertou, os pontos obtidos (do nível "
                    + "original da pergunta) e a alternativa correta. Ao responder a última pergunta, a "
                    + "partida é finalizada automaticamente.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Resposta registrada"),
            @ApiResponse(responseCode = "400", description = "Corpo inválido",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Partida ou pergunta inexistente",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Pergunta já respondida ou partida encerrada",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "422", description = "Alternativa fora das opções apresentadas",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/{partidaId}/perguntas/{partidaPerguntaId}/resposta")
    @ResponseStatus(HttpStatus.CREATED)
    public RespostaRegistradaResponse responder(
            @Parameter(description = "Id da partida", example = "1") @PathVariable Long partidaId,
            @Parameter(description = "Id da pergunta DENTRO da partida (campo `perguntas[].id` da partida)",
                    example = "10") @PathVariable Long partidaPerguntaId,
            @Valid @RequestBody ResponderRequest request) {
        return partidaService.responder(partidaId, partidaPerguntaId, request);
    }

    @Operation(summary = "Finaliza a partida antes do fim",
            description = "Encerra a partida; perguntas não respondidas ficam sem resposta e sem pontos. "
                    + "Operação idempotente para partidas já finalizadas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Partida finalizada"),
            @ApiResponse(responseCode = "404", description = "Partida inexistente",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Partida cancelada",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/{partidaId}/finalizar")
    public PartidaResponse finalizar(
            @Parameter(description = "Id da partida", example = "1") @PathVariable Long partidaId) {
        return partidaService.finalizar(partidaId);
    }
}
