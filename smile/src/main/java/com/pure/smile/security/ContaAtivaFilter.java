package com.pure.smile.security;

import com.pure.smile.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

// TRILHA DE PACIENTES — revisa a conta durante a sessão; não serve apenas para o primeiro login.
// OncePerRequestFilter fornece o mecanismo para filtrar cada requisição aplicável uma vez.
@Component
public class ContaAtivaFilter extends OncePerRequestFilter {
    private final UserRepository usuarios;
    public ContaAtivaFilter(UserRepository usuarios) { this.usuarios = usuarios; }
    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        // Só consultamos o banco para autenticação real, excluindo o token de usuário anônimo.
        if (auth != null && !(auth instanceof AnonymousAuthenticationToken) && auth.isAuthenticated()) {
            var usuario = usuarios.findByEmail(auth.getName());
            if (usuario == null || !usuario.isAtivo()) {
                // Limpa a autenticação e invalida a sessão existente; false evita criar outra sessão.
                SecurityContextHolder.clearContext();
                var session = req.getSession(false);
                if (session != null) session.invalidate();
                res.sendError(401);
                // return impede que uma conta inativa continue até o controller.
                return;
            }
        }
        chain.doFilter(req, res);
        // Estando tudo certo, passa a requisição ao próximo filtro/atendimento.
    }
}
