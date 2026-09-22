package com.servicehub.api.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;

@Schema(name = "ErroResponse", description = "Corpo padrão de erro da API")
public record ErroResponse(
        @Schema(description = "Momento do erro")
        Instant timestamp,
        @Schema(description = "Código HTTP", example = "404")
        int status,
        @Schema(description = "Tipo do erro", example = "Not Found")
        String erro,
        @Schema(description = "Mensagem principal", example = "Serviço não encontrado: 99")
        String mensagem,
        @Schema(description = "Caminho da requisição", example = "/api/servicos/99")
        String caminho,
        @Schema(description = "Detalhes de validação, quando houver")
        List<String> detalhes
) {
    public static ErroResponse of(int status, String erro, String mensagem, String caminho, List<String> detalhes) {
        return new ErroResponse(Instant.now(), status, erro, mensagem, caminho, detalhes);
    }
}
