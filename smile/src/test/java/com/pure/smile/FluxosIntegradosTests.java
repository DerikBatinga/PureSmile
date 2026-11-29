package com.pure.smile;

import com.pure.smile.enums.*;
import com.pure.smile.model.*;
import com.pure.smile.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import io.github.cdimascio.dotenv.Dotenv;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FluxosIntegradosTests {
    @DynamicPropertySource static void banco(DynamicPropertyRegistry r) {
        var env=Dotenv.configure().ignoreIfMissing().load();
        for(String key:new String[]{"url","username","password"}) r.add("spring.datasource."+key,()->{
            String name="DB_"+key.toUpperCase(); String value=System.getenv(name);
            if(value==null)value=env.get(name);
            if(value!=null&&value.length()>1&&((value.startsWith("'")&&value.endsWith("'"))||(value.startsWith("\"")&&value.endsWith("\""))))value=value.substring(1,value.length()-1);
            return value;
        });
    }
    @Autowired MockMvc mvc;
    @Autowired UserRepository usuarios;
    @Autowired PacienteRepository pacientes;
    @Autowired DentistaRepository dentistas;
    @Autowired ConsultaRepository consultas;
    @Autowired TratamentoRepository tratamentos;
    @Autowired ProcedimentoRepository procedimentos;
    @Autowired ConvenioRepository convenios;
    @Autowired PasswordEncoder encoder;
    Long admin, paciente, outroPaciente, dentista, consulta, tratamento, procedimento;
    private Long usuario(String email,UsuarioRole role) {
        var u=new UserModel();u.setNome("Pessoa teste");u.setEmail(email);u.setRole(role);u.setSenha(encoder.encode("SenhaTeste123"));return usuarios.save(u);
    }
    private Long paciente(String email,String cpf) {
        Long user=usuario(email,UsuarioRole.PACIENTE);var p=new PacienteModel();p.setCpf(cpf);pacientes.save(user,p);
        return pacientes.findAll().stream().filter(x->x.getIdUser().equals(user)).findFirst().orElseThrow().getIdPaciente();
    }
    @BeforeEach void dados() {
        admin=usuario("admin-fluxo@example.test",UsuarioRole.ADMINISTRADOR);
        paciente=paciente("paciente-fluxo@example.test","78192345001");
        outroPaciente=paciente("outro-fluxo@example.test","78192345002");
        Long user=usuario("dentista-fluxo@example.test",UsuarioRole.DENTISTA);
        var d=new DentistaModel();d.setCro("CRO-FLUXO");dentistas.save(user,d);
        dentista=dentistas.findAll().stream().filter(x->x.getIdUser().equals(user)).findFirst().orElseThrow().getIdDentista();
        var c=new ConsultaModel();c.setIdPaciente(paciente);c.setIdDentista(dentista);c.setStatus(ConsultaStatus.AGENDADO);c.setDataConsulta(LocalDateTime.now().plusDays(2));consultas.save(c);
        consulta=consultas.findAll().stream().filter(x->x.getIdPaciente().equals(paciente)).findFirst().orElseThrow().getIdConsulta();
        var t=new TratamentoModel();t.setNome("Tratamento integrado");t.setIdPaciente(paciente);t.setIdConsulta(consulta);t.setStatus(TratamentoStatus.FINALIZADO);tratamento=tratamentos.save(t);
        var p=new ProcedimentoModel();p.setNome("Limpeza integrada");p.setValor(new BigDecimal("125.00"));procedimento=procedimentos.save(p);
    }
    private MockHttpSession login(String email) throws Exception {
        return (MockHttpSession)mvc.perform(post("/api/auth/login").with(csrf()).param("email",email).param("senha","SenhaTeste123"))
                .andExpect(status().isOk()).andReturn().getRequest().getSession(false);
    }
    @Test void loginRealCsrfLogoutEContaInativa() throws Exception {
        mvc.perform(get("/HTML/login.html")).andExpect(status().isOk());
        mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk()).andExpect(jsonPath("$.token").isNotEmpty());
        mvc.perform(post("/api/auth/login").param("email","admin-fluxo@example.test").param("senha","SenhaTeste123")).andExpect(status().isForbidden());
        mvc.perform(post("/api/auth/login").with(csrf()).param("email","admin-fluxo@example.test").param("senha","errada")).andExpect(status().isUnauthorized());
        var session=login("admin-fluxo@example.test");
        mvc.perform(get("/api/auth/me").session(session)).andExpect(status().isOk()).andExpect(jsonPath("$.role").value("ADMINISTRADOR")).andExpect(jsonPath("$.senha").doesNotExist());
        mvc.perform(post("/api/auth/logout").session(session).with(csrf())).andExpect(status().isNoContent());
        var outra=login("admin-fluxo@example.test");usuarios.deactivate(admin);
        mvc.perform(get("/api/auth/me").session(outra)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").with(csrf()).param("email","admin-fluxo@example.test").param("senha","SenhaTeste123")).andExpect(status().isUnauthorized());
    }
    @Test void pacienteNaoAcessaDadosDeOutroNemAlteraCadastros() throws Exception {
        var s=login("paciente-fluxo@example.test");
        mvc.perform(get("/api/pacientes").session(s)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].idPaciente").value(paciente));
        mvc.perform(get("/api/pacientes/{id}",outroPaciente).session(s)).andExpect(status().isForbidden());
        mvc.perform(get("/api/consultas").session(s)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/tratamentos").session(s)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/configuracoes").session(s)).andExpect(status().isForbidden());
        mvc.perform(get("/api/dentistas").session(s)).andExpect(status().isOk()).andExpect(jsonPath("$[0].cpf").isEmpty()).andExpect(jsonPath("$[0].email").isEmpty());
        mvc.perform(delete("/api/pacientes/{id}",outroPaciente).session(s).with(csrf())).andExpect(status().isForbidden());
        var doctor=login("dentista-fluxo@example.test");
        mvc.perform(get("/api/financeiro").session(doctor)).andExpect(status().isForbidden());
        mvc.perform(get("/api/pacientes").session(doctor)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cpf").doesNotExist());
        mvc.perform(get("/api/pacientes/{id}",paciente).session(doctor)).andExpect(status().isOk())
                .andExpect(jsonPath("$.cpf").doesNotExist()).andExpect(jsonPath("$.nomeCompleto").isNotEmpty());
        var adminSession=login("admin-fluxo@example.test");
        mvc.perform(get("/api/pacientes/{id}",paciente).session(adminSession)).andExpect(status().isOk())
                .andExpect(jsonPath("$.cpf").doesNotExist());
        mvc.perform(delete("/api/pacientes/{id}",paciente).session(doctor).with(csrf())).andExpect(status().isForbidden());
    }
    @Test void convenioPreservaEstadoAoEditar() throws Exception {
        var c=new ConvenioModel();c.setNome("Convênio fluxo");c.setCnpj("78192345000122");convenios.save(c);
        Long id=convenios.findAll().stream().filter(x->"78192345000122".equals(x.getCnpj())).findFirst().orElseThrow().getIdConvenio();
        var s=login("admin-fluxo@example.test");
        String json="{\"nome\":\"Convênio editado\",\"cnpj\":\"78192345000122\",\"email\":\"convenio@example.test\"}";
        mvc.perform(put("/api/convenios/{id}",id).session(s).with(csrf()).contentType(APPLICATION_JSON).content(json)).andExpect(status().isOk()).andExpect(jsonPath("$.ativo").value(true));
        convenios.deactivate(id);
        mvc.perform(put("/api/convenios/{id}",id).session(s).with(csrf()).contentType(APPLICATION_JSON).content(json)).andExpect(status().isOk()).andExpect(jsonPath("$.ativo").value(false));
    }
    @Test void financeiroCalculaPrecoHistoricoQuitaUmaVezEPreservaPrivacidade() throws Exception {
        var s=login("admin-fluxo@example.test");
        mvc.perform(put("/api/tratamentos/{id}/procedimentos",tratamento).session(s).with(csrf()).contentType(APPLICATION_JSON).content("{\"idProcedimento\":"+procedimento+",\"quantidade\":2}")).andExpect(status().isNoContent());
        var p=procedimentos.findById(procedimento);p.setValor(new BigDecimal("200.00"));procedimentos.update(p);
        mvc.perform(get("/api/financeiro/{id}",tratamento).session(s)).andExpect(status().isOk()).andExpect(jsonPath("$.valorTotal").value(250));
        mvc.perform(put("/api/financeiro/{id}",tratamento).session(s).with(csrf()).contentType(APPLICATION_JSON).content("{\"vencimento\":\"2020-01-01\",\"metodoPagamento\":\"PIX\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ATRASADO"));
        String pagar="{\"valorPago\":250,\"metodoPagamento\":\"PIX\"}";
        mvc.perform(post("/api/financeiro/{id}/pagamento",tratamento).session(s).with(csrf()).contentType(APPLICATION_JSON).content("{\"valorPago\":1,\"metodoPagamento\":\"PIX\"}")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/financeiro/{id}/pagamento",tratamento).session(s).with(csrf()).contentType(APPLICATION_JSON).content(pagar)).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PAGO"));
        mvc.perform(post("/api/financeiro/{id}/pagamento",tratamento).session(s).with(csrf()).contentType(APPLICATION_JSON).content(pagar)).andExpect(status().isBadRequest());
        var outro=login("outro-fluxo@example.test");
        mvc.perform(get("/api/financeiro/{id}",tratamento).session(outro)).andExpect(status().isForbidden());
        var proprio=login("paciente-fluxo@example.test");
        mvc.perform(post("/api/financeiro/{id}/pagamento",tratamento).session(proprio).with(csrf()).contentType(APPLICATION_JSON).content(pagar)).andExpect(status().isForbidden());
        mvc.perform(get("/api/financeiro").session(outro)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }
    @Test void preferenciasConfiguracoesESenhaPersistem() throws Exception {
        var s=login("admin-fluxo@example.test");
        mvc.perform(put("/api/auth/preferencias").session(s).with(csrf()).contentType(APPLICATION_JSON).content("{\"tema\":\"dark\",\"notificacoes\":false}")).andExpect(status().isOk());
        mvc.perform(get("/api/auth/preferencias").session(s)).andExpect(status().isOk()).andExpect(jsonPath("$.tema").value("dark")).andExpect(jsonPath("$.notificacoes").value(false));
        mvc.perform(put("/api/configuracoes").session(s).with(csrf()).contentType(APPLICATION_JSON).content("{\"nomeClinica\":\"Clínica teste\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.nomeClinica").value("Clínica teste"));
        mvc.perform(put("/api/auth/senha").session(s).with(csrf()).contentType(APPLICATION_JSON).content("{\"senhaAtual\":\"errada\",\"novaSenha\":\"NovaSenha123\"}")).andExpect(status().isBadRequest());
        mvc.perform(put("/api/auth/senha").session(s).with(csrf()).contentType(APPLICATION_JSON).content("{\"senhaAtual\":\"SenhaTeste123\",\"novaSenha\":\"NovaSenha123\"}")).andExpect(status().isNoContent());
        assertTrue(encoder.matches("NovaSenha123",usuarios.findById(admin).getSenha()));
    }
    @Test void perfilAtualizaIdentidadeEExigeNovoLogin() throws Exception {
        var s=login("admin-fluxo@example.test");
        mvc.perform(put("/api/auth/me").session(s).with(csrf()).contentType(APPLICATION_JSON)
                .content("{\"nomeCompleto\":\"Nome atualizado\",\"email\":\"admin-novo@example.test\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("admin-novo@example.test"));
        assertNotNull(usuarios.findByEmail("admin-novo@example.test"));
        login("admin-novo@example.test");
    }
    @Test void consultaApiAgendaRemarcaEFinalizaComIdentificadoresReais() throws Exception {
        var s=login("admin-fluxo@example.test");
        String data=LocalDateTime.now().plusDays(5).withNano(0).toString();
        String json="{\"idPaciente\":"+outroPaciente+",\"idDentista\":"+dentista+",\"dataConsulta\":\""+data+"\",\"observacao\":\"Consulta real\"}";
        mvc.perform(post("/api/consultas").session(s).with(csrf()).contentType(APPLICATION_JSON).content(json)).andExpect(status().isCreated());
        Long id=consultas.findAll().stream().filter(c->outroPaciente.equals(c.getIdPaciente())).findFirst().orElseThrow().getIdConsulta();
        mvc.perform(put("/api/consultas/{id}",id).session(s).with(csrf()).contentType(APPLICATION_JSON).content(json))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("AGENDADO"));
        mvc.perform(patch("/api/consultas/{id}/status",id).param("status","FINALIZADO").session(s).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(put("/api/consultas/{id}",id).session(s).with(csrf()).contentType(APPLICATION_JSON).content(json)).andExpect(status().isBadRequest());
        var pacienteSession=login("paciente-fluxo@example.test");
        mvc.perform(get("/api/consultas/{id}",id).session(pacienteSession)).andExpect(status().isForbidden());
    }
    @Test void cadastrosApiPersistemCamposDePacientesDentistasETratamentos() throws Exception {
        var s=login("admin-fluxo@example.test");
        String pacienteJson="{\"nomeCompleto\":\"Paciente API\",\"cpf\":\"78192345003\",\"email\":\"cadastro-paciente@example.test\",\"senha\":\"SenhaTeste123\",\"dataNascimento\":\"1995-03-10\"}";
        mvc.perform(post("/api/pacientes").session(s).with(csrf()).contentType(APPLICATION_JSON).content(pacienteJson)).andExpect(status().isCreated());
        var novo=pacientes.findAll().stream().filter(p->"78192345003".equals(p.getCpf())).findFirst().orElseThrow();
        String atualizacao=pacienteJson.replace("Paciente API","Paciente editado").replace("\"cpf\":\"78192345003\",","");
        mvc.perform(put("/api/pacientes/{id}",novo.getIdPaciente()).session(s).with(csrf()).contentType(APPLICATION_JSON).content(atualizacao))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nomeCompleto").value("Paciente editado")).andExpect(jsonPath("$.cpf").doesNotExist());
        assertEquals("78192345003",pacientes.findById(novo.getIdPaciente()).getCpf());
        mvc.perform(post("/api/pacientes").session(s).with(csrf()).contentType(APPLICATION_JSON).content(atualizacao)).andExpect(status().isBadRequest());
        mvc.perform(put("/api/pacientes/{id}",novo.getIdPaciente()).session(s).with(csrf()).contentType(APPLICATION_JSON).content(atualizacao.replace("\"Paciente editado\"","\"Paciente editado\",\"sexo\":\"X\""))).andExpect(status().isBadRequest());
        mvc.perform(put("/api/pacientes/{id}",novo.getIdPaciente()).session(s).with(csrf()).contentType(APPLICATION_JSON).content(atualizacao.replace("\"Paciente editado\"","\"Paciente editado\",\"sexo\":\"f\""))).andExpect(status().isOk()).andExpect(jsonPath("$.sexo").value("F"));
        String dentistaJson="{\"nomeCompleto\":\"Dentista API\",\"cpf\":\"78192345004\",\"email\":\"cadastro-dentista@example.test\",\"senha\":\"SenhaTeste123\",\"dataNascimento\":\"1990-02-15\",\"cro\":\"CRO-API-FLUXO\",\"especialidade\":\"Clínica geral\"}";
        mvc.perform(post("/api/dentistas").session(s).with(csrf()).contentType(APPLICATION_JSON).content(dentistaJson)).andExpect(status().isCreated());
        var d=dentistas.findAll().stream().filter(x->"CRO-API-FLUXO".equals(x.getCro())).findFirst().orElseThrow();
        mvc.perform(get("/api/dentistas/{id}",d.getIdDentista()).session(s)).andExpect(status().isOk())
                .andExpect(jsonPath("$.cpf").value("78192345004")).andExpect(jsonPath("$.dataNascimento").value("1990-02-15"));
        var doctor=login("cadastro-dentista@example.test");
        mvc.perform(patch("/api/consultas/{id}/status",consulta).session(doctor).with(csrf()).param("status","CANCELADO")).andExpect(status().isForbidden());
        mvc.perform(post("/api/tratamentos").session(s).with(csrf()).contentType(APPLICATION_JSON)
                .content("{\"nome\":\"Tratamento API\",\"idPaciente\":"+paciente+",\"idConsulta\":"+consulta+"}"))
                .andExpect(status().isCreated());
        var t=tratamentos.findAll().stream().filter(x->"Tratamento API".equals(x.getNome())).findFirst().orElseThrow();
        mvc.perform(get("/api/tratamentos/{id}",t.getIdTratamento()).session(s)).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("AGENDADO"));
    }
}
