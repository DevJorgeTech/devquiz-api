package br.com.devquiz.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Converte excecoes em respostas RFC 9457 (ProblemDetail), sem expor detalhes internos. */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(RequisicaoInvalidaException.class)
    public ProblemDetail requisicaoInvalida(RequisicaoInvalidaException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ProblemDetail naoEncontrado(RecursoNaoEncontradoException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ProblemDetail regraNegocio(RegraNegocioException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
    }

    @ExceptionHandler(ConflitoException.class)
    public ProblemDetail conflito(ConflitoException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    /** Rede de segurança para corridas (ex.: duas respostas simultâneas violando a UK do banco). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail integridade(DataIntegrityViolationException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "A operação conflita com o estado atual dos dados. Tente novamente.");
    }

    /** Validação Bean Validation com lista de campos para o frontend. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status,
                "Existem campos inválidos na requisição.");
        problema.setTitle("Erro de validação");
        List<Map<String, String>> erros = ex.getBindingResult().getFieldErrors().stream()
                .map(this::paraErroCampo)
                .toList();
        problema.setProperty("erros", erros);
        return handleExceptionInternal(ex, problema, headers, status, request);
    }

    /** JSON malformado, enum desconhecido ou falha de desserialização. */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status,
                "O corpo da requisição está ausente ou contém um JSON inválido.");
        problema.setTitle("Requisição inválida");
        return handleExceptionInternal(ex, problema, headers, status, request);
    }

    /** Erro inesperado: detalhe interno fica apenas no log, associado ao identificador retornado. */
    @ExceptionHandler(Exception.class)
    public ProblemDetail erroInterno(Exception ex) {
        String correlationId = UUID.randomUUID().toString();
        log.error("Erro inesperado na API. correlationId={}", correlationId, ex);
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocorreu um erro interno. Informe o identificador ao suporte.");
        problema.setTitle("Erro interno");
        problema.setProperty("correlationId", correlationId);
        return problema;
    }

    private Map<String, String> paraErroCampo(FieldError erro) {
        return Map.of(
                "campo", erro.getField(),
                "mensagem", erro.getDefaultMessage() == null ? "Valor inválido." : erro.getDefaultMessage()
        );
    }
}
