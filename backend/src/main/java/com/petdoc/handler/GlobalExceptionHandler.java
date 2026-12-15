package com.petdoc.handler;

import com.petdoc.dto.api.ErrorResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Captura exceções de validação de argumentos em APIs REST
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        String path = request.getRequestURI();

        // Para requisições de API, retorna JSON com erro 400
        if (path.startsWith("/api/")) {
            List<String> errors = ex.getBindingResult().getFieldErrors().stream()
                    .map(error -> error.getField() + ": " + error.getDefaultMessage())
                    .collect(Collectors.toList());

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponseDTO(
                            HttpStatus.BAD_REQUEST.value(),
                            "Validation Error",
                            "Erro de validação nos dados enviados",
                            path,
                            errors
                    ));
        }

        // Para requisições não-API, retorna página de erro
        ModelAndView modelAndView = new ModelAndView("error/error-debug");
        modelAndView.addObject("timestamp", LocalDateTime.now());
        modelAndView.addObject("status", HttpStatus.BAD_REQUEST.value());
        modelAndView.addObject("error", ex.getClass().getSimpleName());
        modelAndView.addObject("message", ex.getMessage());
        modelAndView.addObject("path", path);
        modelAndView.addObject("browser", request.getHeader("User-Agent"));
        return modelAndView;
    }

    /**
     * Captura QUALQUER exceção não tratada na aplicação.
     */
    @ExceptionHandler(Exception.class)
    public ModelAndView handleGenericException(Exception ex, HttpServletRequest request) {
        ModelAndView modelAndView = new ModelAndView("error/error-debug");

        // Adiciona os objetos ao modelo para serem exibidos na página de erro padrão
        modelAndView.addObject("timestamp", LocalDateTime.now());
        modelAndView.addObject("status", getStatus(request));
        modelAndView.addObject("error", ex.getClass().getSimpleName());
        modelAndView.addObject("message", ex.getMessage());
        modelAndView.addObject("path", request.getRequestURI());
        modelAndView.addObject("browser", request.getHeader("User-Agent"));

        return modelAndView;
    }

    private Object getStatus(HttpServletRequest request) {
        Integer statusCode = (Integer) request.getAttribute("jakarta.servlet.error.status_code");
        return statusCode != null ? statusCode : "N/A";
    }
}