package com.pure.smile.dto.response;

import com.pure.smile.enums.TratamentoStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TratamentoResponse {
    private Long idTratamento;
    private String nome;
    private String descricao;
    private TratamentoStatus status;
    private LocalDateTime dataInicio;
    private LocalDateTime dataFim;
    private Long idPaciente;
    private Long idConsulta;
    private BigDecimal valorPago;
    private LocalDateTime dataPagamento;
}
