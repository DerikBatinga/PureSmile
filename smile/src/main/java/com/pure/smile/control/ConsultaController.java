package com.pure.smile.control;

import com.pure.smile.dto.request.ConsultaRequest;
import com.pure.smile.dto.response.ConsultaResponse;
import com.pure.smile.model.ConsultaModel;
import com.pure.smile.service.ConsultaService;
import com.pure.smile.enums.ConsultaStatus;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/consultas")
public class ConsultaController {
    private final com.pure.smile.security.Acesso acesso;
    private final ConsultaService service;

    public ConsultaController(ConsultaService service, com.pure.smile.security.Acesso acesso) {
        this.acesso = acesso;
        this.service = service;
    }

    @GetMapping
    public List<ConsultaResponse> listar() {
        return service.listarTodos().stream().filter(c -> acesso.podePaciente(c.getIdPaciente())).map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public ConsultaResponse buscar(@PathVariable Long id) {
        acesso.exigirPaciente(service.buscarPorId(id).getIdPaciente());
        return toResponse(service.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<Void> agendar(
            @Valid @RequestBody ConsultaRequest request) {

        acesso.exigirDentista(request.getIdDentista());
        service.agendar(toModel(request));
        return ResponseEntity.status(201).build();
    }

    @PutMapping("/{id}")
    public ConsultaResponse atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ConsultaRequest request) {

        acesso.exigirDentista(service.buscarPorId(id).getIdDentista());
        acesso.exigirDentista(request.getIdDentista());
        service.atualizar(id, toModel(request));
        return toResponse(service.buscarPorId(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> alterarStatus(
            @PathVariable Long id,
            @RequestParam ConsultaStatus status) {

        acesso.exigirDentista(service.buscarPorId(id).getIdDentista());
        service.alterarStatus(id, status);
        return ResponseEntity.noContent().build();
    }

    private ConsultaModel toModel(ConsultaRequest request) {
        ConsultaModel model = new ConsultaModel();
        model.setDataConsulta(request.getDataConsulta());
        model.setObservacoes(request.getObservacao());
        model.setIdDentista(request.getIdDentista());
        model.setIdPaciente(request.getIdPaciente());
        return model;
    }

    private ConsultaResponse toResponse(ConsultaModel model) {
        ConsultaResponse response = new ConsultaResponse();
        response.setIdConsulta(model.getIdConsulta());
        response.setIdPaciente(model.getIdPaciente());
        response.setIdDentista(model.getIdDentista());
        response.setDataConsulta(model.getDataConsulta());
        response.setStatus(model.getStatus());
        response.setObservacao(model.getObservacoes());
        return response;
    }
}
