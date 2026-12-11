package com.servicehub.api.web.error;

import org.springframework.http.HttpStatus;

public class ApiProblemException extends RuntimeException {

    private final HttpStatus status;
    private final String typeSuffix;
    private final String title;

    public ApiProblemException(HttpStatus status, String typeSuffix, String title, String detail) {
        super(detail);
        this.status = status;
        this.typeSuffix = typeSuffix;
        this.title = title;
    }

    public HttpStatus getStatus() { return status; }
    public String getTypeSuffix() { return typeSuffix; }
    public String getTitle() { return title; }

    public static ApiProblemException unauthorized(String detail) {
        return new ApiProblemException(HttpStatus.UNAUTHORIZED, "unauthorized", "Não autenticado", detail);
    }

    public static ApiProblemException forbidden(String detail) {
        return new ApiProblemException(HttpStatus.FORBIDDEN, "forbidden", "Acesso negado", detail);
    }

    public static ApiProblemException notFound(String detail) {
        return new ApiProblemException(HttpStatus.NOT_FOUND, "not-found", "Recurso não encontrado", detail);
    }

    public static ApiProblemException conflict(String typeSuffix, String title, String detail) {
        return new ApiProblemException(HttpStatus.CONFLICT, typeSuffix, title, detail);
    }
}
