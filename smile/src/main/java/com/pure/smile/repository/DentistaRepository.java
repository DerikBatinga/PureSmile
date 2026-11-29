package com.pure.smile.repository;

import com.pure.smile.enums.UsuarioRole;
import com.pure.smile.model.DentistaModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public class DentistaRepository {
    private final JdbcTemplate jdbcTemplate;

    public DentistaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final String SQL_JOIN = """
    SELECT u.id_usuario, u.nome, u.email, u.role, u.ativo, u.data_criacao,
           d.id_dentista, d.cro, d.telefone, d.especialidade, d.cpf, d.data_nasc
    FROM dbo.Dentista d
    JOIN dbo.Usuario u ON u.id_usuario = d.id_usuario
    """;

    private final RowMapper<DentistaModel> rowMapper = (rs, rowNum) -> {
        DentistaModel d = new DentistaModel();
        d.setIdUser(rs.getLong("id_usuario"));
        d.setNome(rs.getString("nome"));
        d.setEmail(rs.getString("email"));
        d.setRole(UsuarioRole.valueOf(rs.getString("role")));
        d.setAtivo(rs.getBoolean("ativo"));
        d.setDataCriacao(rs.getObject("data_criacao", LocalDateTime.class));
        d.setIdDentista(rs.getLong("id_dentista"));
        d.setCro(rs.getString("cro"));
        d.setCpf(rs.getString("cpf"));
        d.setDataNasc(rs.getObject("data_nasc", java.time.LocalDate.class));
        d.setTelefone(rs.getString("telefone"));
        d.setEspecialidade(rs.getString("especialidade"));
        return d;
    };

    public int save(Long idUser, DentistaModel dentista) {
        String sql = "INSERT INTO dbo.Dentista (id_usuario, cro, telefone, especialidade, cpf, data_nasc) VALUES (?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql, idUser, dentista.getCro(), dentista.getTelefone(), dentista.getEspecialidade(), dentista.getCpf(), dentista.getDataNasc());
    }
    public List<DentistaModel> findAll() {
        return jdbcTemplate.query(SQL_JOIN, rowMapper);
    }
    public DentistaModel findById(Long id) {
        return jdbcTemplate.queryForObject(SQL_JOIN + " WHERE d.id_dentista = ?", rowMapper, id);
    }
    public int update(DentistaModel dentista) {
        String sql = "UPDATE dbo.Dentista SET cro = ?, telefone = ?, especialidade = ?, cpf = ?, data_nasc = ? WHERE id_dentista = ?";
        return jdbcTemplate.update(sql, dentista.getCro(), dentista.getTelefone(),
                dentista.getEspecialidade(), dentista.getCpf(), dentista.getDataNasc(), dentista.getIdDentista());
    }
}
