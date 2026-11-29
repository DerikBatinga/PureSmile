package com.pure.smile.repository;

import com.pure.smile.model.ProcedimentoModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;

@Repository
public class ProcedimentoRepository {
    private final JdbcTemplate jdbcTemplate;

    public ProcedimentoRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<ProcedimentoModel> rowMapper = (rs, rowNum) -> new ProcedimentoModel(
            rs.getLong("id_procedimento"),
            rs.getString("nome"),
            rs.getString("descricao"),
            rs.getBigDecimal("valor")
    );

    public Long save(ProcedimentoModel procedimento) {
        String query = "INSERT INTO dbo.Procedimento (nome, descricao, valor) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(query, new String[]{"id_procedimento"});
            ps.setString(1, procedimento.getNome());
            ps.setString(2, procedimento.getDescricao());
            ps.setBigDecimal(3, procedimento.getValor());
            return ps;
        }, keyHolder);
        Number id = keyHolder.getKey();
        if (id == null) {
            throw new IllegalStateException("O banco não retornou o ID do procedimento criado");
        }
        return id.longValue();
    }
    public List<ProcedimentoModel> findAll() {
        String query = "SELECT * FROM dbo.Procedimento";
        return jdbcTemplate.query(query, rowMapper);
    }
    public ProcedimentoModel findById(Long id) {
        String query = "SELECT * FROM dbo.Procedimento WHERE id_procedimento = ? ";
        return jdbcTemplate.queryForObject(query, rowMapper, id);
    }

    public int update(ProcedimentoModel procedimento) {
        String query = "UPDATE dbo.Procedimento SET nome = ?, descricao = ?, valor = ? WHERE id_procedimento = ?";
        return jdbcTemplate.update(query, procedimento.getNome(), procedimento.getDescricao(),
                procedimento.getValor(), procedimento.getIdProcedimento());
    }

    public int deleteById(Long id) {
        String query = "DELETE FROM dbo.Procedimento  WHERE id_procedimento = ? ";
        return jdbcTemplate.update(query, id);
    }
}
