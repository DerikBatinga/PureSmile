package com.pure.smile.control;

import com.pure.smile.dto.request.ConsultaRequest;
import com.pure.smile.dto.request.DentistaRequest;
import com.pure.smile.dto.request.TratamentoRequest;
import com.pure.smile.dto.response.ConsultaResponse;
import com.pure.smile.dto.response.TratamentoResponse;
import com.pure.smile.enums.TratamentoStatus;
import com.pure.smile.model.DentistaModel;
import com.pure.smile.model.TratamentoModel;
import com.pure.smile.service.DentistaService;
import com.pure.smile.service.TratamentoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tratamentos")
public class TratamentoController {
    private final TratamentoService service;

    public TratamentoController(TratamentoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Void> create (@Valid @RequestBody TratamentoRequest request) {
       service.criar(modelo(request));
       return ResponseEntity.status(201).build();
    }

    public List<TratamentoResponse> readAll(){
        return service.listarTodos().stream().map(this::resposta).toList();
    }

    @GetMapping("/{id}")
    public TratamentoResponse read(@PathVariable long id){
        return resposta(service.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public TratamentoResponse update(@PathVariable long id, @Valid @RequestBody TratamentoRequest request){
        service.atualizar(id, modelo(request));

        return resposta(service.buscarPorId(id));
    }
    @DeleteMapping("/{id}/status")
    public ResponseEntity<Void> alterarStatus(@RequestParam @PathVariable TratamentoStatus status, @PathVariable long id){
        service.alterarStatus(id, status);

        return ResponseEntity.noContent().build();
    }
    private TratamentoResponse resposta(TratamentoModel model){
        TratamentoResponse response = new TratamentoResponse();

        response.setIdTratamento(model.getIdTratamento());
        response.setNome(model.getNome());
        response.setDescricao(model.getDescricao());
        response.setStatusTratamento(model.getStatusTratamento());
        response.setDataFim(model.getDataFim());
        response.setIdPaciente(model.getIdPaciente());
        response.setIdConsulta(model.getIdConsulta());
        response.setValorTotal(model.getPagamento());


        return response;
    }

    private TratamentoModel modelo (TratamentoRequest request){
        TratamentoModel tratamentoModel = new TratamentoModel();

        tratamentoModel.setNome(request.getNome());
        tratamentoModel.setDescricao(request.getDescricao());
        tratamentoModel.setDataInicio(request.getDataInicio());
        tratamentoModel.setDataFim(request.getDataFim());
        tratamentoModel.setIdPaciente(request.getIdPaciente());
        tratamentoModel.setIdConsulta(request.getIdConsulta());
        tratamentoModel.setPagamento(request.getValorTotal());
        tratamentoModel.setTratamentoPagamento(request.getTratamentoPagamento());
        tratamentoModel.setStatusTratamento(request.getStatusTratamento());
        tratamentoModel.setDataPagamento(request.getDataPagamento());

        return tratamentoModel;
    }
}
