package backend.exception;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({
        MethodArgumentNotValidException.class,
        HandlerMethodValidationException.class,
        HttpMessageNotReadableException.class,
        MissingServletRequestParameterException.class,
        MissingServletRequestPartException.class,
        MultipartException.class,
        IllegalArgumentException.class
    })
    public ResponseEntity<ErrorResponse> tratarEntradaInvalida(Exception ex, HttpServletRequest request) {
        // Registrado porque um IllegalArgumentException também pode vir de um bug interno.
        logger.warn("Requisição inválida em {} {}: {}", request.getMethod(), request.getRequestURI(), ex.toString());
        // A mensagem original não é devolvida: pode expor detalhes internos.
        return resposta(HttpStatus.BAD_REQUEST, "Dados de entrada inválidos.", request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> tratarTipoInvalido(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        return resposta(HttpStatus.BAD_REQUEST, "Parâmetro inválido: " + ex.getName(), request);
    }

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<ErrorResponse> tratarCredenciaisInvalidas(
            CredenciaisInvalidasException ex, HttpServletRequest request) {
        return resposta(HttpStatus.UNAUTHORIZED, ex.getMessage(), request);
    }

    @ExceptionHandler(LoginBloqueadoException.class)
    public ResponseEntity<ErrorResponse> tratarLoginBloqueado(
            LoginBloqueadoException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
            .header(HttpHeaders.RETRY_AFTER, String.valueOf(ex.getSegundosParaNovaTentativa()))
            .body(corpo(HttpStatus.TOO_MANY_REQUESTS, ex.getMessage(), request));
    }

    @ExceptionHandler({RecursoNaoEncontradoException.class, NoResourceFoundException.class})
    public ResponseEntity<ErrorResponse> tratarRecursoNaoEncontrado(Exception ex, HttpServletRequest request) {
        String mensagem = ex instanceof RecursoNaoEncontradoException
            ? ex.getMessage()
            : "Recurso não encontrado.";
        return resposta(HttpStatus.NOT_FOUND, mensagem, request);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> tratarMetodoNaoSuportado(
            HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        return resposta(HttpStatus.METHOD_NOT_ALLOWED, "Método não permitido.", request);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> tratarTipoDeConteudo(
            HttpMediaTypeNotSupportedException ex, HttpServletRequest request) {
        return resposta(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Tipo de conteúdo não suportado.", request);
    }

    @ExceptionHandler(RequisicaoInvalidaException.class)
    public ResponseEntity<ErrorResponse> tratarRequisicaoInvalida(RequisicaoInvalidaException ex, HttpServletRequest request) {
        return resposta(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(AcessoNegadoException.class)
    public ResponseEntity<ErrorResponse> tratarAcessoNegado(AcessoNegadoException ex, HttpServletRequest request) {
        return resposta(HttpStatus.FORBIDDEN, ex.getMessage(), request);
    }

    @ExceptionHandler(ImagemInvalidaException.class)
    public ResponseEntity<ErrorResponse> tratarImagemInvalida(ImagemInvalidaException ex, HttpServletRequest request) {
        return resposta(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> tratarArquivoGrande(MaxUploadSizeExceededException ex, HttpServletRequest request) {
        return resposta(HttpStatus.CONTENT_TOO_LARGE, "A imagem deve ter no máximo 5 MB.", request);
    }

    @ExceptionHandler(ArmazenamentoIndisponivelException.class)
    public ResponseEntity<ErrorResponse> tratarArmazenamento(
            ArmazenamentoIndisponivelException ex, HttpServletRequest request) {
        return resposta(ex.getStatus(), ex.getMessage(), request);
    }

    @ExceptionHandler(ServicoIndisponivelException.class)
    public ResponseEntity<ErrorResponse> tratarServicoIndisponivel(
            ServicoIndisponivelException ex, HttpServletRequest request) {
        return resposta(ex.getStatus(), ex.getMessage(), request);
    }

    @ExceptionHandler(PedidosDemaisException.class)
    public ResponseEntity<ErrorResponse> tratarPedidosDemais(PedidosDemaisException ex, HttpServletRequest request) {
        return resposta(HttpStatus.TOO_MANY_REQUESTS, ex.getMessage(), request);
    }

    @ExceptionHandler(RecursoEmUsoException.class)
    public ResponseEntity<ErrorResponse> tratarRecursoEmUso(RecursoEmUsoException ex, HttpServletRequest request) {
        return resposta(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> tratarConflito(
            DataIntegrityViolationException ex, HttpServletRequest request) {
        return resposta(HttpStatus.CONFLICT, "A operação viola uma regra de integridade dos dados.", request);
    }

    @ExceptionHandler(AsyncRequestNotUsableException.class)
    public ResponseEntity<ErrorResponse> tratarConexaoEncerrada(
            AsyncRequestNotUsableException ex, HttpServletRequest request) {
        // O visitante fechou a página antes da resposta (ex.: servidor acordando): não há a quem responder.
        logger.debug("Conexão encerrada pelo cliente em {} {}", request.getMethod(), request.getRequestURI());
        return null;
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> tratarErroGenerico(Exception ex, HttpServletRequest request) {
        logger.error("Erro não tratado em {} {}", request.getMethod(), request.getRequestURI(), ex);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno do servidor", request);
    }

    private static ResponseEntity<ErrorResponse> resposta(
            HttpStatus status, String mensagem, HttpServletRequest request) {
        return ResponseEntity.status(status).body(corpo(status, mensagem, request));
    }

    private static ErrorResponse corpo(HttpStatus status, String mensagem, HttpServletRequest request) {
        return new ErrorResponse(status.value(), mensagem, request.getRequestURI(), LocalDateTime.now());
    }
}
