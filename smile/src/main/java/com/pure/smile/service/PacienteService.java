package com.pure.smile.service;

import com.pure.smile.model.PacienteModel;
import com.pure.smile.enums.UsuarioRole;
import com.pure.smile.repository.PacienteRepository;
import com.pure.smile.repository.UserRepository;
import com.pure.smile.service.exception.RegraDeNegocioException.*;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

// TRILHA DE PACIENTES — regras de negócio. Recebe o model do controller e usa os repositories.
// @Service faz o Spring gerenciar esta classe e disponibilizá-la para injeção no construtor.
@Service
public class PacienteService {
    private final UserRepository userRepository;
    private final PacienteRepository pacienteRepository;
    private final ConvenioService convenioService;
    private final PasswordEncoder passwordEncoder;

    public PacienteService(UserRepository userRepository,
                           PacienteRepository pacienteRepository,
                           ConvenioService convenioService,
                           PasswordEncoder passwordEncoder) {
        // Repositories acessam o banco; ConvenioService verifica convênios; encoder protege senhas.
        this.userRepository = userRepository;
        this.pacienteRepository = pacienteRepository;
        this.convenioService = convenioService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    // As duas gravações participam da mesma transação. Uma exceção de execução desfaz ambas,
    // evitando cadastrar Usuario sem o respectivo Paciente quando a segunda gravação falhar.
    public void criar(PacienteModel paciente) {
        // null é ausência de valor; isBlank() também reconhece texto vazio ou só espaços.
        if (paciente.getSenha() == null || paciente.getSenha().isBlank()) {
            throw new ValidacaoException("Senha é obrigatória");
        }
        validar(paciente);
        // O papel é definido no servidor, e não escolhido pelo JSON enviado pelo navegador.
        paciente.setRole(UsuarioRole.PACIENTE);
        // encode gera o hash BCrypt: o banco recebe o hash, não a senha digitada.
        paciente.setSenha(passwordEncoder.encode(paciente.getSenha()));
        // Primeiro grava a conta e obtém sua chave; depois usa essa chave como vínculo do paciente.
        Long idUsuario = userRepository.save(paciente);
        pacienteRepository.save(idUsuario, paciente);
    }

    public List<PacienteModel> listarTodos() {
        // Aqui só delegamos a leitura; o controller filtra o acesso e converte para DTO.
        return pacienteRepository.findAll();
    }

    public PacienteModel buscarPorId(Long id) {
        // try executa a consulta; catch traduz a ausência de linha para uma exceção da aplicação.
        try {
            return pacienteRepository.findById(id);
        } catch (EmptyResultDataAccessException e) {
            throw new RecursoNaoEncontradoException("Paciente " + id + " não encontrado");
        }
    }

    @Transactional
    public PacienteModel atualizar(Long id, PacienteModel paciente) {
        // Busca o registro existente para obter os IDs reais e preservar o CPF cadastrado.
        PacienteModel atual = buscarPorId(id);
        // != null testa presença; equals compara o conteúdo; ! inverte o resultado.
        if (paciente.getCpf() != null && !paciente.getCpf().equals(atual.getCpf())) {
            throw new ValidacaoException("CPF não pode ser alterado após o cadastro");
        }
        paciente.setCpf(atual.getCpf());
        // Mesmo quando o formulário omite o CPF, a validação e o UPDATE usam o valor original.
        validar(paciente);
        paciente.setIdPaciente(id);
        paciente.setIdUser(atual.getIdUser());
        // nome/email pertencem a Usuario; dados clínicos e contato pertencem a Paciente.
        userRepository.update(paciente);
        if (paciente.getSenha() != null && !paciente.getSenha().isBlank()) {
            // Na edição, senha vazia preserva o hash atual; senha preenchida gera um novo hash.
            userRepository.updatePassword(paciente.getIdUser(), passwordEncoder.encode(paciente.getSenha()));
        }
        pacienteRepository.update(paciente);
        // Reconsulta para devolver os dados efetivamente armazenados, depois convertidos em DTO.
        return buscarPorId(id);
    }

    public void desativar(Long id) {
        // Recebe idPaciente, encontra idUsuario e marca a conta como inativa.
        userRepository.deactivate(buscarPorId(id).getIdUser());
    }

    private void validar(PacienteModel paciente) {
        // private: estas verificações são um detalhe interno reutilizado na criação e atualização.
        // throw interrompe o fluxo; GlobalExceptionHandler converte estas falhas para HTTP 400.
        if (paciente.getNome() == null || paciente.getNome().isBlank()) {
            throw new ValidacaoException("Nome é obrigatório");
        }
        if (paciente.getEmail() == null || !paciente.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ValidacaoException("E-mail inválido");
        }
        // matches compara o texto inteiro com a expressão regular: 11 dígitos, sem pontuação.
        // Esta regra verifica formato; não calcula os dígitos verificadores do CPF.
        if (paciente.getCpf() == null || !paciente.getCpf().matches("\\d{11}")) {
            throw new ValidacaoException("CPF inválido");
        }
        if (paciente.getIdConvenio() != null) {
            // Convênio é opcional; se informado, precisa existir antes de gravarmos seu ID.
            try {
                convenioService.buscarPorId(paciente.getIdConvenio());
            } catch (RecursoNaoEncontradoException e) {
                throw new ValidacaoException("Convênio não encontrado");
            }
        }
    }
}
