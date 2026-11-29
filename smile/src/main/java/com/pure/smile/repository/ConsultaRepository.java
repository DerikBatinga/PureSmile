package com.pure.smile.repository;

import com.pure.smile.enums.ConsultaStatus;
import com.pure.smile.model.ConsultaModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public class ConsultaRepository {
    private final JdbcTemplate jdbcTemplate;

    public ConsultaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<ConsultaModel> rowMapper = (rs, rowNum) -> new ConsultaModel(
            rs.getLong("id_consulta"),
            rs.getString("observacoes"),
            ConsultaStatus.valueOf(rs.getString("status")),
            rs.getObject("data_hora", LocalDateTime.class),
            rs.getLong("id_paciente"),
            rs.getLong("id_dentista")
    );
    public int save(ConsultaModel consulta) {
        String query = "INSERT INTO dbo.Consulta (observacoes, status, data_hora, id_paciente, id_dentista) VALUES(?, ?, ?, ?, ?)";
        return jdbcTemplate.update(query, consulta.getObservacoes(), consulta.getStatus().name(),
                consulta.getDataConsulta(), consulta.getIdPaciente(), consulta.getIdDentista());
    }
    public List<ConsultaModel> findAll() {
        String query = "SELECT * FROM dbo.Consulta";
        return jdbcTemplate.query(query, rowMapper);
    }
    public ConsultaModel findById(Long id) {
        String query = "SELECT * FROM dbo.Consulta WHERE id_consulta = ?";
        return jdbcTemplate.queryForObject(query, rowMapper, id);
    }
    public int update(ConsultaModel consulta) {
        String query = "UPDATE dbo.Consulta SET observacoes = ?, status = ?, data_hora = ?, id_paciente = ?, id_dentista = ? WHERE id_consulta = ?";
        return jdbcTemplate.update(query, consulta.getObservacoes(), consulta.getStatus().name(),
                consulta.getDataConsulta(), consulta.getIdPaciente(), consulta.getIdDentista(), consulta.getIdConsulta());
    }
    public int deleteById(Long id) {
        String query = "DELETE FROM dbo.Consulta WHERE id_consulta = ?";
        return jdbcTemplate.update(query, id);
    }
    public int updateStatus(Long idConsulta, ConsultaStatus status) {
        String sql = "UPDATE dbo.Consulta SET status = ? WHERE id_consulta = ?";
        return jdbcTemplate.update(sql, status.name(), idConsulta);
    }

    public boolean existsConflict(Long idDentista, LocalDateTime dataHora, Long idIgnorar) {
        String sql = "SELECT COUNT(*) FROM dbo.Consulta "
                + "WHERE id_dentista = ? AND data_hora = ? AND status = ? AND id_consulta <> ?";
        Integer total = jdbcTemplate.queryForObject(sql, Integer.class,
                idDentista, dataHora, ConsultaStatus.AGENDADO.name(), idIgnorar);
        return total != null && total > 0;
    }
}
