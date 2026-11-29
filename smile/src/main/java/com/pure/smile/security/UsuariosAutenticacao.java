package com.pure.smile.security;

import com.pure.smile.repository.UserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

// TRILHA DE PACIENTES — login. UserDetailsService conecta a segurança às contas reais do banco.
@Service
public class UsuariosAutenticacao implements UserDetailsService {
    private final UserRepository usuarios;
    public UsuariosAutenticacao(UserRepository usuarios) { this.usuarios = usuarios; }
    public UserDetails loadUserByUsername(String email) {
        // Apesar do nome Username, o identificador configurado neste projeto é o email.
        var usuario = usuarios.findByEmail(email);
        if (usuario == null) throw new UsernameNotFoundException("Credenciais inválidas");
        // password recebe o hash salvo; o provedor do Spring compara a senha usando o encoder.
        // roles acrescenta ROLE_ ao nome; disabled(true) impede login de conta inativa.
        return User.withUsername(usuario.getEmail()).password(usuario.getSenha())
                .roles(usuario.getRole().name()).disabled(!usuario.isAtivo()).build();
    }
}
