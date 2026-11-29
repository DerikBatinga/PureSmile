package com.pure.smile.control;

import com.pure.smile.service.ContaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
public class ContaController {
    private final ContaService service;
    public ContaController(ContaService service) { this.service = service; }
    @GetMapping("/api/auth/csrf")
    public Map<String, String> csrf(CsrfToken token) { return Map.of("token", token.getToken(), "headerName", token.getHeaderName()); }
    @GetMapping("/api/auth/me")
    public ContaService.Perfil perfil() { return service.perfil(); }
    public record PerfilRequest(@NotBlank @Size(max=150) String nomeCompleto, @NotBlank @Email @Size(max=254) String email) {}
    @PutMapping("/api/auth/me")
    public ContaService.Perfil atualizar(@Valid @RequestBody PerfilRequest request, HttpServletRequest http) {
        var perfil = service.atualizar(request.nomeCompleto(), request.email());
        http.getSession().invalidate();
        SecurityContextHolder.clearContext();
        return perfil;
    }
    public record SenhaRequest(@NotBlank String senhaAtual, @NotBlank @Size(min=8, max=72) String novaSenha) {}
    @PutMapping("/api/auth/senha")
    public ResponseEntity<Void> senha(@Valid @RequestBody SenhaRequest request, HttpServletRequest http) {
        service.senha(request.senhaAtual(), request.novaSenha());
        http.getSession().invalidate(); SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/api/auth/preferencias")
    public ContaService.Preferencias preferencias() { return service.preferencias(); }
    @PutMapping("/api/auth/preferencias")
    public ContaService.Preferencias preferencias(@RequestBody ContaService.Preferencias p) { return service.preferencias(p); }
    @GetMapping("/api/configuracoes")
    public Map<String, String> configuracoes() { return service.configuracoes(); }
    @PutMapping("/api/configuracoes")
    public Map<String, String> configuracoes(@RequestBody Map<String, String> valores) { return service.configuracoes(valores); }
}
