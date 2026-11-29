package com.pure.smile.control;

import com.pure.smile.dto.request.PacienteRequest;
import com.pure.smile.dto.response.PacienteResponse;
import com.pure.smile.model.PacienteModel;
import com.pure.smile.service.PacienteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pacientes")
public class PacienteController {
    private final com.pure.smile.security.Acesso acesso;
    private final PacienteService pacienteService;

    public PacienteController(PacienteService pacienteService, com.pure.smile.security.Acesso acesso) {
        this.acesso = acesso;
        this.pacienteService = pacienteService;
    }

    @PostMapping
    public ResponseEntity<Void> criar(@org.springframework.validation.annotation.Validated({jakarta.validation.groups.Default.class, PacienteRequest.Cadastro.class}) @RequestBody PacienteRequest request) {
        pacienteService.criar(toModel(request));
        return ResponseEntity.status(201).build();
    }
    @GetMapping
    public List<PacienteResponse> listar() {
        return pacienteService.listarTodos().stream().filter(p -> acesso.podePaciente(p.getIdPaciente())).map(this::toResponse).toList();
    }
    @GetMapping("/{id}")
    public PacienteResponse buscar(@PathVariable Long id) {
        acesso.exigirPaciente(id);
        return toResponse(pacienteService.buscarPorId(id));
    }
    @PutMapping("/{id}")
    public PacienteResponse atualizar(@PathVariable Long id, @Valid @RequestBody PacienteRequest request) {
        return toResponse(pacienteService.atualizar(id, toModel(request)));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        pacienteService.desativar(id);
        return ResponseEntity.noContent().build();
    }
    private PacienteResponse toResponse(PacienteModel model) {
        PacienteResponse response = new PacienteResponse();
        response.setIdUsuario(model.getIdUser());
        response.setIdPaciente(model.getIdPaciente());
        response.setNomeCompleto(model.getNome());
        response.setEmail(model.getEmail());
        response.setAtivo(model.isAtivo());
        response.setSexo(model.getSexo());
        response.setTelefone(model.getTelefone());
        response.setDataNascimento(model.getDataNasc());
        response.setIdConvenio(model.getIdConvenio());

        return response;
    }

    private PacienteModel toModel(PacienteRequest request) {
        PacienteModel pacienteModel = new PacienteModel();

        pacienteModel.setNome(request.getNomeCompleto());
        pacienteModel.setCpf(request.getCpf());
        pacienteModel.setEmail(request.getEmail());
        pacienteModel.setSenha(request.getSenha());
        pacienteModel.setSexo(request.getSexo() == null || request.getSexo().isBlank()
                ? null : request.getSexo().toUpperCase(java.util.Locale.ROOT));
        pacienteModel.setTelefone(request.getTelefone());
        pacienteModel.setDataNasc(request.getDataNascimento());
        pacienteModel.setIdConvenio(request.getIdConvenio());
        return pacienteModel;
    }
}
