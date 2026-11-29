package com.pure.smile.security;

import com.pure.smile.repository.UserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class UsuariosAutenticacao implements UserDetailsService {
    private final UserRepository usuarios;
    public UsuariosAutenticacao(UserRepository usuarios) { this.usuarios = usuarios; }
    public UserDetails loadUserByUsername(String email) {
        var usuario = usuarios.findByEmail(email);
        if (usuario == null) throw new UsernameNotFoundException("Credenciais inválidas");
        return User.withUsername(usuario.getEmail()).password(usuario.getSenha())
                .roles(usuario.getRole().name()).disabled(!usuario.isAtivo()).build();
    }
}
