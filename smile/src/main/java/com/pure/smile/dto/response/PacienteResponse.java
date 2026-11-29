package com.pure.smile.dto.response;

import lombok.Data;

import java.time.LocalDate;

// TRILHA DE PACIENTES 6 — contrato público de saída, preenchido por PacienteController.toResponse().
// CPF e senha não existem nesta classe: são omitidos da resposta, não apenas escondidos no HTML.
@Data
public class PacienteResponse {
    // ID da rota de paciente.
    private Long idPaciente;
    // ID da identidade vinculada; não assumir que é igual ao ID acima.
    private Long idUsuario;
    // Nome público do campo, correspondente a nome no model.
    private String nomeCompleto;
    private String email;
    private boolean ativo;
    private String sexo;
    private String telefone;
    // O conversor copia model.getDataNasc() para esta nomenclatura pública.
    private LocalDate dataNascimento;
    // Referência opcional; o front-end consulta a lista de convênios para mostrar seu nome.
    private Long idConvenio;
}
