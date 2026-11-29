package com.pure.smile.model;

import com.pure.smile.enums.TratamentoStatus;
import com.pure.smile.service.exception.RegraDeNegocioException.ValidacaoException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TratamentoModel {
    private Long idTratamento;
    private String nome;
    private String descricao;
    private TratamentoStatus status;
    private LocalDateTime dataInicio;
    private LocalDateTime dataFim;
    private BigDecimal valorPago;
    private LocalDateTime dataPagamento;
    private Long idPaciente;
    private Long idConsulta;

    public boolean estaPago() {
        return dataPagamento != null;
    }

    public void registrarPagamento(BigDecimal valor) {
        if (estaPago()) {
            throw new ValidacaoException("Tratamento já foi pago");
        }
        valorPago = valor;
        dataPagamento = LocalDateTime.now();
    }
}
