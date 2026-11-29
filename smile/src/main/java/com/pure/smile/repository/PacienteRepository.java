package com.pure.smile.repository;

import com.pure.smile.enums.UsuarioRole;
import com.pure.smile.model.PacienteModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public class PacienteRepository {
    private final JdbcTemplate jdbcTemplate;

    public PacienteRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    private static final String SQL_JOIN = """
SELECT u.id_usuario, u.nome, u.email, u.role, u.ativo, u.data_criacao,
       p.id_paciente, p.cpf, p.sexo, p.telefone, p.data_nasc, p.id_convenio
FROM dbo.Paciente p
JOIN dbo.Usuario u ON u.id_usuario = p.id_usuario
    """;

    private final RowMapper<PacienteModel> rowMapper = (rs, rowNum) -> {
        PacienteModel p = new PacienteModel();
        p.setIdUser(rs.getLong("id_usuario"));
        p.setNome(rs.getString("nome"));
        p.setEmail(rs.getString("email"));
        p.setRole(UsuarioRole.valueOf(rs.getString("role")));
        p.setAtivo(rs.getBoolean("ativo"));
        p.setDataCriacao(rs.getObject("data_criacao", LocalDateTime.class));
        p.setIdPaciente(rs.getLong("id_paciente"));
        p.setCpf(rs.getString("cpf"));
        p.setSexo(rs.getString("sexo"));
        p.setTelefone(rs.getString("telefone"));
        p.setDataNasc(rs.getObject("data_nasc", java.time.LocalDate.class));
        p.setIdConvenio(rs.getObject("id_convenio", Long.class));
        return p;
    };

    public int save(Long idUser, PacienteModel paciente) {
        String sql = "INSERT INTO dbo.Paciente (id_usuario, cpf, sexo, telefone, data_nasc, id_convenio) VALUES (?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql, idUser, paciente.getCpf(), paciente.getSexo(),
                paciente.getTelefone(), paciente.getDataNasc(), paciente.getIdConvenio());
    }
    public List<PacienteModel> findAll() {
        return jdbcTemplate.query(SQL_JOIN, rowMapper);
    }
    public PacienteModel findById(Long id) {
        return jdbcTemplate.queryForObject(SQL_JOIN + " WHERE p.id_paciente = ?", rowMapper, id);
    }
    public int update(PacienteModel paciente) {
        String sql = "UPDATE dbo.Paciente SET cpf = ?, sexo = ?, telefone = ?, data_nasc = ?, id_convenio = ? WHERE id_paciente = ?";
        return jdbcTemplate.update(sql, paciente.getCpf(), paciente.getSexo(), paciente.getTelefone(),
                paciente.getDataNasc(), paciente.getIdConvenio(), paciente.getIdPaciente());
    }
}
