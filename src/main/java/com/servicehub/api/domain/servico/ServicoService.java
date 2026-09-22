package com.servicehub.api.domain.servico;

import com.servicehub.api.api.dto.ServicoPatchRequest;
import com.servicehub.api.api.dto.ServicoRequest;
import com.servicehub.api.api.dto.ServicoResponse;
import com.servicehub.api.exception.RecursoNaoEncontradoException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicoService {

    private final ServicoRepository repository;

    public ServicoService(ServicoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ServicoResponse criar(ServicoRequest request) {
        Servico servico = new Servico();
        aplicar(servico, request);
        return ServicoResponse.from(repository.save(servico));
    }

    @Transactional(readOnly = true)
    public List<ServicoResponse> listar() {
        return repository.findAll().stream().map(ServicoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ServicoResponse buscarPorId(Long id) {
        return ServicoResponse.from(obterOuFalhar(id));
    }

    @Transactional
    public ServicoResponse atualizar(Long id, ServicoRequest request) {
        Servico servico = obterOuFalhar(id);
        aplicar(servico, request);
        return ServicoResponse.from(repository.save(servico));
    }

    @Transactional
    public ServicoResponse atualizarParcial(Long id, ServicoPatchRequest request) {
        Servico servico = obterOuFalhar(id);
        if (request.nome() != null) {
            servico.setNome(request.nome());
        }
        if (request.descricao() != null) {
            servico.setDescricao(request.descricao());
        }
        if (request.preco() != null) {
            servico.setPreco(request.preco());
        }
        if (request.duracaoMinutos() != null) {
            servico.setDuracaoMinutos(request.duracaoMinutos());
        }
        if (request.ativo() != null) {
            servico.setAtivo(request.ativo());
        }
        return ServicoResponse.from(repository.save(servico));
    }

    @Transactional
    public void excluir(Long id) {
        Servico servico = obterOuFalhar(id);
        repository.delete(servico);
    }

    private Servico obterOuFalhar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Serviço não encontrado: " + id));
    }

    private void aplicar(Servico servico, ServicoRequest request) {
        servico.setNome(request.nome());
        servico.setDescricao(request.descricao());
        servico.setPreco(request.preco());
        servico.setDuracaoMinutos(request.duracaoMinutos());
        servico.setAtivo(request.ativo() == null ? Boolean.TRUE : request.ativo());
    }
}
