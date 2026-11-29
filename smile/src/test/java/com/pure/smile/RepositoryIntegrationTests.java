package com.pure.smile;

import com.pure.smile.enums.ConsultaStatus;
import com.pure.smile.enums.TratamentoStatus;
import com.pure.smile.enums.UsuarioRole;
import com.pure.smile.model.*;
import com.pure.smile.repository.*;
import com.pure.smile.service.DentistaService;
import com.pure.smile.service.PacienteService;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RepositoryIntegrationTests {
    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        registry.add("spring.datasource.url", () -> setting("DB_URL", dotenv));
        registry.add("spring.datasource.username", () -> setting("DB_USERNAME", dotenv));
        registry.add("spring.datasource.password", () -> setting("DB_PASSWORD", dotenv));
    }

    private static String setting(String name, Dotenv dotenv) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            value = dotenv.get(name);
        }
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Configure " + name + " no arquivo .env ou no ambiente antes dos testes de banco");
        }
        if (value.length() >= 2 && ((value.startsWith("'") && value.endsWith("'"))
                || (value.startsWith("\"") && value.endsWith("\"")))) {
            value = value.substring(1, value.length() - 1);
        }
        return value;
    }

    @Autowired UserRepository usuarios;
    @Autowired ConvenioRepository convenios;
    @Autowired PacienteRepository pacientes;
    @Autowired DentistaRepository dentistas;
    @Autowired ConsultaRepository consultas;
    @Autowired ProcedimentoRepository procedimentos;
    @Autowired TratamentoRepository tratamentos;
    @Autowired PacienteService pacienteService;
    @Autowired DentistaService dentistaService;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired MockMvc mvc;

    @Test
    void apiDeProcedimentosFazCrudComAutenticacaoEValidacao() throws Exception {
        UserModel admin = new UserModel();
        admin.setNome("Admin teste"); admin.setEmail("api-admin@example.test");
        admin.setSenha(passwordEncoder.encode("senha-temporaria")); admin.setRole(UsuarioRole.ADMINISTRADOR);
        usuarios.save(admin);
        mvc.perform(get("/api/procedimentos")).andExpect(status().isUnauthorized());

        String nome = "Procedimento API " + UUID.randomUUID();
        String criar = "{\"nome\":\"" + nome + "\",\"descricao\":\"Descrição inicial\",\"preco\":75.50}";
        String location = mvc.perform(post("/api/procedimentos").with(user("api-admin@example.test").roles("ADMINISTRADOR")).with(csrf())
                        .contentType(APPLICATION_JSON).content(criar))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value(nome))
                .andExpect(jsonPath("$.preco").value(75.50))
                .andReturn().getResponse().getHeader("Location");
        assertNotNull(location);
        long id = Long.parseLong(location.substring(location.lastIndexOf('/') + 1));

        mvc.perform(get("/api/procedimentos/{id}", id).with(user("api-admin@example.test").roles("ADMINISTRADOR")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nome").value(nome));
        mvc.perform(get("/api/procedimentos").with(user("api-admin@example.test").roles("ADMINISTRADOR")))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].idProcedimento").exists());

        String atualizar = "{\"nome\":\"Atualizado\",\"preco\":80.00}";
        mvc.perform(put("/api/procedimentos/{id}", id).with(user("api-admin@example.test").roles("ADMINISTRADOR")).with(csrf())
                        .contentType(APPLICATION_JSON).content(atualizar))
                .andExpect(status().isOk()).andExpect(jsonPath("$.preco").value(80.00));
        mvc.perform(post("/api/procedimentos").with(user("api-admin@example.test").roles("ADMINISTRADOR")).with(csrf())
                        .contentType(APPLICATION_JSON).content("{\"nome\":\"Inválido\",\"preco\":-1}"))
                .andExpect(status().isBadRequest());

        mvc.perform(delete("/api/procedimentos/{id}", id).with(user("api-admin@example.test").roles("ADMINISTRADOR")).with(csrf()))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/procedimentos/{id}", id).with(user("api-admin@example.test").roles("ADMINISTRADOR")))
                .andExpect(status().isNotFound());
    }

    @Test
    void servicosCriamPerfisComSenhaCodificada() {
        String sufixo = UUID.randomUUID().toString().substring(0, 8);
        PacienteModel paciente = new PacienteModel();
        paciente.setNome("Paciente serviço");
        paciente.setEmail("paciente-servico-" + sufixo + "@example.test");
        paciente.setSenha("senha-temporaria");
        paciente.setCpf("8" + sufixo.replaceAll("[^0-9]", "0").substring(0, 8) + "02");
        pacienteService.criar(paciente);
        PacienteModel pacienteSalvo = pacienteService.listarTodos().stream()
                .filter(p -> paciente.getEmail().equals(p.getEmail())).findFirst().orElseThrow();
        UserModel usuarioPaciente = usuarios.findById(pacienteSalvo.getIdUser());
        assertEquals(UsuarioRole.PACIENTE, usuarioPaciente.getRole());
        assertTrue(passwordEncoder.matches("senha-temporaria", usuarioPaciente.getSenha()));

        DentistaModel dentista = new DentistaModel();
        dentista.setNome("Dentista serviço");
        dentista.setEmail("dentista-servico-" + sufixo + "@example.test");
        dentista.setSenha("outra-senha");
        dentista.setCro("CRO-S-" + sufixo);
        dentista.setEspecialidade("Clínica geral");
        dentistaService.criar(dentista);
        DentistaModel dentistaSalvo = dentistaService.listarTodos().stream()
                .filter(d -> dentista.getEmail().equals(d.getEmail())).findFirst().orElseThrow();
        UserModel usuarioDentista = usuarios.findById(dentistaSalvo.getIdUser());
        assertEquals(UsuarioRole.DENTISTA, usuarioDentista.getRole());
        assertTrue(passwordEncoder.matches("outra-senha", usuarioDentista.getSenha()));
    }

    @Test
    void cadastroCompletoUsaEsquemaSqlServerERetornaChaves() {
        String sufixo = UUID.randomUUID().toString().substring(0, 8);

        ConvenioModel convenio = new ConvenioModel();
        convenio.setNome("Convênio teste " + sufixo);
        assertEquals(1, convenios.save(convenio));
        Long idConvenio = convenios.findAll().stream()
                .filter(c -> convenio.getNome().equals(c.getNome()))
                .findFirst().orElseThrow().getIdConvenio();
        convenio.setIdConvenio(idConvenio);
        convenio.setTelefone("1133334444");
        convenio.setAtivo(true);
        assertEquals(1, convenios.update(convenio));
        assertEquals("1133334444", convenios.findById(idConvenio).getTelefone());

        PacienteModel paciente = new PacienteModel();
        paciente.setNome("Paciente teste");
        paciente.setEmail("paciente-" + sufixo + "@example.test");
        paciente.setSenha("hash-de-teste");
        paciente.setRole(UsuarioRole.PACIENTE);
        paciente.setCpf("1" + sufixo.replaceAll("[^0-9]", "0").substring(0, 8) + "01");
        paciente.setDataNasc(LocalDate.of(2000, 1, 1));
        paciente.setIdConvenio(idConvenio);
        Long idUsuarioPaciente = usuarios.save(paciente);
        assertEquals(1, pacientes.save(idUsuarioPaciente, paciente));
        PacienteModel salvo = pacientes.findAll().stream()
                .filter(p -> idUsuarioPaciente.equals(p.getIdUser())).findFirst().orElseThrow();
        assertEquals(idConvenio, salvo.getIdConvenio());
        assertEquals(paciente.getEmail(), salvo.getEmail());
        assertNotNull(salvo.getDataNasc());
        salvo.setTelefone("11999990000");
        assertEquals(1, pacientes.update(salvo));
        assertEquals("11999990000", pacientes.findById(salvo.getIdPaciente()).getTelefone());
        paciente.setIdUser(idUsuarioPaciente);
        paciente.setNome("Paciente atualizado");
        assertEquals(1, usuarios.update(paciente));
        assertEquals("Paciente atualizado", usuarios.findById(idUsuarioPaciente).getNome());

        DentistaModel dentista = new DentistaModel();
        dentista.setNome("Dentista teste");
        dentista.setEmail("dentista-" + sufixo + "@example.test");
        dentista.setSenha("hash-de-teste");
        dentista.setRole(UsuarioRole.DENTISTA);
        dentista.setCro("CRO-" + sufixo);
        Long idUsuarioDentista = usuarios.save(dentista);
        assertEquals(1, dentistas.save(idUsuarioDentista, dentista));
        DentistaModel dentistaSalvo = dentistas.findAll().stream()
                .filter(d -> idUsuarioDentista.equals(d.getIdUser())).findFirst().orElseThrow();
        assertEquals(dentista.getEmail(), dentistaSalvo.getEmail());
        dentistaSalvo.setEspecialidade("Clínica geral");
        assertEquals(1, dentistas.update(dentistaSalvo));
        assertEquals("Clínica geral", dentistas.findById(dentistaSalvo.getIdDentista()).getEspecialidade());

        ConsultaModel consulta = new ConsultaModel();
        consulta.setDataConsulta(LocalDateTime.now().plusDays(2).withNano(0));
        consulta.setStatus(ConsultaStatus.AGENDADO);
        consulta.setIdPaciente(salvo.getIdPaciente());
        consulta.setIdDentista(dentistaSalvo.getIdDentista());
        assertEquals(1, consultas.save(consulta));
        ConsultaModel consultaSalva = consultas.findAll().stream()
                .filter(c -> salvo.getIdPaciente().equals(c.getIdPaciente())).findFirst().orElseThrow();
        assertTrue(consultas.existsConflict(dentistaSalvo.getIdDentista(), consulta.getDataConsulta(), 0L));
        assertEquals(ConsultaStatus.AGENDADO, consultaSalva.getStatus());
        consultaSalva.setObservacoes("Reagendada");
        assertEquals(1, consultas.update(consultaSalva));
        assertEquals("Reagendada", consultas.findById(consultaSalva.getIdConsulta()).getObservacoes());

        ProcedimentoModel procedimento = new ProcedimentoModel();
        procedimento.setNome("Limpeza teste " + sufixo);
        procedimento.setValor(new BigDecimal("123.45"));
        Long idProcedimento = procedimentos.save(procedimento);
        assertNotNull(idProcedimento);
        assertEquals("Limpeza teste " + sufixo, procedimentos.findById(idProcedimento).getNome());
        ProcedimentoModel procedimentoSalvo = procedimentos.findAll().stream()
                .filter(p -> procedimento.getNome().equals(p.getNome())).findFirst().orElseThrow();
        assertEquals(0, new BigDecimal("123.45").compareTo(procedimentoSalvo.getValor()));
        procedimentoSalvo.setValor(new BigDecimal("130.00"));
        assertEquals(1, procedimentos.update(procedimentoSalvo));
        assertEquals(0, new BigDecimal("130.00").compareTo(procedimentos.findById(procedimentoSalvo.getIdProcedimento()).getValor()));

        TratamentoModel tratamento = new TratamentoModel();
        tratamento.setNome("Tratamento teste " + sufixo);
        tratamento.setStatus(TratamentoStatus.AGENDADO);
        tratamento.setIdPaciente(salvo.getIdPaciente());
        tratamento.setIdConsulta(consultaSalva.getIdConsulta());
        Long idTratamento = tratamentos.save(tratamento);
        assertEquals(consultaSalva.getIdConsulta(), tratamentos.findById(idTratamento).getIdConsulta());
        tratamento.setIdTratamento(idTratamento);
        tratamento.setDescricao("Descrição atualizada");
        assertEquals(1, tratamentos.update(tratamento));
        assertEquals("Descrição atualizada", tratamentos.findById(idTratamento).getDescricao());
        assertEquals(1, tratamentos.registrarPagamento(idTratamento, new BigDecimal("123.45"), LocalDateTime.now()));
        assertEquals(0, new BigDecimal("123.45").compareTo(tratamentos.findById(idTratamento).getValorPago()));
        assertEquals(0, tratamentos.update(tratamento));
    }
}
