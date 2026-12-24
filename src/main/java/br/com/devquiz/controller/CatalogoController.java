package br.com.devquiz.controller;

import br.com.devquiz.dto.CategoriaResponse;
import br.com.devquiz.dto.ModoJogoResponse;
import br.com.devquiz.dto.NivelDificuldadeResponse;
import br.com.devquiz.dto.PaginaResponse;
import br.com.devquiz.service.CatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Catálogo")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CatalogoController {

    private final CatalogoService catalogoService;

    @Operation(summary = "Lista as categorias ativas",
            description = "Categorias para o jogador escolher o tema da partida. Paginado, em ordem alfabética.")
    @ApiResponse(responseCode = "200", description = "Página de categorias")
    @GetMapping("/categorias")
    public PaginaResponse<CategoriaResponse> categorias(
            @Parameter(description = "Número da página (base 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Itens por página (máximo 50; valores maiores são reduzidos)", example = "20")
            @RequestParam(defaultValue = "20") int size) {
        return catalogoService.listarCategorias(page, size);
    }

    @Operation(summary = "Lista os modos de jogo disponíveis",
            description = "Modos ativos que a aplicação sabe gerar; o `codigo` é o valor do campo `modo` ao "
                    + "iniciar uma partida. O resultado fica em cache local e mudanças na tabela de modos "
                    + "podem levar até o ttl do cache para aparecer.")
    @ApiResponse(responseCode = "200", description = "Modos de jogo disponíveis")
    @GetMapping("/modos-jogo")
    public List<ModoJogoResponse> modosJogo() {
        return catalogoService.listarModosJogo();
    }

    @Operation(summary = "Lista os níveis de dificuldade ativos",
            description = "Níveis com a pontuação concedida por acerto (Fácil 10, Médio 20, Difícil 30).")
    @ApiResponse(responseCode = "200", description = "Níveis ordenados por pontuação")
    @GetMapping("/niveis-dificuldade")
    public List<NivelDificuldadeResponse> niveisDificuldade() {
        return catalogoService.listarNiveisDificuldade();
    }
}
