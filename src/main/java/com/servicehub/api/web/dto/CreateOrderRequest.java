package com.servicehub.api.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CreateOrderRequest(
        @NotNull(message = "informe o serviço")
        @Positive(message = "serviço inválido")
        Long serviceId,
        LocalDateTime scheduledAt,
        @Size(max = 1000, message = "as observações devem ter no máximo 1000 caracteres")
        String notes
) {}
