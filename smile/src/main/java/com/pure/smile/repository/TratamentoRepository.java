package com.pure.smile.repository;

import com.pure.smile.enums.TratamentoStatus;
import com.pure.smile.model.TratamentoModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class TratamentoRepository {
    private final JdbcTemplate jdbcTemplate;

    public TratamentoRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<TratamentoModel> rowMapper = (rs, rowNum) -> new TratamentoModel(
            rs.getLong("id_tratamento"),
            rs.getString("nome"),
            rs.getString("descricao"),
            TratamentoStatus.valueOf(rs.getString("status")),
            rs.getObject("data_inicio", LocalDateTime.class),
            rs.getObject("data_fim", LocalDateTime.class),
            rs.getBigDecimal("valor_pago"),
            rs.getObject("data_pagamento", LocalDateTime.class),
            rs.getLong("id_paciente"),
            rs.getLong("id_consulta")
    );

    public Long save(TratamentoModel tratamento) {
        String sql = "INSERT INTO dbo.Tratamento "
                + "(nome, descricao, status, data_inicio, data_fim, id_paciente, id_consulta) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql, new String[]{"id_tratamento"});
            statement.setString(1, tratamento.getNome());
            statement.setString(2, tratamento.getDescricao());
            statement.setString(3, tratamento.getStatus().name());
            statement.setObject(4, tratamento.getDataInicio());
            statement.setObject(5, tratamento.getDataFim());
            statement.setLong(6, tratamento.getIdPaciente());
            statement.setLong(7, tratamento.getIdConsulta());
            return statement;
        }, keyHolder);

        Number id = keyHolder.getKey();
        if (id == null) {
            throw new IllegalStateException("O banco não retornou o ID do tratamento criado");
        }
        return id.longValue();
    }

    public List<TratamentoModel> findAll() {
        return jdbcTemplate.query("SELECT * FROM dbo.Tratamento", rowMapper);
    }

    public TratamentoModel findById(Long id) {
        String sql = "SELECT * FROM dbo.Tratamento WHERE id_tratamento = ?";
        return jdbcTemplate.queryForObject(sql, rowMapper, id);
    }

    public int update(TratamentoModel tratamento) {
        String sql = "UPDATE dbo.Tratamento SET nome = ?, descricao = ?, status = ?, data_inicio = ?, "
                + "data_fim = ?, id_paciente = ?, id_consulta = ? "
                + "WHERE id_tratamento = ? AND data_pagamento IS NULL";
        return jdbcTemplate.update(sql,
                tratamento.getNome(), tratamento.getDescricao(), tratamento.getStatus().name(),
                tratamento.getDataInicio(), tratamento.getDataFim(), tratamento.getIdPaciente(),
                tratamento.getIdConsulta(), tratamento.getIdTratamento());
    }

    public int deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM dbo.TratamentoProcedimento WHERE id_tratamento = ?", id);
        return jdbcTemplate.update("DELETE FROM dbo.Tratamento WHERE id_tratamento = ?", id);
    }

    public int updateStatus(Long id, TratamentoStatus status) {
        String sql = "UPDATE dbo.Tratamento SET status = ? WHERE id_tratamento = ?";
        return jdbcTemplate.update(sql, status.name(), id);
    }

    public int registrarPagamento(Long id, BigDecimal valorPago, LocalDateTime dataPagamento) {
        String sql = "UPDATE dbo.Tratamento SET data_pagamento = ?, valor_pago = ? "
                + "WHERE id_tratamento = ? AND data_pagamento IS NULL";
        return jdbcTemplate.update(sql, dataPagamento, valorPago, id);
    }
}
