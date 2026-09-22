package com.servicehub.api.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Schema(name = "ServicoRequest", description = "Payload para criar ou atualizar um serviço")
public record ServicoRequest(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres")
        @Schema(description = "Nome comercial do serviço", example = "Encanamento residencial", requiredMode = Schema.RequiredMode.REQUIRED)
        String nome,

        @NotBlank(message = "A descrição é obrigatória")
        @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres")
        @Schema(description = "Detalhes do que está incluso", example = "Desentupimento de pias e ralos, visita técnica inclusa", requiredMode = Schema.RequiredMode.REQUIRED)
        String descricao,

        @NotNull(message = "O preço é obrigatório")
        @DecimalMin(value = "0.0", inclusive = false, message = "O preço deve ser maior que zero")
        @Schema(description = "Preço em reais", example = "150.00", requiredMode = Schema.RequiredMode.REQUIRED)
        BigDecimal preco,

        @NotNull(message = "A duração é obrigatória")
        @Min(value = 15, message = "A duração mínima é 15 minutos")
        @Schema(description = "Duração estimada em minutos", example = "60", requiredMode = Schema.RequiredMode.REQUIRED)
        Integer duracaoMinutos,

        @Schema(description = "Indica se o serviço está disponível para contratação", example = "true")
        Boolean ativo
) {
}
