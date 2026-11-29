package com.pure.smile.model;

import lombok.*;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@NoArgsConstructor
public class PacienteModel extends UserModel {
    private Long idPaciente;
    private String cpf;
    private String sexo;
    private String telefone;
    private Long idConvenio;
}
