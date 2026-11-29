package com.pure.smile.security;

import com.pure.smile.enums.UsuarioRole;
import com.pure.smile.model.UserModel;
import com.pure.smile.repository.UserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdministradorInicial implements ApplicationRunner {
    private final Environment env;
    private final UserRepository usuarios;
    private final PasswordEncoder encoder;
    public AdministradorInicial(Environment env, UserRepository usuarios, PasswordEncoder encoder) {
        this.env = env; this.usuarios = usuarios; this.encoder = encoder;
    }
    public void run(ApplicationArguments args) {
        String email = env.getProperty("BOOTSTRAP_ADMIN_EMAIL", "");
        String senha = env.getProperty("BOOTSTRAP_ADMIN_PASSWORD", "");
        if (email.isBlank() && senha.isBlank()) return;
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$") || senha.length() < 8 || senha.length() > 72)
            throw new IllegalArgumentException("Configure email válido e senha de 8 a 72 caracteres para o administrador inicial");
        if (usuarios.findByEmail(email) != null) return;
        var u = new UserModel(); u.setNome("Administrador"); u.setEmail(email);
        u.setSenha(encoder.encode(senha)); u.setRole(UsuarioRole.ADMINISTRADOR);
        usuarios.save(u);
    }
}
