package com.pure.smile.repository;

import com.pure.smile.enums.UsuarioRole;
import com.pure.smile.model.UserModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class UserRepository {
    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<UserModel> rowMapper = (rs, rowNum) -> new UserModel(
            rs.getLong("id_usuario"),
            rs.getString("nome"),
            rs.getString("senha"),
            rs.getString("email"),
            null,
            UsuarioRole.valueOf(rs.getString("role")),
            rs.getBoolean("ativo"),
            rs.getObject("data_criacao", LocalDateTime.class)
    );

    public Long save(UserModel usuario) {
        String query = "INSERT INTO dbo.Usuario (nome, email, senha, role, ativo) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(query, new String[]{"id_usuario"});
            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getEmail());
            ps.setString(3, usuario.getSenha());
            ps.setString(4, usuario.getRole().name());
            ps.setBoolean(5, true);
            return ps;
        }, keyHolder);

        Number id = keyHolder.getKey();
        if (id == null) {
            throw new IllegalStateException("O banco não retornou o ID do usuário criado");
        }
        return id.longValue();
    }
    public List<UserModel> findAll() {
        String query = "SELECT * FROM dbo.Usuario";
        return jdbcTemplate.query(query, rowMapper);
    }
    public UserModel findById(Long id) {
        String query = "SELECT * FROM dbo.Usuario WHERE id_usuario = ?";
        return jdbcTemplate.queryForObject(query, rowMapper, id);
    }
    public int update(UserModel usuario) {
        String query = "UPDATE dbo.Usuario SET nome = ?, email = ? WHERE id_usuario = ?";
        return jdbcTemplate.update(query, usuario.getNome(), usuario.getEmail(), usuario.getIdUser());
    }
    public UserModel findByEmail(String email) {
        var resultados = jdbcTemplate.query("SELECT * FROM dbo.Usuario WHERE email = ?", rowMapper, email);
        return resultados.isEmpty() ? null : resultados.getFirst();
    }

    public int updatePassword(Long id, String senha) {
        String query = "UPDATE dbo.Usuario SET senha = ? WHERE id_usuario = ?";
        return jdbcTemplate.update(query, senha, id);
    }

    public int deleteById(Long id) {
        String query = "DELETE FROM dbo.Usuario WHERE id_usuario = ?";
        return jdbcTemplate.update(query, id);
    }
    public int deactivate(Long idUser) {
        String sql = "UPDATE dbo.Usuario SET ativo = 0 WHERE id_usuario = ?";
        return jdbcTemplate.update(sql, idUser);
    }

}
