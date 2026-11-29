package com.pure.smile.model;

import com.pure.smile.enums.TratamentoPagamento;
import com.pure.smile.enums.TratamentoStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.pure.smile.service.exception.RegraDeNegocioException.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TratamentoModel {
 private Long idTratamento;
 private String nome;
 private String descricao;
 private TratamentoStatus statusTratamento;
 private LocalDateTime dataInicio;
 private LocalDateTime dataFim;
 private BigDecimal pagamento;
 private LocalDateTime dataPagamento;
 private Long idPaciente;
 private Long idConsulta;
 private TratamentoPagamento TratamentoPagamento;

 public boolean isPago() {
  return dataPagamento != null;
 }
 public void pagar() {
  if (isPago()) {
   throw new ValidacaoException("Tratamento já foi pago");
  }
  this.dataPagamento = LocalDateTime.now();
 }
}
