package com.pure.smile.control;

import com.pure.smile.dto.request.ProcedimentoRequest;
import com.pure.smile.dto.response.ProcedimentoResponse;
import com.pure.smile.model.ProcedimentoModel;
import com.pure.smile.service.ProcedimentoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/procedimentos")
public class ProcedimentoController {
    private final ProcedimentoService service;

    public ProcedimentoController(ProcedimentoService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProcedimentoResponse> listar() {
        return service.listarTodos().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public ProcedimentoResponse buscar(@PathVariable Long id) {
        return toResponse(service.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<ProcedimentoResponse> criar(@Valid @RequestBody ProcedimentoRequest request) {
        ProcedimentoModel criado = service.criar(toModel(request));
        return ResponseEntity.created(URI.create("/api/procedimentos/" + criado.getIdProcedimento()))
                .body(toResponse(criado));
    }

    @PutMapping("/{id}")
    public ProcedimentoResponse atualizar(@PathVariable Long id, @Valid @RequestBody ProcedimentoRequest request) {
        return toResponse(service.atualizar(id, toModel(request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    private ProcedimentoModel toModel(ProcedimentoRequest request) {
        ProcedimentoModel model = new ProcedimentoModel();
        model.setNome(request.getNome());
        model.setDescricao(request.getDescricao());
        model.setValor(request.getPreco());
        return model;
    }

    private ProcedimentoResponse toResponse(ProcedimentoModel model) {
        ProcedimentoResponse response = new ProcedimentoResponse();
        response.setIdProcedimento(model.getIdProcedimento());
        response.setNome(model.getNome());
        response.setDescricao(model.getDescricao());
        response.setPreco(model.getValor());
        return response;
    }
}
