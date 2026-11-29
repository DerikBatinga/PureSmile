package com.pure.smile;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import com.pure.smile.security.ContaAtivaFilter;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;

// Define como as requisições à API e às páginas são autenticadas.
@Configuration
public class ApiSecurityConfig {
    @Bean
    org.springframework.boot.web.servlet.FilterRegistrationBean<ContaAtivaFilter> registroContaAtiva(ContaAtivaFilter filter) {
        var registro = new org.springframework.boot.web.servlet.FilterRegistrationBean<>(filter);
        registro.setEnabled(false);
        return registro;
    }
    @Bean
    SecurityFilterChain security(HttpSecurity http, ContaAtivaFilter contaAtiva) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/HTML/login.html", "/css/**", "/JS/**", "/IMG/**",
                        "/api/auth/csrf", "/api/auth/login", "/api/health", "/error").permitAll()
                .requestMatchers("/api/auth/**").authenticated()
                .requestMatchers("/api/configuracoes/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.GET, "/api/financeiro/**").hasAnyRole("ADMINISTRADOR", "PACIENTE")
                .requestMatchers("/api/financeiro/**", "/api/tratamentos/*/pagamento").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.GET, "/api/**").authenticated()
                .requestMatchers("/api/pacientes/**", "/api/dentistas/**", "/api/procedimentos/**", "/api/convenios/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/api/**").hasAnyRole("ADMINISTRADOR", "DENTISTA")
                .anyRequest().authenticated())
            .formLogin(form -> form.loginPage("/HTML/login.html").loginProcessingUrl("/api/auth/login")
                .usernameParameter("email").passwordParameter("senha")
                .successHandler((req, res, auth) -> { res.setContentType("application/json"); res.getWriter().write("{\"autenticado\":true}"); })
                .failureHandler((req, res, ex) -> { res.setStatus(401); res.setContentType("application/json"); res.getWriter().write("{\"mensagem\":\"Email ou senha inválidos, ou conta inativa\"}"); }))
            .logout(logout -> logout.logoutUrl("/api/auth/logout").invalidateHttpSession(true).deleteCookies("JSESSIONID")
                .logoutSuccessHandler((req, res, auth) -> res.setStatus(204)))
            .exceptionHandling(errors -> errors
                .authenticationEntryPoint((req, res, ex) -> {
                    if (req.getRequestURI().startsWith("/api/")) res.sendError(401);
                    else res.sendRedirect("/HTML/login.html");
                })
                .accessDeniedHandler((req, res, ex) -> res.sendError(403)))
            .addFilterAfter(contaAtiva, AnonymousAuthenticationFilter.class)
            .build();
    }
}
