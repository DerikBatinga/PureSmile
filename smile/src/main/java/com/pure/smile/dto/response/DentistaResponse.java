package com.pure.smile.dto.response;

import com.pure.smile.enums.UsuarioRole;
import lombok.Data;

import java.time.LocalDate;

@Data
public class DentistaResponse {
    private String cpf;
    private Long idUsuario;
    private Long idDentista;
    private String nomeCompleto;
    private String cro;
    private String email;
    private String telefone;
    private String especialidade;
    private LocalDate dataNascimento;
    private boolean ativo;
    private UsuarioRole role;
}
