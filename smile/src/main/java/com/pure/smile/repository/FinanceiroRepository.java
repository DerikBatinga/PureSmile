package com.pure.smile.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public class FinanceiroRepository {
    private final JdbcTemplate jdbc;
    public FinanceiroRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public record Item(Long idProcedimento, String nome, int quantidade, BigDecimal precoUnitario) {}
    public List<Item> itens(Long id) {
        return jdbc.query("SELECT p.id_procedimento, p.nome, tp.quantidade, COALESCE(tp.preco_unitario,p.valor) AS preco FROM dbo.TratamentoProcedimento tp JOIN dbo.Procedimento p ON p.id_procedimento=tp.id_procedimento WHERE tp.id_tratamento=?",
                (rs,n)-> new Item(rs.getLong(1),rs.getString(2),rs.getInt(3),rs.getBigDecimal(4)), id);
    }
    public BigDecimal total(Long id) {
        return itens(id).stream().map(i -> i.precoUnitario().multiply(BigDecimal.valueOf(i.quantidade()))).reduce(BigDecimal.ZERO,BigDecimal::add);
    }
    public void bloquear(Long id) {
        jdbc.queryForObject("SELECT id_tratamento FROM dbo.Tratamento WITH (UPDLOCK, ROWLOCK) WHERE id_tratamento=?", Long.class,id);
    }
    public void item(Long id, Long procedimento, int quantidade, BigDecimal preco) {
        if (jdbc.update("UPDATE dbo.TratamentoProcedimento SET quantidade=? WHERE id_tratamento=? AND id_procedimento=?",quantidade,id,procedimento)==0)
            jdbc.update("INSERT INTO dbo.TratamentoProcedimento(id_tratamento,id_procedimento,quantidade,preco_unitario) VALUES(?,?,?,?)",id,procedimento,quantidade,preco);
    }
    public void remover(Long id, Long procedimento) { jdbc.update("DELETE FROM dbo.TratamentoProcedimento WHERE id_tratamento=? AND id_procedimento=?",id,procedimento); }
    public record Cobranca(LocalDate vencimento,String metodoPagamento) {}
    public Cobranca cobranca(Long id) {
        return jdbc.queryForObject("SELECT vencimento, metodo_pagamento FROM dbo.Tratamento WHERE id_tratamento=?",
                (rs,n)->new Cobranca(rs.getObject(1,LocalDate.class),rs.getString(2)),id);
    }
    public void cobranca(Long id,LocalDate vencimento,String metodo) {
        jdbc.update("UPDATE dbo.Tratamento SET vencimento=?,metodo_pagamento=? WHERE id_tratamento=? AND data_pagamento IS NULL",vencimento,metodo,id);
    }
}
