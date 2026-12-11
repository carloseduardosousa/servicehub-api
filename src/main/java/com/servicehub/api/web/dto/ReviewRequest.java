package com.servicehub.api.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewRequest(
        @NotNull(message = "informe a nota")
        @Min(value = 1, message = "a nota mínima é 1")
        @Max(value = 5, message = "a nota máxima é 5")
        Integer rating,
        @Size(max = 1000, message = "o comentário deve ter no máximo 1000 caracteres")
        String comment
) {}
