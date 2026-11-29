package com.pure.smile;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import com.pure.smile.security.ContaAtivaFilter;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;

// Define como as requisições à API e às páginas são autenticadas.
// TRILHA DE PACIENTES — os filtros de segurança atuam antes do controller.
// @Configuration declara configuração; @Bean publica o objeto retornado para uso pelo Spring.
@Configuration
public class ApiSecurityConfig {
    @Bean
    org.springframework.boot.web.servlet.FilterRegistrationBean<ContaAtivaFilter> registroContaAtiva(ContaAtivaFilter filter) {
        // Desativa o registro como filtro comum: ele já será adicionado à cadeia de segurança.
        var registro = new org.springframework.boot.web.servlet.FilterRegistrationBean<>(filter);
        registro.setEnabled(false);
        return registro;
    }
    @Bean
    SecurityFilterChain security(HttpSecurity http, ContaAtivaFilter contaAtiva) throws Exception {
        // O builder encadeia ajustes. As regras de URL são avaliadas na ordem: a primeira vence.
        return http.authorizeHttpRequests(auth -> auth
                // Recursos do login e token CSRF podem ser pedidos sem estar autenticado.
                .requestMatchers("/", "/HTML/login.html", "/css/**", "/JS/**", "/IMG/**",
                        "/api/auth/csrf", "/api/auth/login", "/api/health", "/error").permitAll()
                .requestMatchers("/api/auth/**").authenticated()
                // hasRole procura a autoridade ROLE_ADMINISTRADOR; authenticated exige login.
                .requestMatchers("/api/configuracoes/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.GET, "/api/financeiro/**").hasAnyRole("ADMINISTRADOR", "PACIENTE")
                .requestMatchers("/api/financeiro/**", "/api/tratamentos/*/pagamento").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.GET, "/api/**").authenticated()
                // Como GET já foi tratado acima, as escritas de pacientes exigem administrador.
                // O acesso a cada paciente na leitura ainda é verificado em Acesso/controller.
                .requestMatchers("/api/pacientes/**", "/api/dentistas/**", "/api/procedimentos/**", "/api/convenios/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/api/**").hasAnyRole("ADMINISTRADOR", "DENTISTA")
                .anyRequest().authenticated())
            // O filtro do Spring processa este POST de login; não há controller de senha manual.
            // Os parâmetros recebidos do formulário se chamam email e senha.
            .formLogin(form -> form.loginPage("/HTML/login.html").loginProcessingUrl("/api/auth/login")
                .usernameParameter("email").passwordParameter("senha")
                .successHandler((req, res, auth) -> { res.setContentType("application/json"); res.getWriter().write("{\"autenticado\":true}"); })
                .failureHandler((req, res, ex) -> { res.setStatus(401); res.setContentType("application/json"); res.getWriter().write("{\"mensagem\":\"Email ou senha inválidos, ou conta inativa\"}"); }))
            .logout(logout -> logout.logoutUrl("/api/auth/logout").invalidateHttpSession(true).deleteCookies("JSESSIONID")
                .logoutSuccessHandler((req, res, auth) -> res.setStatus(204)))
            .exceptionHandling(errors -> errors
                // Sem login: API recebe 401; navegação HTML é encaminhada para a página de login.
                .authenticationEntryPoint((req, res, ex) -> {
                    if (req.getRequestURI().startsWith("/api/")) res.sendError(401);
                    else res.sendRedirect("/HTML/login.html");
                })
                .accessDeniedHandler((req, res, ex) -> res.sendError(403)))
            // Uma conta desativada perde o acesso mesmo que tivesse uma sessão aberta.
            // CSRF permanece habilitado pelo padrão do Spring; api.js envia o token nas escritas.
            .addFilterAfter(contaAtiva, AnonymousAuthenticationFilter.class)
            .build();
    }
}
