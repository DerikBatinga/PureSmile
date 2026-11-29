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
@RequestMapping("api/dentistas")
public class DentistaController {
    private DentistaService service;

    @PostMapping
    public ResponseEntity<Void> createDentista(@Valid @RequestBody DentistaRequest request) {
        service.criar(modelo(request));
        return ResponseEntity.status(201).build();
    }
        public List<DentistaResponse> readAll(){
            return service.listarTodos().stream().map(this::resposta).toList();
        }

        @GetMapping("/{id}")
        public DentistaResponse read(@PathVariable Long id){
        return resposta(service.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public DentistaResponse update(@PathVariable Long id, @Valid @RequestBody DentistaRequest request){
        return resposta(service.atualizar(id, modelo(request)));
    }
    @DeleteMapping ("/{id}")
    public ResponseEntity<Void> desativar(@PathVariable Long id){
        service.desativar(id);
        return  ResponseEntity.noContent().build();
    }
    private DentistaResponse resposta(DentistaModel model){
        DentistaResponse response = new DentistaResponse();
         response.setIdUsuario(model.getIdUser());
         response.setIdDentista(model.getIdDentista());
         response.setNomeCompleto(model.getNome());
         response.setEmail(model.getEmail());
         response.setAtivo(model.isAtivo());
         response.setCro(model.getCro());
         response.setRole(model.getRole());
         response.setDataNascimento(model.getDataNasc());

         return response;
    }
    private DentistaModel modelo (DentistaRequest request){
        DentistaModel dentistaModel = new DentistaModel();

        dentistaModel.setNome(request.getNomeCompleto());
        dentistaModel.setEmail(request.getEmail());
        dentistaModel.setSenha(request.getSenha());
        dentistaModel.setCro(request.getCro());
        dentistaModel.setDataNasc(request.getDataNascimento());
        dentistaModel.setTelefone(request.getTelefone());


        return dentistaModel;
    }
}
