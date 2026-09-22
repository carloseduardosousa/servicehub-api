package com.servicehub.api.api.dto;

import com.servicehub.api.domain.servico.Servico;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;

@Schema(name = "ServicoResponse", description = "Representação de um serviço cadastrado")
public record ServicoResponse(
        @Schema(description = "Identificador gerado pelo banco", example = "1")
        Long id,
        @Schema(description = "Nome comercial do serviço", example = "Encanamento residencial")
        String nome,
        @Schema(description = "Detalhes do serviço", example = "Desentupimento de pias e ralos")
        String descricao,
        @Schema(description = "Preço em reais", example = "150.00")
        BigDecimal preco,
        @Schema(description = "Duração estimada em minutos", example = "60")
        Integer duracaoMinutos,
        @Schema(description = "Disponível para contratação", example = "true")
        Boolean ativo,
        @Schema(description = "Data/hora de criação")
        Instant criadoEm,
        @Schema(description = "Data/hora da última atualização")
        Instant atualizadoEm
) {
    public static ServicoResponse from(Servico servico) {
        return new ServicoResponse(
                servico.getId(),
                servico.getNome(),
                servico.getDescricao(),
                servico.getPreco(),
                servico.getDuracaoMinutos(),
                servico.getAtivo(),
                servico.getCriadoEm(),
                servico.getAtualizadoEm()
        );
    }
}
