package com.pure.smile.model;

import lombok.*;

// TRILHA DE PACIENTES 4 — model interno; em seguida, leia PacienteRequest e PacienteResponse.
@Data
// Inclui o estado herdado de UserModel nos métodos de igualdade gerados pelo Lombok.
@EqualsAndHashCode(callSuper = true)
// Inclui a classe mãe no toString: cuidado, ela contém o campo senha.
@ToString(callSuper = true)
@NoArgsConstructor
// extends herda os campos e métodos de UserModel, como nome, email, senha e getIdUser().
public class PacienteModel extends UserModel {
    // ID específico de paciente, usado em /api/pacientes/{id}.
    private Long idPaciente;
    // Identificador interno: não deve ser copiado para PacienteResponse.
    private String cpf;
    // A entrada HTTP é normalizada para M/F ou null no controller.
    private String sexo;
    private String telefone;
    // Guarda apenas o ID da relação; não carrega automaticamente um objeto ConvenioModel.
    private Long idConvenio;
}
