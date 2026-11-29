package com.pure.smile.security;

import com.pure.smile.model.UserModel;
import com.pure.smile.repository.UserRepository;
import com.pure.smile.repository.ContaRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

// TRILHA DE PACIENTES — autorização de registros, além da permissão geral da URL.
// @Component disponibiliza esta classe para o controller por injeção de dependências.
@Component
public class Acesso {
    private final UserRepository usuarios;
    private final ContaRepository contas;
    public Acesso(UserRepository usuarios, ContaRepository contas) { this.usuarios = usuarios; this.contas = contas; }
    public UserModel usuario() {
        // SecurityContextHolder guarda a autenticação associada à requisição atual.
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) throw new AccessDeniedException("Sessão inválida");
        var usuario = usuarios.findByEmail(auth.getName());
        // Reconsulta a conta para usar papel e situação atuais, em vez de dados do navegador.
        if (usuario == null || !usuario.isAtivo()) throw new AccessDeniedException("Conta inativa");
        return usuario;
    }
    public boolean paciente() { return usuario().getRole().name().equals("PACIENTE"); }
    // Estes métodos booleanos respondem a perguntas; não alteram o banco.
    public boolean administrador() { return usuario().getRole().name().equals("ADMINISTRADOR"); }
    public boolean podePaciente(Long id) {
        // Entre os papéis autorizados na rota, apenas PACIENTE tem a leitura limitada ao próprio ID.
        if (!paciente()) return true;
        return contas.donoPaciente(id, usuario().getIdUser());
    }
    public void exigirPaciente(Long id) {
        // Se a pergunta retornar false, throw interrompe a consulta com acesso negado (403).
        if (!podePaciente(id)) throw new AccessDeniedException("Sem acesso a este paciente");
    }
    public void exigirDentista(Long idDentista) {
        // Nas operações que chamam este método, dentistas ficam limitados ao próprio vínculo.
        var u = usuario();
        if (u.getRole().name().equals("DENTISTA") && !contas.donoDentista(idDentista, u.getIdUser()))
            throw new AccessDeniedException("A consulta pertence a outro dentista");
    }
}
