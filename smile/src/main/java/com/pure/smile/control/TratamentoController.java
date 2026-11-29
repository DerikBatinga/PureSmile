package com.pure.smile.control;

import com.pure.smile.dto.request.TratamentoRequest;
import com.pure.smile.dto.response.TratamentoResponse;
import com.pure.smile.enums.TratamentoStatus;
import com.pure.smile.model.TratamentoModel;
import com.pure.smile.service.TratamentoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/tratamentos")
public class TratamentoController {
    private final TratamentoService service;

    public TratamentoController(TratamentoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Void> criar(@Valid @RequestBody TratamentoRequest request) {
        service.criar(paraModelo(request));
        return ResponseEntity.status(201).build();
    }

    @GetMapping
    public List<TratamentoResponse> listar() {
        return service.listarTodos().stream().map(this::paraResposta).toList();
    }

    @GetMapping("/{id}")
    public TratamentoResponse buscar(@PathVariable Long id) {
        return paraResposta(service.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public TratamentoResponse atualizar(
            @PathVariable Long id,
            @Valid @RequestBody TratamentoRequest request) {
        return paraResposta(service.atualizar(id, paraModelo(request)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> alterarStatus(
            @PathVariable Long id,
            @RequestParam TratamentoStatus status) {
        service.alterarStatus(id, status);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/pagamento")
    public TratamentoResponse pagar(
            @PathVariable Long id,
            @RequestParam BigDecimal valorPago) {
        return paraResposta(service.pagar(id, valorPago));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    private TratamentoResponse paraResposta(TratamentoModel model) {
        TratamentoResponse response = new TratamentoResponse();
        response.setIdTratamento(model.getIdTratamento());
        response.setNome(model.getNome());
        response.setDescricao(model.getDescricao());
        response.setStatus(model.getStatus());
        response.setDataInicio(model.getDataInicio());
        response.setDataFim(model.getDataFim());
        response.setIdPaciente(model.getIdPaciente());
        response.setIdConsulta(model.getIdConsulta());
        response.setValorPago(model.getValorPago());
        response.setDataPagamento(model.getDataPagamento());
        return response;
    }

    private TratamentoModel paraModelo(TratamentoRequest request) {
        TratamentoModel model = new TratamentoModel();
        model.setNome(request.getNome());
        model.setDescricao(request.getDescricao());
        model.setStatus(request.getStatus());
        model.setDataInicio(request.getDataInicio());
        model.setDataFim(request.getDataFim());
        model.setIdPaciente(request.getIdPaciente());
        model.setIdConsulta(request.getIdConsulta());
        return model;
    }
}
