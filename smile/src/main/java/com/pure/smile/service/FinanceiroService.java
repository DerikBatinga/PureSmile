package com.pure.smile.service;

import com.pure.smile.repository.FinanceiroRepository;
import com.pure.smile.security.Acesso;
import com.pure.smile.service.exception.RegraDeNegocioException.ValidacaoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class FinanceiroService {
    private final FinanceiroRepository repo;
    private final TratamentoService tratamentos;
    private final ProcedimentoService procedimentos;
    private final ConsultaService consultas;
    private final Acesso acesso;
    public FinanceiroService(FinanceiroRepository repo, TratamentoService tratamentos, ProcedimentoService procedimentos, ConsultaService consultas, Acesso acesso) {
        this.repo=repo;this.tratamentos=tratamentos;this.procedimentos=procedimentos;this.consultas=consultas;this.acesso=acesso;
    }
    public record Conta(Long idTratamento, Long idPaciente, String nome, String status, BigDecimal valorTotal, BigDecimal valorPago,
                        LocalDate vencimento, LocalDateTime dataPagamento, String metodoPagamento, List<FinanceiroRepository.Item> itens) {}
    public List<Conta> listar() {
        return tratamentos.listarTodos().stream().filter(t->acesso.podePaciente(t.getIdPaciente())).map(t->buscar(t.getIdTratamento())).toList();
    }
    public Conta buscar(Long id) {
        var t=tratamentos.buscarPorId(id); acesso.exigirPaciente(t.getIdPaciente());
        var c=repo.cobranca(id);
        String status=t.isPago()?"PAGO":t.getStatus().name().equals("CANCELADO")?"CANCELADO":c.vencimento()!=null&&c.vencimento().isBefore(LocalDate.now())?"ATRASADO":"PENDENTE";
        return new Conta(id,t.getIdPaciente(),t.getNome(),status,repo.total(id),t.getValorPago(),c.vencimento(),t.getDataPagamento(),c.metodoPagamento(),repo.itens(id));
    }
    private void editavel(Long id) {
        var t=tratamentos.buscarPorId(id);
        acesso.exigirDentista(consultas.buscarPorId(t.getIdConsulta()).getIdDentista());
        repo.bloquear(id);
        if(tratamentos.buscarPorId(id).isPago()) throw new ValidacaoException("Tratamento pago não pode ser alterado");
    }
    @Transactional
    public void item(Long id,Long procedimento,int quantidade) {
        editavel(id); var p=procedimentos.buscarPorId(procedimento);
        repo.item(id,procedimento,quantidade,p.getValor());
    }
    @Transactional
    public void remover(Long id,Long procedimento) { editavel(id);repo.remover(id,procedimento); }
    @Transactional
    public Conta cobranca(Long id, LocalDate vencimento, String metodo) {
        editavel(id); validarMetodo(metodo); repo.cobranca(id,vencimento,metodo); return buscar(id);
    }
    public static void validarMetodo(String metodo) {
        if(metodo==null||!Set.of("PIX","DINHEIRO","CARTAO_CREDITO","CARTAO_DEBITO","BOLETO","CONVENIO").contains(metodo))
            throw new ValidacaoException("Forma de pagamento inválida");
    }
    @Transactional
    public Conta pagar(Long id,BigDecimal valor,String metodo) {
        editavel(id);validarMetodo(metodo);
        repo.cobranca(id,repo.cobranca(id).vencimento(),metodo);
        tratamentos.pagar(id,valor); return buscar(id);
    }
}
