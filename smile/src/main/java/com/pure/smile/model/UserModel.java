package com.pure.smile.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.pure.smile.enums.UsuarioRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserModel {
    private Long idUser;
    private String nome;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String senha;

    private String email;
    private LocalDate dataNasc;
    private UsuarioRole role;
    private boolean ativo;
    private LocalDateTime dataCriacao;
}
