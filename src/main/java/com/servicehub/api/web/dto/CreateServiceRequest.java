package com.servicehub.api.web.dto;

import com.servicehub.api.domain.ServiceCategory;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateServiceRequest(
        @NotBlank(message = "informe o título")
        @Size(min = 3, max = 150, message = "o título deve ter de 3 a 150 caracteres")
        String title,
        @Size(max = 2000, message = "a descrição deve ter no máximo 2000 caracteres")
        String description,
        @NotNull(message = "informe o preço")
        @DecimalMin(value = "0.01", message = "deve ser maior que 0")
        @DecimalMax(value = "99999999.99", message = "preço acima do limite")
        BigDecimal price,
        @NotNull(message = "informe a categoria")
        ServiceCategory category
) {}
