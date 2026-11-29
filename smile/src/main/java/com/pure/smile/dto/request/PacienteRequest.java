package com.pure.smile.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

// TRILHA DE PACIENTES 5 — contrato do JSON recebido, separado do model usado internamente.
// As anotações são aplicadas quando o controller solicita @Valid ou @Validated.
@Data
public class PacienteRequest {
    // Interface marcadora: o grupo Cadastro acrescenta regras só ao criar um paciente.
    public interface Cadastro {}
    // NotBlank rejeita null, texto vazio e só espaços; Size limita o comprimento.
    @NotBlank(message = "Nome completo é obrigatório!")
    @Size(max = 150, message = "Nome deve ter no máximo 150 caracteres")
    private String nomeCompleto;

    // Só a criação ativa este grupo; por isso a edição não precisa reenviar CPF.
    @NotBlank(message = "CPF é obrigatório!", groups = Cadastro.class)
    // \\d na String Java representa \d no regex: onze dígitos, sem cálculo dos verificadores do CPF.
    @Pattern(regexp = "\\d{11}", message = "CPF deve conter 11 dígitos numéricos")
    private String cpf;

    // Formato de email é validado aqui; existência da caixa postal não é verificada.
    @NotBlank(message = "Email é obrigatório!")
    @Email(message = "Email inválido")
    @Size(max = 254, message = "Email deve ter no máximo 254 caracteres")
    private String email;

    // Size sozinha não exige preenchimento: o service exige senha ao criar, mas aceita omissão ao editar.
    @Size(min = 8, max = 72, message = "Senha deve ter entre 8 e 72 caracteres")
    private String senha;

    @Size(max = 30, message = "Sexo deve ter no máximo 30 caracteres")
    // (?i) ignora maiúscula/minúscula; ? permite zero ou uma letra. Pattern também aceita null.
    @Pattern(regexp = "(?i)[MF]?", message = "Informe M ou F no campo sexo")
    private String sexo;

    // Limita tamanho sem impor uma máscara de apresentação.
    @Size(max = 20, message = "Telefone deve ter no máximo 20 caracteres")
    private String telefone;

    // NotNull exige data; Past exige passado. LocalDate representa data sem hora.
    @NotNull(message = "Data de nascimento é obrigatória")
    @Past(message = "Data de nascimento deve ser no passado")
    private LocalDate dataNascimento;

    // null representa paciente sem convênio; quando informado, o service verifica a existência.
    private Long idConvenio;
}
