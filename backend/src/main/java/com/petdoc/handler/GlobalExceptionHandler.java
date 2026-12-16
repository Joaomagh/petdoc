package com.petdoc.handler;

import com.petdoc.dto.api.ErrorResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

/**
 * Tratamento global de erros. O frontend Angular consome apenas JSON,
 * então todas as respostas de erro seguem o formato {@link ErrorResponseDTO}.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Erros de Bean Validation nos DTOs (@Valid). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidationException(MethodArgumentNotValidException ex,
                                                                      HttpServletRequest request) {
        List<String> erros = ex.getBindingResult().getAllErrors().stream()
                .map(erro -> erro.getDefaultMessage())
                .toList();

        return resposta(HttpStatus.BAD_REQUEST, "Erro de validação",
                "Erro de validação nos dados enviados", request, erros);
    }

    /** Arquivo estático ou rota inexistente. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleNotFound(NoResourceFoundException ex, HttpServletRequest request) {
        return resposta(HttpStatus.NOT_FOUND, "Não encontrado", "Recurso não encontrado", request, null);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponseDTO> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex,
                                                                     HttpServletRequest request) {
        return resposta(HttpStatus.METHOD_NOT_ALLOWED, "Método não permitido", ex.getMessage(), request, null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDTO> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return resposta(HttpStatus.FORBIDDEN, "Acesso negado",
                "Você não tem permissão para acessar este recurso", request, null);
    }

    /** Qualquer outra exceção: loga o detalhe e responde 500 sem expor a mensagem interna. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleGenericException(Exception ex, HttpServletRequest request) {
        log.error("Erro não tratado em {} {}", request.getMethod(), request.getRequestURI(), ex);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno",
                "Ocorreu um erro inesperado. Tente novamente.", request, null);
    }

    private ResponseEntity<ErrorResponseDTO> resposta(HttpStatus status, String erro, String mensagem,
                                                      HttpServletRequest request, List<String> detalhes) {
        return ResponseEntity.status(status)
                .body(new ErrorResponseDTO(status.value(), erro, mensagem, request.getRequestURI(), detalhes));
    }
}
