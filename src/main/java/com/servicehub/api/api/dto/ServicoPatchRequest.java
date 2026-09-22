package com.servicehub.api.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Schema(name = "ServicoPatchRequest", description = "Payload parcial para atualizar apenas os campos enviados")
public record ServicoPatchRequest(
        @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres")
        @Schema(description = "Nome comercial do serviço", example = "Encanamento residencial express")
        String nome,

        @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres")
        @Schema(description = "Detalhes do que está incluso", example = "Atendimento em até 2 horas")
        String descricao,

        @DecimalMin(value = "0.0", inclusive = false, message = "O preço deve ser maior que zero")
        @Schema(description = "Preço em reais", example = "180.00")
        BigDecimal preco,

        @Min(value = 15, message = "A duração mínima é 15 minutos")
        @Schema(description = "Duração estimada em minutos", example = "45")
        Integer duracaoMinutos,

        @Schema(description = "Indica se o serviço está disponível", example = "false")
        Boolean ativo
) {
}
