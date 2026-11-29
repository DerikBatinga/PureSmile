package com.pure.smile.dto.request;

import com.pure.smile.enums.TratamentoStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TratamentoRequest {
    @NotBlank(message = "Nome do tratamento é obrigatório!")
    @Size(max = 150, message = "Nome deve ter no máximo 150 caracteres")
    private String nome;

    @Size(max = 1000, message = "Descrição deve ter no máximo 1000 caracteres")
    private String descricao;

    private TratamentoStatus status;
    private LocalDateTime dataInicio;
    private LocalDateTime dataFim;

    @NotNull(message = "ID do paciente é obrigatório")
    private Long idPaciente;

    @NotNull(message = "ID da consulta é obrigatório")
    private Long idConsulta;
}
