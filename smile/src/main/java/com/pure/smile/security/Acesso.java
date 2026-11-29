package com.pure.smile.security;

import com.pure.smile.model.UserModel;
import com.pure.smile.repository.UserRepository;
import com.pure.smile.repository.ContaRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class Acesso {
    private final UserRepository usuarios;
    private final ContaRepository contas;
    public Acesso(UserRepository usuarios, ContaRepository contas) { this.usuarios = usuarios; this.contas = contas; }
    public UserModel usuario() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) throw new AccessDeniedException("Sessão inválida");
        var usuario = usuarios.findByEmail(auth.getName());
        if (usuario == null || !usuario.isAtivo()) throw new AccessDeniedException("Conta inativa");
        return usuario;
    }
    public boolean paciente() { return usuario().getRole().name().equals("PACIENTE"); }
    public boolean administrador() { return usuario().getRole().name().equals("ADMINISTRADOR"); }
    public boolean podePaciente(Long id) {
        if (!paciente()) return true;
        return contas.donoPaciente(id, usuario().getIdUser());
    }
    public void exigirPaciente(Long id) {
        if (!podePaciente(id)) throw new AccessDeniedException("Sem acesso a este paciente");
    }
    public void exigirDentista(Long idDentista) {
        var u = usuario();
        if (u.getRole().name().equals("DENTISTA") && !contas.donoDentista(idDentista, u.getIdUser()))
            throw new AccessDeniedException("A consulta pertence a outro dentista");
    }
}
