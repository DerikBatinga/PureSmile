package com.pure.smile.control;

import com.pure.smile.dto.request.DentistaRequest;
import com.pure.smile.dto.response.DentistaResponse;
import com.pure.smile.model.DentistaModel;
import com.pure.smile.service.DentistaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dentistas")
public class DentistaController {
    private final DentistaService service;
    private final com.pure.smile.security.Acesso acesso;

    public DentistaController(DentistaService service, com.pure.smile.security.Acesso acesso) {
        this.acesso = acesso;
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Void> criar(@Valid @RequestBody DentistaRequest request) {
        service.criar(toModel(request));
        return ResponseEntity.status(201).build();
    }

    @GetMapping
    public List<DentistaResponse> listar() {
        return service.listarTodos().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public DentistaResponse buscar(@PathVariable Long id) {
        return toResponse(service.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public DentistaResponse atualizar(@PathVariable Long id, @Valid @RequestBody DentistaRequest request) {
        return toResponse(service.atualizar(id, toModel(request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        service.desativar(id);
        return ResponseEntity.noContent().build();
    }

    private DentistaResponse toResponse(DentistaModel model) {
        DentistaResponse response = new DentistaResponse();
        if (acesso.paciente()) {
            response.setIdDentista(model.getIdDentista());
            response.setNomeCompleto(model.getNome());
            response.setEspecialidade(model.getEspecialidade());
            response.setAtivo(model.isAtivo());
            return response;
        }
        response.setIdUsuario(model.getIdUser());
        response.setIdDentista(model.getIdDentista());
        response.setCpf(model.getCpf());
        response.setNomeCompleto(model.getNome());
        response.setEmail(model.getEmail());
        response.setAtivo(model.isAtivo());
        response.setCro(model.getCro());
        response.setTelefone(model.getTelefone());
        response.setEspecialidade(model.getEspecialidade());
        response.setRole(model.getRole());
        response.setDataNascimento(model.getDataNasc());
        return response;
    }

    private DentistaModel toModel(DentistaRequest request) {
        DentistaModel dentistaModel = new DentistaModel();
        dentistaModel.setNome(request.getNomeCompleto());
        dentistaModel.setCpf(request.getCpf());
        dentistaModel.setEmail(request.getEmail());
        dentistaModel.setSenha(request.getSenha());
        dentistaModel.setCro(request.getCro());
        dentistaModel.setDataNasc(request.getDataNascimento());
        dentistaModel.setTelefone(request.getTelefone());
        dentistaModel.setEspecialidade(request.getEspecialidade());
        return dentistaModel;
    }
}
