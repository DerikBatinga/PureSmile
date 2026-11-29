package com.pure.smile.repository;

import com.pure.smile.enums.UsuarioRole;
import com.pure.smile.model.PacienteModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

// TRILHA DE PACIENTES — persistência JDBC. Não há JPA aqui: o SQL é escrito explicitamente.
// @Repository registra o componente de acesso a dados; JdbcTemplate executa SQL e mapeia resultados.
@Repository
public class PacienteRepository {
    private final JdbcTemplate jdbcTemplate;

    public PacienteRepository(JdbcTemplate jdbcTemplate) {
        // O Spring entrega um JdbcTemplate ligado ao DataSource de application.properties.
        this.jdbcTemplate = jdbcTemplate;
    }


    // static final é a referência compartilhada e não reatribuível da consulta-base.
    // As aspas triplas delimitam um texto multilinha. u e p são apelidos das tabelas.
    // JOIN une cada Paciente à sua conta Usuario por id_usuario, formando um model completo.
    private static final String SQL_JOIN = """
SELECT u.id_usuario, u.nome, u.email, u.role, u.ativo, u.data_criacao,
       p.id_paciente, p.cpf, p.sexo, p.telefone, p.data_nasc, p.id_convenio
FROM dbo.Paciente p
JOIN dbo.Usuario u ON u.id_usuario = p.id_usuario
    """;

    // RowMapper converte UMA linha em objeto. rs é o ResultSet; rowNum é o índice da linha.
    // A lambda é chamada pelo JdbcTemplate para cada resultado, sem escrevermos um laço manual.
    private final RowMapper<PacienteModel> rowMapper = (rs, rowNum) -> {
        PacienteModel p = new PacienteModel();
        p.setIdUser(rs.getLong("id_usuario"));
        p.setNome(rs.getString("nome"));
        p.setEmail(rs.getString("email"));
        p.setRole(UsuarioRole.valueOf(rs.getString("role")));
        // valueOf transforma o nome salvo no banco em enum; getBoolean lê o BIT como boolean.
        p.setAtivo(rs.getBoolean("ativo"));
        p.setDataCriacao(rs.getObject("data_criacao", LocalDateTime.class));
        // Os campos seguintes vêm da tabela Paciente; os anteriores vieram de Usuario.
        p.setIdPaciente(rs.getLong("id_paciente"));
        p.setCpf(rs.getString("cpf"));
        p.setSexo(rs.getString("sexo"));
        p.setTelefone(rs.getString("telefone"));
        p.setDataNasc(rs.getObject("data_nasc", java.time.LocalDate.class));
        // getObject(..., Long.class) preserva null quando não existe convênio.
        p.setIdConvenio(rs.getObject("id_convenio", Long.class));
        return p;
    };

    public int save(Long idUser, PacienteModel paciente) {
        // INSERT cria a linha. Cada ? recebe o argumento da mesma posição, sem concatenar dados.
        String sql = "INSERT INTO dbo.Paciente (id_usuario, cpf, sexo, telefone, data_nasc, id_convenio) VALUES (?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql, idUser, paciente.getCpf(), paciente.getSexo(),
                paciente.getTelefone(), paciente.getDataNasc(), paciente.getIdConvenio());
    }
    public List<PacienteModel> findAll() {
        // query devolve uma lista: uma conversão pelo rowMapper para cada linha do SELECT.
        return jdbcTemplate.query(SQL_JOIN, rowMapper);
    }
    public PacienteModel findById(Long id) {
        // WHERE restringe pelo ID; queryForObject espera uma linha e lança exceção se não achar.
        return jdbcTemplate.queryForObject(SQL_JOIN + " WHERE p.id_paciente = ?", rowMapper, id);
    }
    public int update(PacienteModel paciente) {
        // UPDATE altera a linha indicada por WHERE; o CPF já foi preservado no service.
        // update do JdbcTemplate retorna a quantidade de linhas afetadas, e não um model.
        String sql = "UPDATE dbo.Paciente SET cpf = ?, sexo = ?, telefone = ?, data_nasc = ?, id_convenio = ? WHERE id_paciente = ?";
        return jdbcTemplate.update(sql, paciente.getCpf(), paciente.getSexo(), paciente.getTelefone(),
                paciente.getDataNasc(), paciente.getIdConvenio(), paciente.getIdPaciente());
    }
}
