package com.pure.smile.service;

import com.pure.smile.enums.TratamentoStatus;
import com.pure.smile.model.ConsultaModel;
import com.pure.smile.model.TratamentoModel;
import com.pure.smile.repository.TratamentoRepository;
import com.pure.smile.service.exception.RegraDeNegocioException.RecursoNaoEncontradoException;
import com.pure.smile.service.exception.RegraDeNegocioException.ValidacaoException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TratamentoService {
    private final TratamentoRepository tratamentoRepository;
    private final PacienteService pacienteService;
    private final ConsultaService consultaService;
    private final com.pure.smile.repository.FinanceiroRepository financeiro;

    public TratamentoService(TratamentoRepository tratamentoRepository,
                             PacienteService pacienteService,
                             ConsultaService consultaService, com.pure.smile.repository.FinanceiroRepository financeiro) {
        this.financeiro = financeiro;
        this.tratamentoRepository = tratamentoRepository;
        this.pacienteService = pacienteService;
        this.consultaService = consultaService;
    }

    @Transactional
    public Long criar(TratamentoModel tratamento) {
        validar(tratamento);
        if (tratamento.getStatus() == null) {
            tratamento.setStatus(TratamentoStatus.AGENDADO);
        }
        return tratamentoRepository.save(tratamento);
    }

    public List<TratamentoModel> listarTodos() {
        return tratamentoRepository.findAll();
    }

    public TratamentoModel buscarPorId(Long id) {
        try {
            return tratamentoRepository.findById(id);
        } catch (EmptyResultDataAccessException e) {
            throw new RecursoNaoEncontradoException("Tratamento " + id + " não encontrado");
        }
    }

    @Transactional
    public TratamentoModel atualizar(Long id, TratamentoModel tratamento) {
        buscarPorId(id);
        financeiro.bloquear(id);
        TratamentoModel atual = buscarPorId(id);
        exigirNaoPago(atual);
        validar(tratamento);
        tratamento.setIdTratamento(id);
        if (tratamento.getStatus() == null) {
            tratamento.setStatus(atual.getStatus());
        }
        int linhas = tratamentoRepository.update(tratamento);
        if (linhas == 0) {
            throw new ValidacaoException("Tratamento já pago não pode ser alterado");
        }
        return buscarPorId(id);
    }

    @Transactional
    public void excluir(Long id) {
        buscarPorId(id);
        financeiro.bloquear(id);
        exigirNaoPago(buscarPorId(id));
        tratamentoRepository.deleteById(id);
    }

    @Transactional
    public void alterarStatus(Long id, TratamentoStatus status) {
        buscarPorId(id);
        financeiro.bloquear(id);
        TratamentoModel tratamento = buscarPorId(id);
        exigirNaoPago(tratamento);
        tratamentoRepository.updateStatus(id, status);
    }

    @Transactional
    public TratamentoModel pagar(Long id, BigDecimal valorPago) {
        buscarPorId(id);
        financeiro.bloquear(id);
        TratamentoModel tratamento = buscarPorId(id);
        if (tratamento.getStatus() != TratamentoStatus.FINALIZADO) {
            throw new ValidacaoException("Só é possível pagar um tratamento FINALIZADO");
        }
        if (valorPago == null || valorPago.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidacaoException("Valor pago deve ser maior que zero");
        }

        BigDecimal total = financeiro.total(id);
        if (total.signum() <= 0 || total.compareTo(valorPago) != 0)
            throw new ValidacaoException("O pagamento deve quitar o total dos procedimentos do tratamento");
        var cobranca = financeiro.cobranca(id);
        if (cobranca.metodoPagamento() == null)
            financeiro.cobranca(id, cobranca.vencimento(), "DINHEIRO");
        tratamento.registrarPagamento(valorPago);
        int linhas = tratamentoRepository.registrarPagamento(
                id, tratamento.getValorPago(), tratamento.getDataPagamento());
        if (linhas == 0) {
            throw new ValidacaoException("Tratamento já foi pago");
        }
        return tratamento;
    }

    private void exigirNaoPago(TratamentoModel tratamento) {
        if (tratamento.isPago()) {
            throw new ValidacaoException("Tratamento já pago não pode ser alterado");
        }
    }

    private void validar(TratamentoModel tratamento) {
        if (tratamento.getNome() == null || tratamento.getNome().isBlank()
                || tratamento.getNome().length() > 150) {
            throw new ValidacaoException("Nome é obrigatório (máximo 150 caracteres)");
        }
        if (tratamento.getDescricao() != null && tratamento.getDescricao().length() > 1000) {
            throw new ValidacaoException("Descrição deve ter no máximo 1000 caracteres");
        }
        if (tratamento.getIdPaciente() == null) {
            throw new ValidacaoException("Paciente é obrigatório");
        }
        if (tratamento.getIdConsulta() == null) {
            throw new ValidacaoException("Consulta é obrigatória");
        }

        pacienteService.buscarPorId(tratamento.getIdPaciente());
        ConsultaModel consulta = consultaService.buscarPorId(tratamento.getIdConsulta());
        if (!tratamento.getIdPaciente().equals(consulta.getIdPaciente())) {
            throw new ValidacaoException("A consulta informada não pertence ao paciente");
        }
        if (tratamento.getDataInicio() != null && tratamento.getDataFim() != null
                && tratamento.getDataFim().isBefore(tratamento.getDataInicio())) {
            throw new ValidacaoException("Data de fim não pode ser anterior à data de início");
        }
    }
}
