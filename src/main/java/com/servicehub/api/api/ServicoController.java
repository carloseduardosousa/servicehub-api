package com.servicehub.api.api;

import com.servicehub.api.api.dto.ErroResponse;
import com.servicehub.api.api.dto.ServicoPatchRequest;
import com.servicehub.api.api.dto.ServicoRequest;
import com.servicehub.api.api.dto.ServicoResponse;
import com.servicehub.api.domain.servico.ServicoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/servicos")
@Tag(name = "Serviços", description = "CRUD de serviços oferecidos na plataforma ServiceHub")
public class ServicoController {

    private final ServicoService servicoService;

    public ServicoController(ServicoService servicoService) {
        this.servicoService = servicoService;
    }

    @PostMapping
    @Operation(
            summary = "Cadastrar serviço",
            description = "Cria um novo serviço. Retorna 201 com o recurso criado e o header Location."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Serviço criado",
                    content = @Content(schema = @Schema(implementation = ServicoResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "id": 1,
                                      "nome": "Encanamento residencial",
                                      "descricao": "Desentupimento de pias e ralos, visita técnica inclusa",
                                      "preco": 150.00,
                                      "duracaoMinutos": 60,
                                      "ativo": true
                                    }
                                    """))),
            @ApiResponse(responseCode = "400", description = "Payload inválido",
                    content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    })
    public ResponseEntity<ServicoResponse> criar(@Valid @RequestBody ServicoRequest request) {
        ServicoResponse criado = servicoService.criar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.id())
                .toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @GetMapping
    @Operation(summary = "Listar serviços", description = "Retorna todos os serviços cadastrados.")
    @ApiResponse(responseCode = "200", description = "Lista de serviços")
    public ResponseEntity<List<ServicoResponse>> listar() {
        return ResponseEntity.ok(servicoService.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar serviço por ID", description = "Retorna um serviço específico. Responde 404 se não existir.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Serviço encontrado"),
            @ApiResponse(responseCode = "404", description = "Serviço não encontrado",
                    content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    })
    public ResponseEntity<ServicoResponse> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(servicoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Atualizar serviço (substituição completa)",
            description = "Substitui todos os campos do serviço. Campos omitidos no JSON falham na validação (400)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Serviço atualizado"),
            @ApiResponse(responseCode = "400", description = "Payload inválido",
                    content = @Content(schema = @Schema(implementation = ErroResponse.class))),
            @ApiResponse(responseCode = "404", description = "Serviço não encontrado",
                    content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    })
    public ResponseEntity<ServicoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ServicoRequest request
    ) {
        return ResponseEntity.ok(servicoService.atualizar(id, request));
    }

    @PatchMapping("/{id}")
    @Operation(
            summary = "Atualizar serviço (parcial)",
            description = "Atualiza somente os campos enviados no JSON. Campos nulos são ignorados."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Serviço atualizado"),
            @ApiResponse(responseCode = "400", description = "Payload inválido",
                    content = @Content(schema = @Schema(implementation = ErroResponse.class))),
            @ApiResponse(responseCode = "404", description = "Serviço não encontrado",
                    content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    })
    public ResponseEntity<ServicoResponse> atualizarParcial(
            @PathVariable Long id,
            @Valid @RequestBody ServicoPatchRequest request
    ) {
        return ResponseEntity.ok(servicoService.atualizarParcial(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir serviço", description = "Remove o serviço. Retorna 204 sem corpo em caso de sucesso.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Serviço excluído", content = @Content(mediaType = MediaType.ALL_VALUE)),
            @ApiResponse(responseCode = "404", description = "Serviço não encontrado",
                    content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    })
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        servicoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
