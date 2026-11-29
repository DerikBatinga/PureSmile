package com.pure.smile.service;

import com.pure.smile.repository.UserRepository;
import com.pure.smile.security.Acesso;
import com.pure.smile.service.exception.RegraDeNegocioException.ValidacaoException;
import com.pure.smile.repository.ContaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;

@Service
public class ContaService {
    private final Acesso acesso;
    private final ContaRepository contas;
    private final UserRepository usuarios;
    private final PasswordEncoder encoder;
    public ContaService(Acesso acesso, ContaRepository contas, UserRepository usuarios, PasswordEncoder encoder) {
        this.acesso = acesso; this.contas = contas; this.usuarios = usuarios; this.encoder = encoder;
    }
    public record Perfil(Long idUsuario, String nomeCompleto, String email, String role, Long idPaciente, Long idDentista) {}
    public Perfil perfil() {
        var u = acesso.usuario();
        var vinculos = contas.vinculos(u.getIdUser());
        return new Perfil(u.getIdUser(), u.getNome(), u.getEmail(), u.getRole().name(),
                vinculos.idPaciente(), vinculos.idDentista());
    }
    @Transactional
    public Perfil atualizar(String nome, String email) {
        var u = acesso.usuario();
        // O email é a identidade da sessão; alterações exigem novo login.
        u.setNome(nome); u.setEmail(email); usuarios.update(u);
        var vinculos = contas.vinculos(u.getIdUser());
        return new Perfil(u.getIdUser(), nome, email, u.getRole().name(), vinculos.idPaciente(), vinculos.idDentista());
    }
    @Transactional
    public void senha(String atual, String nova) {
        var u = acesso.usuario();
        if (!encoder.matches(atual, u.getSenha())) throw new ValidacaoException("Senha atual incorreta");
        usuarios.updatePassword(u.getIdUser(), encoder.encode(nova));
    }
    public record Preferencias(String tema, boolean notificacoes) {}
    public Preferencias preferencias() {
        var p = contas.preferencias(acesso.usuario().getIdUser());
        return new Preferencias(p.tema(), p.notificacoes());
    }
    @Transactional
    public Preferencias preferencias(Preferencias p) {
        if (!"light".equals(p.tema()) && !"dark".equals(p.tema())) throw new ValidacaoException("Tema inválido");
        contas.preferencias(acesso.usuario().getIdUser(), new ContaRepository.Preferencias(p.tema(), p.notificacoes()));
        return p;
    }
    public Map<String, String> configuracoes() {
        return contas.configuracoes();
    }
    @Transactional
    public Map<String, String> configuracoes(Map<String, String> valores) {
        for (var entrada : valores.entrySet()) {
            if (!java.util.Set.of("nomeClinica", "telefone", "endereco").contains(entrada.getKey()) || entrada.getValue() == null || entrada.getValue().length() > 500)
                throw new ValidacaoException("Configuração inválida");
            contas.configuracao(entrada.getKey(), entrada.getValue());
        }
        return configuracoes();
    }
}
