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

// TRILHA DE PACIENTES — a conta é gravada aqui antes do cadastro clínico em PacienteRepository.
@Repository
public class UserRepository {
    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Cada linha vira UserModel pelo construtor do Lombok, na ordem declarada dos atributos.
    // O null ocupa dataNasc: a data de nascimento fica na tabela específica, não em Usuario.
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
        // A lista de colunas define a ordem dos parâmetros ? do PreparedStatement abaixo.
        String query = "INSERT INTO dbo.Usuario (nome, email, senha, role, ativo) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        // KeyHolder guarda a chave gerada pelo IDENTITY do SQL Server.

        jdbcTemplate.update(connection -> {
            // A lambda recebe a conexão; pedimos que o driver devolva a coluna id_usuario.
            PreparedStatement ps = connection.prepareStatement(query, new String[]{"id_usuario"});
            ps.setString(1, usuario.getNome());
            // As posições JDBC começam em 1. setString envia texto como parâmetro, não como SQL.
            ps.setString(2, usuario.getEmail());
            ps.setString(3, usuario.getSenha());
            ps.setString(4, usuario.getRole().name());
            // name() fornece o nome exato do enum; true cria a conta ativa.
            ps.setBoolean(5, true);
            return ps;
        }, keyHolder);

        Number id = keyHolder.getKey();
        // Sem chave não conseguimos vincular o paciente: a exceção interrompe a transação.
        if (id == null) {
            throw new IllegalStateException("O banco não retornou o ID do usuário criado");
        }
        return id.longValue();
    }
    public List<UserModel> findAll() {
        // SELECT lê; * seleciona todas as colunas, e o mapper escolhe as usadas pelo model.
        String query = "SELECT * FROM dbo.Usuario";
        return jdbcTemplate.query(query, rowMapper);
    }
    public UserModel findById(Long id) {
        String query = "SELECT * FROM dbo.Usuario WHERE id_usuario = ?";
        return jdbcTemplate.queryForObject(query, rowMapper, id);
    }
    public int update(UserModel usuario) {
        // Atualiza apenas nome/email; a troca da senha tem um método separado.
        String query = "UPDATE dbo.Usuario SET nome = ?, email = ? WHERE id_usuario = ?";
        return jdbcTemplate.update(query, usuario.getNome(), usuario.getEmail(), usuario.getIdUser());
    }
    public UserModel findByEmail(String email) {
        // Usado no login: a lista vazia vira null; caso exista, devolvemos a primeira conta.
        var resultados = jdbcTemplate.query("SELECT * FROM dbo.Usuario WHERE email = ?", rowMapper, email);
        return resultados.isEmpty() ? null : resultados.getFirst();
    }

    public int updatePassword(Long id, String senha) {
        // O chamador deve fornecer o hash já gerado pelo PasswordEncoder.
        String query = "UPDATE dbo.Usuario SET senha = ? WHERE id_usuario = ?";
        return jdbcTemplate.update(query, senha, id);
    }

    public int deleteById(Long id) {
        // DELETE físico. O fluxo de pacientes não usa este método: chama deactivate.
        String query = "DELETE FROM dbo.Usuario WHERE id_usuario = ?";
        return jdbcTemplate.update(query, id);
    }
    public int deactivate(Long idUser) {
        // 0 corresponde a false no BIT: preserva cadastro e histórico, bloqueando a conta.
        String sql = "UPDATE dbo.Usuario SET ativo = 0 WHERE id_usuario = ?";
        return jdbcTemplate.update(sql, idUser);
    }

}
