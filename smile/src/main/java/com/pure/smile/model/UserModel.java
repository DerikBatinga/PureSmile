package com.pure.smile.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.pure.smile.enums.UsuarioRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

// TRILHA DE PACIENTES 3 — dados internos compartilhados por pacientes e dentistas.
// Não é uma entidade JPA: as tabelas são acessadas por SQL explícito nos repositories.
// Lombok gera getters, setters, equals/hashCode e toString; não registrar este objeto em logs com senha.
@Data
// Permite criar o objeto sem argumentos e preencher seus campos depois.
@NoArgsConstructor
// Gera também um construtor com os campos, utilizado no mapeamento JDBC de usuário.
@AllArgsConstructor
public class UserModel {
    // Identificador da tabela Usuario; pode ser diferente de idPaciente.
    private Long idUser;
    // Nome interno; o DTO usa o nome público nomeCompleto.
    private String nome;

    // Impede saída da senha pelo Jackson; não protege automaticamente toString, logs ou o banco.
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    // Na criação recebe texto de entrada; o service o substitui por hash antes da gravação.
    private String senha;

    // Usado como identidade no login por email.
    private String email;
    // Data sem horário; LocalDateTime abaixo inclui horário.
    private LocalDate dataNasc;
    // Enum limita os papéis reconhecidos pelo código: paciente, dentista e administrador.
    private UsuarioRole role;
    // boolean primitivo só possui true/false; o getter gerado se chama isAtivo().
    private boolean ativo;
    // Data/hora que a leitura do banco preenche.
    private LocalDateTime dataCriacao;
}
