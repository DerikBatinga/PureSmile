package com.pure.smile.repository;

import com.pure.smile.model.ConvenioModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ConvenioRepository {
    private final JdbcTemplate jdbcTemplate;
    public ConvenioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<ConvenioModel> rowMapper = (rs, rowNum) -> new ConvenioModel(
            rs.getLong("id_convenio"),
            rs.getString("nome"),
            rs.getString("email"),
            rs.getString("telefone"),
            rs.getString("cnpj"),
            rs.getBoolean("ativo"),
            rs.getString("cobertura_descricao")

    );

    public int save(ConvenioModel convenio) {
        String query = "INSERT INTO dbo.Convenio(nome, email, telefone, cnpj, cobertura_descricao) VALUES(?, ?, ?, ?, ?);";
        return jdbcTemplate.update(query, convenio.getNome(), convenio.getEmail(), convenio.getTelefone(),
                convenio.getCnpj(), convenio.getCoberturaDescricao());
    }
    public List<ConvenioModel> findAll() {
        String query = "SELECT * FROM dbo.Convenio";
        return jdbcTemplate.query(query, rowMapper);
    }
    public ConvenioModel findById(Long id) {
        String query = "SELECT * FROM dbo.Convenio WHERE id_convenio = ?";
        return jdbcTemplate.queryForObject(query, rowMapper, id);
    }
    public int update(ConvenioModel convenio) {
        String query = "UPDATE dbo.Convenio SET nome = ?, email = ?, telefone = ?, cnpj = ?, ativo = ?, cobertura_descricao = ? WHERE id_convenio = ?";
        return jdbcTemplate.update(query, convenio.getNome(), convenio.getEmail(), convenio.getTelefone(),
                convenio.getCnpj(), convenio.isAtivo(), convenio.getCoberturaDescricao(), convenio.getIdConvenio());
    }
    public int deleteById(Long id) {
        String query = "DELETE FROM dbo.Convenio WHERE id_convenio = ?";
        return jdbcTemplate.update(query, id);
    }

    public int deactivate(Long idConvenio) {
        String sql = "UPDATE dbo.Convenio SET ativo = 0 WHERE id_convenio = ?";
        return jdbcTemplate.update(sql, idConvenio);
    }
}
