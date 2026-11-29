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
        this.userRepository = userRepository;
        this.pacienteRepository = pacienteRepository;
        this.convenioService = convenioService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void criar(PacienteModel paciente) {
        if (paciente.getSenha() == null || paciente.getSenha().isBlank()) {
            throw new ValidacaoException("Senha é obrigatória");
        }
        validar(paciente);
        paciente.setRole(UsuarioRole.PACIENTE);
        paciente.setSenha(passwordEncoder.encode(paciente.getSenha()));
        Long idUsuario = userRepository.save(paciente);
        pacienteRepository.save(idUsuario, paciente);
    }

    public List<PacienteModel> listarTodos() {
        return pacienteRepository.findAll();
    }

    public PacienteModel buscarPorId(Long id) {
        try {
            return pacienteRepository.findById(id);
        } catch (EmptyResultDataAccessException e) {
            throw new RecursoNaoEncontradoException("Paciente " + id + " não encontrado");
        }
    }

    @Transactional
    public PacienteModel atualizar(Long id, PacienteModel paciente) {
        PacienteModel atual = buscarPorId(id);
        if (paciente.getCpf() != null && !paciente.getCpf().equals(atual.getCpf())) {
            throw new ValidacaoException("CPF não pode ser alterado após o cadastro");
        }
        paciente.setCpf(atual.getCpf());
        validar(paciente);
        paciente.setIdPaciente(id);
        paciente.setIdUser(atual.getIdUser());
        userRepository.update(paciente);
        if (paciente.getSenha() != null && !paciente.getSenha().isBlank()) {
            userRepository.updatePassword(paciente.getIdUser(), passwordEncoder.encode(paciente.getSenha()));
        }
        pacienteRepository.update(paciente);
        return buscarPorId(id);
    }

    public void desativar(Long id) {
        userRepository.deactivate(buscarPorId(id).getIdUser());
    }

    private void validar(PacienteModel paciente) {
        if (paciente.getNome() == null || paciente.getNome().isBlank()) {
            throw new ValidacaoException("Nome é obrigatório");
        }
        if (paciente.getEmail() == null || !paciente.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ValidacaoException("E-mail inválido");
        }
        if (paciente.getCpf() == null || !paciente.getCpf().matches("\\d{11}")) {
            throw new ValidacaoException("CPF inválido");
        }
        if (paciente.getIdConvenio() != null) {
            try {
                convenioService.buscarPorId(paciente.getIdConvenio());
            } catch (RecursoNaoEncontradoException e) {
                throw new ValidacaoException("Convênio não encontrado");
            }
        }
    }
}
