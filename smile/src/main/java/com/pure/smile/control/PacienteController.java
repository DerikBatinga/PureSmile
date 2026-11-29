package com.pure.smile.control;

import com.pure.smile.dto.request.PacienteRequest;
import com.pure.smile.dto.response.PacienteResponse;
import com.pure.smile.model.PacienteModel;
import com.pure.smile.service.PacienteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// TRILHA DE PACIENTES — entrada HTTP. Leia os DTOs antes; siga para PacienteService depois.
// package organiza a classe; import permite escrever os nomes dos tipos sem o caminho completo.
// @RestController registra a classe no Spring e serializa os retornos como corpo da resposta (JSON).
@RestController
// Todas as rotas desta classe começam com /api/pacientes.
@RequestMapping("/api/pacientes")
public class PacienteController {
    // private restringe o acesso à classe; final impede trocar estas referências após a construção.
    private final com.pure.smile.security.Acesso acesso;
    private final PacienteService pacienteService;

    public PacienteController(PacienteService pacienteService, com.pure.smile.security.Acesso acesso) {
        // O Spring fornece as dependências no construtor; this identifica os atributos deste objeto.
        this.acesso = acesso;
        this.pacienteService = pacienteService;
    }

    @PostMapping
    // POST cadastra. @RequestBody transforma o JSON em DTO; @Validated aplica os grupos
    // Default e Cadastro, incluindo a exigência de CPF que só existe na criação.
    public ResponseEntity<Void> criar(@org.springframework.validation.annotation.Validated({jakarta.validation.groups.Default.class, PacienteRequest.Cadastro.class}) @RequestBody PacienteRequest request) {
        // Primeiro converte a entrada para model; depois delega as regras e a gravação ao service.
        pacienteService.criar(toModel(request));
        // HTTP 201 = criado. Void e build() indicam que não devolvemos um paciente no corpo.
        return ResponseEntity.status(201).build();
    }
    @GetMapping
    public List<PacienteResponse> listar() {
        // listarTodos() lê os models; stream() cria uma sequência para processá-los.
        // filter mantém apenas os registros permitidos: p -> ... é uma função lambda.
        // map transforma cada model em DTO: this::toResponse equivale a p -> this.toResponse(p).
        // toList() reúne os DTOs em uma lista, que o Spring transforma em um array JSON.
        return pacienteService.listarTodos().stream().filter(p -> acesso.podePaciente(p.getIdPaciente())).map(this::toResponse).toList();
    }
    @GetMapping("/{id}")
    // {id} é a parte variável da URL; @PathVariable entrega seu valor convertido para Long.
    public PacienteResponse buscar(@PathVariable Long id) {
        // A autorização do registro vem antes da leitura; paciente só pode acessar seus dados.
        acesso.exigirPaciente(id);
        return toResponse(pacienteService.buscarPorId(id));
    }
    @PutMapping("/{id}")
    // PUT atualiza o ID da URL. @Valid valida o grupo Default, sem exigir CPF de cadastro.
    public PacienteResponse atualizar(@PathVariable Long id, @Valid @RequestBody PacienteRequest request) {
        // Chamadas de dentro para fora: toModel -> atualizar -> toResponse -> JSON.
        return toResponse(pacienteService.atualizar(id, toModel(request)));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        // Nesta API, DELETE desativa a conta; não apaga o histórico do paciente.
        pacienteService.desativar(id);
        return ResponseEntity.noContent().build();
    }
    private PacienteResponse toResponse(PacienteModel model) {
        // new cria um DTO vazio. Os setters abaixo copiam apenas os campos públicos da API.
        // CPF e senha ficam de fora: retornar o model diretamente eliminaria essa seleção.
        PacienteResponse response = new PacienteResponse();
        // ID da conta (Usuario) e ID do cadastro clínico (Paciente) são identificadores diferentes.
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
        // A conversão faz a ponte entre os nomes do JSON e os atributos usados internamente.
        PacienteModel pacienteModel = new PacienteModel();

        pacienteModel.setNome(request.getNomeCompleto());
        pacienteModel.setCpf(request.getCpf());
        pacienteModel.setEmail(request.getEmail());
        pacienteModel.setSenha(request.getSenha());
        // || significa OU e evita chamar isBlank() em null. O ternário é condição ? sim : não.
        // Campo vazio vira null; M/F vão para maiúsculas sem depender do idioma do computador.
        pacienteModel.setSexo(request.getSexo() == null || request.getSexo().isBlank()
                ? null : request.getSexo().toUpperCase(java.util.Locale.ROOT));
        pacienteModel.setTelefone(request.getTelefone());
        pacienteModel.setDataNasc(request.getDataNascimento());
        pacienteModel.setIdConvenio(request.getIdConvenio());
        // return entrega o objeto preenchido para quem chamou este método.
        return pacienteModel;
    }
}
