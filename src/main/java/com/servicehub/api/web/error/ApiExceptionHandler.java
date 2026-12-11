package com.servicehub.api.web.error;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(ApiProblemException.class)
    public ResponseEntity<ProblemDetail> problem(ApiProblemException ex, HttpServletRequest request) {
        return ResponseEntity.status(ex.getStatus())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(detail(ex.getStatus(), ex.getTypeSuffix(), ex.getTitle(), ex.getMessage(), request));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> validation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        ProblemDetail body = detail(HttpStatus.BAD_REQUEST, "validation-error", "Dados inválidos",
                "Um ou mais campos estão inválidos.", request);
        body.setProperty("errors", ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldErrorBody(error.getField(), error.getDefaultMessage()))
                .toList());
        return ResponseEntity.badRequest().contentType(MediaType.APPLICATION_PROBLEM_JSON).body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> unreadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        ProblemDetail body = detail(HttpStatus.BAD_REQUEST, "validation-error", "Dados inválidos",
                "JSON malformado ou valor fora do contrato.", request);
        return ResponseEntity.badRequest().contentType(MediaType.APPLICATION_PROBLEM_JSON).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> unexpected(Exception ex, HttpServletRequest request) {
        log.error("Erro inesperado. X-Request-Id={}", request.getHeader("X-Request-Id"), ex);
        ProblemDetail body = detail(HttpStatus.INTERNAL_SERVER_ERROR, "internal-error", "Erro interno",
                "Erro inesperado. Informe o X-Request-Id ao suporte.", request);
        return ResponseEntity.internalServerError().contentType(MediaType.APPLICATION_PROBLEM_JSON).body(body);
    }

    static ProblemDetail detail(HttpStatus status, String typeSuffix, String title, String message, HttpServletRequest request) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, message);
        body.setType(URI.create("urn:servicehub:problem:" + typeSuffix));
        body.setTitle(title);
        body.setInstance(URI.create(request.getRequestURI()));
        body.setProperty("timestamp", Instant.now().toString());
        return body;
    }

    public record FieldErrorBody(String field, String message) {}
}
