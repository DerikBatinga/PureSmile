package com.pure.smile.service;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// TRILHA DE PACIENTES — o mesmo encoder é usado no cadastro e na verificação de login.
@Configuration
public class PasswordEncoderConfig {

    @Bean
    public org.springframework.security.crypto.password.PasswordEncoder passwordEncoder() {
        // BCrypt gera hash com salt e verifica senhas via matches; não há operação de descriptografar.
        return new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
    }
}
