package com.pure.smile.control;

import com.pure.smile.repository.FinanceiroRepository;
import com.pure.smile.service.FinanceiroService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
public class FinanceiroController {
    private final FinanceiroService service;
    public FinanceiroController(FinanceiroService service) { this.service=service; }
    @GetMapping("/api/financeiro") public List<FinanceiroService.Conta> listar(){return service.listar();}
    @GetMapping("/api/financeiro/{id}") public FinanceiroService.Conta buscar(@PathVariable Long id){return service.buscar(id);}
    public record CobrancaRequest(@NotNull LocalDate vencimento,@NotBlank String metodoPagamento){}
    @PutMapping("/api/financeiro/{id}") public FinanceiroService.Conta cobranca(@PathVariable Long id,@Valid @RequestBody CobrancaRequest r){return service.cobranca(id,r.vencimento(),r.metodoPagamento());}
    public record PagamentoRequest(@NotNull @DecimalMin("0.01") @Digits(integer=8,fraction=2) BigDecimal valorPago,@NotBlank String metodoPagamento){}
    @PostMapping("/api/financeiro/{id}/pagamento") public FinanceiroService.Conta pagar(@PathVariable Long id,@Valid @RequestBody PagamentoRequest r){return service.pagar(id,r.valorPago(),r.metodoPagamento());}
    @GetMapping("/api/tratamentos/{id}/procedimentos") public List<FinanceiroRepository.Item> itens(@PathVariable Long id){return service.buscar(id).itens();}
    public record ItemRequest(@NotNull Long idProcedimento,@Min(1) @Max(1000) int quantidade){}
    @PutMapping("/api/tratamentos/{id}/procedimentos") public ResponseEntity<Void> item(@PathVariable Long id,@Valid @RequestBody ItemRequest r){service.item(id,r.idProcedimento(),r.quantidade());return ResponseEntity.noContent().build();}
    @DeleteMapping("/api/tratamentos/{id}/procedimentos/{procedimento}") public ResponseEntity<Void> remover(@PathVariable Long id,@PathVariable Long procedimento){service.remover(id,procedimento);return ResponseEntity.noContent().build();}
}
