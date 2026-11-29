package com.pure.smile.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.Map;

// TRILHA DE PACIENTES — vínculo entre a conta autenticada e seu cadastro de paciente/dentista.
@Repository
public class ContaRepository {
    private final JdbcTemplate jdbc;
    public ContaRepository(JdbcTemplate jdbc) { this.jdbc=jdbc; }
    public record Vinculos(Long idPaciente, Long idDentista) {}
    // record agrupa valores e gera acessores; um vínculo ausente é representado por null.
    public Vinculos vinculos(Long usuario) {
        // Estas consultas partem de idUsuario para descobrir os IDs usados nas rotas clínicas.
        var pacientes=jdbc.queryForList("SELECT id_paciente FROM dbo.Paciente WHERE id_usuario=?",Long.class,usuario);
        var dentistas=jdbc.queryForList("SELECT id_dentista FROM dbo.Dentista WHERE id_usuario=?",Long.class,usuario);
        return new Vinculos(pacientes.isEmpty()?null:pacientes.getFirst(),dentistas.isEmpty()?null:dentistas.getFirst());
    }
    public boolean donoPaciente(Long paciente,Long usuario) {
        // COUNT(*) conta linhas que atendem ÀS DUAS condições; > 0 responde se é a mesma pessoa.
        // Os dois ? recebem paciente e usuario nesta ordem, como parâmetros de SQL.
        return jdbc.queryForObject("SELECT COUNT(*) FROM dbo.Paciente WHERE id_paciente=? AND id_usuario=?",Integer.class,paciente,usuario)>0;
    }
    public boolean donoDentista(Long dentista,Long usuario) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM dbo.Dentista WHERE id_dentista=? AND id_usuario=?",Integer.class,dentista,usuario)>0;
    }
    public record Preferencias(String tema,boolean notificacoes) {}
    public Preferencias preferencias(Long usuario) {
        var itens=jdbc.query("SELECT tema,notificacoes FROM dbo.UsuarioPreferencia WHERE id_usuario=?",(rs,n)->new Preferencias(rs.getString(1),rs.getBoolean(2)),usuario);
        return itens.isEmpty()?new Preferencias("light",true):itens.getFirst();
    }
    public void preferencias(Long usuario,Preferencias p) {
        if(jdbc.update("UPDATE dbo.UsuarioPreferencia SET tema=?,notificacoes=? WHERE id_usuario=?",p.tema(),p.notificacoes(),usuario)==0)
            jdbc.update("INSERT INTO dbo.UsuarioPreferencia(id_usuario,tema,notificacoes) VALUES(?,?,?)",usuario,p.tema(),p.notificacoes());
    }
    public Map<String,String> configuracoes() {
        var valores=new java.util.LinkedHashMap<String,String>();
        jdbc.query("SELECT chave,valor FROM dbo.Configuracao",rs->{valores.put(rs.getString(1),rs.getString(2));});
        return valores;
    }
    public void configuracao(String chave,String valor) {
        if(jdbc.update("UPDATE dbo.Configuracao SET valor=? WHERE chave=?",valor,chave)==0)
            jdbc.update("INSERT INTO dbo.Configuracao(chave,valor) VALUES(?,?)",chave,valor);
    }
}
