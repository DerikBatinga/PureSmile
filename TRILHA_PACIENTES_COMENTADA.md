# Trilha comentada do PureSmile: do núcleo à tela de pacientes

Material preparado a partir do código atual do projeto em 29/11/2026.

## Como usar esta trilha

Esta é uma trilha vertical: vamos acompanhar **pacientes** atravessando inicialização, banco, segurança, front-end, controller, service e repository. Depois acompanharemos a resposta voltando à tela. Ao entender esse caminho, vocês terão uma base concreta para estudar consultas, tratamentos e financeiro.

Além deste documento, os arquivos da trilha de pacientes agora possuem comentários no próprio código, identificados por `TRILHA DE PACIENTES`. Os trechos abaixo foram selecionados do projeto e reformatados para leitura; não representam todos os arquivos completos. Quando um trecho for apenas uma parte de um método, isso estará indicado. Não copiem esses recortes por cima das classes.

Há duas ordens diferentes:

- **Ordem de estudo:** aprender as peças necessárias, da base ao fluxo completo.
- **Ordem de execução:** o percurso que uma requisição faz depois que o sistema já está ligado.

### Mapa da leitura

| Etapa | O que você vai entender | Arquivo principal |
| --- | --- | --- |
| 1 | Como o servidor nasce | `SmileApplication.java` |
| 2 | Como ele encontra o banco e as telas | `application.properties`, `WebConfig.java` |
| 3 | Onde usuário e paciente são armazenados | `db/schema.sql` |
| 4 | Como esses dados viram objetos Java | `UserModel.java`, `PacienteModel.java` |
| 5 | O que pode entrar e sair da API | `PacienteRequest.java`, `PacienteResponse.java` |
| 6 | Quem cria os objetos e fornece dependências | Construtores e anotações Spring |
| 7 | Como login e permissões protegem o caminho | Segurança e `Acesso.java` |
| 8 | Como o formulário vira uma requisição | `pacientes.html`, `app.js`, `api.js` |
| 9 | Como o cliente HTTP envia os dados | `api.js` |
| 10 | Como o controller recebe e converte | `PacienteController.java` |
| 11 | Como as regras são aplicadas | `PacienteService.java` |
| 12 | Como o usuário é gravado e recebe um ID | `UserRepository.java` |
| 13 | Como os dados de paciente são gravados | `PacienteRepository.java` |
| 14 | Como a listagem lê e monta objetos | SQL e `RowMapper` |
| 15 | Como autorizar registros e montar a resposta | `Acesso`, `stream()` e `toResponse()` |
| 16 | Como a resposta vira tabela no navegador | `api.js`, `load()`, `patients()` e `render()` |
| 17 | Como buscar um paciente por ID | Controller → service → repository |
| 18 | Como editar sem expor CPF | DTO, service e atualização SQL |
| 19 | Como desativar sem apagar | Controller, service e `UserRepository` |
| 20 | Como as falhas viram respostas HTTP | Segurança e `GlobalExceptionHandler` |
| 21 | Como confirmar o comportamento | Testes e depuração |
| 22 | Como explicar o fluxo e seguir estudando | Recapitulação e próximos módulos |

O módulo estudado é `smile/`, Java/Spring Boot com SQL Server. A pasta `Banco/` é outro aplicativo; não misturem os dois projetos.

## Antes do código: pequeno dicionário

| Escrito no código | Leia como |
| --- | --- |
| `package` | Endereço lógico da classe dentro do projeto |
| `import` | Permite usar um tipo pelo nome curto; não cria um objeto |
| `class` | Define um tipo de objeto |
| `new` | Cria uma instância |
| `public` / `private` | Definem de onde um membro pode ser acessado |
| `final` em atributo | A referência só pode ser atribuída uma vez; o objeto ainda pode ser mutável |
| `static` | Membro associado à classe, não a cada instância |
| `this` | A instância atual |
| `void` | O método não devolve valor |
| `return` | Encerra o método e, quando aplicável, devolve um resultado |
| `null` | Ausência de referência/valor; não é texto vazio nem zero |
| `=` | Atribuição |
| `==` | Comparação de valores primitivos ou de referências; não compara o conteúdo de `String` |
| `.equals(...)` | Comparação de conteúdo conforme o tipo implementa |
| `!` | Negação: inverte verdadeiro/falso |
| `&&` | E lógico, com avaliação interrompida se a primeira condição for falsa |
| `\|\|` | OU lógico, com avaliação interrompida se a primeira condição for verdadeira |
| `condição ? a : b` | Se a condição for verdadeira, produz `a`; caso contrário, `b` |
| `.` | Acesso a um membro ou chamada de método |
| `()` | Parâmetros na declaração; argumentos na chamada |
| `{}` | Bloco de código; em JavaScript também pode representar um objeto |
| `;` | Termina uma instrução Java; em JavaScript seu uso depende da instrução |
| `@...` | Anotação: metadado que uma ferramenta/framework interpreta |

Não precisam decorar tudo antes de começar. Voltem a esta tabela quando encontrarem um símbolo desconhecido.

## 1. O núcleo: iniciar o servidor

Abra [SmileApplication.java](smile/src/main/java/com/pure/smile/SmileApplication.java).

```java
package com.pure.smile; // Define o pacote lógico desta classe.

import org.springframework.boot.SpringApplication; // Importa a classe que inicia o Spring Boot.
import org.springframework.boot.autoconfigure.SpringBootApplication; // Importa a anotação da aplicação.

@SpringBootApplication // Reúne configuração, autoconfiguração e descoberta de componentes.
public class SmileApplication { // Declara a classe principal.

    public static void main(String[] args) { // Ponto de entrada Java; args contém argumentos da execução.
        var dotenv = io.github.cdimascio.dotenv.Dotenv.configure()
                .ignoreIfMissing() // Não falha apenas porque não existe arquivo .env.
                .load(); // Carrega a configuração; var infere o tipo em tempo de compilação.

        for (String key : new String[]{ // Percorre os nomes de configuração aceitos por esta inicialização.
                "DB_URL", "DB_USERNAME", "DB_PASSWORD",
                "BOOTSTRAP_ADMIN_EMAIL", "BOOTSTRAP_ADMIN_PASSWORD"}) {
            if (System.getenv(key) == null // Não sobrepõe uma variável já fornecida pelo ambiente.
                    && System.getProperty(key) == null // Também preserva uma propriedade Java já definida.
                    && dotenv.get(key) != null) { // Só copia algo que tenha valor disponível.
                System.setProperty(key, normalizarConfiguracao(dotenv.get(key))); // Disponibiliza o valor normalizado ao Java/Spring.
            } // Fecha a condição.
        } // Termina a passagem pelas chaves.

        SpringApplication.run(SmileApplication.class, args); // Inicializa o contexto Spring e o servidor web.
    } // Termina main.
} // O método auxiliar de normalização é estudado abaixo; esta é uma seleção da classe.
```

`SmileApplication.class` é a referência ao tipo da classe, não uma instância criada com `new`.

### O auxiliar que evitou o problema das aspas no banco

No mesmo arquivo:

```java
static String normalizarConfiguracao(String value) { // Recebe texto e devolve texto.
    if (value != null && value.length() >= 2 // Só examina as pontas quando há texto suficiente.
            && ((value.startsWith("'") && value.endsWith("'")) // Verifica aspas simples nas duas pontas.
            || (value.startsWith("\"") && value.endsWith("\"")))) { // Ou aspas duplas nas duas pontas.
        return value.substring(1, value.length() - 1); // Retira a primeira e a última posição; fim exclusivo.
    }
    return value; // Sem aspas externas correspondentes, preserva o valor original.
}
```

O `\"` escrito em uma `String` Java representa uma aspa dupla dentro do texto. Não significa que o valor no banco conterá uma barra invertida.

**Pare e explique:** por que `var` não transforma Java em uma linguagem de tipos dinâmicos? O que aconteceria se uma URL JDBC chegasse com aspas literais nas pontas?

## 2. O Spring encontra o banco e entrega as telas

Abra [application.properties](smile/src/main/resources/application.properties) e [env.example](smile/env.example). Não abram senhas reais em apresentações ou mensagens de grupo.

```properties
# Nome da aplicação nos recursos que usam essa identificação.
spring.application.name=smile
# Substitui ${DB_URL} pelo valor resolvido na configuração; não é a URL do site.
spring.datasource.url=${DB_URL}
# Usuário que o servidor Java usa para se conectar ao SQL Server.
spring.datasource.username=${DB_USERNAME}
# Senha desse usuário do banco, não a senha dos pacientes.
spring.datasource.password=${DB_PASSWORD}
# Driver JDBC específico para o SQL Server.
spring.datasource.driver-class-name=com.microsoft.sqlserver.jdbc.SQLServerDriver
# Habilita a inicialização SQL também para esse banco externo.
spring.sql.init.mode=always
# Aponta para a atualização aditiva do esquema, empacotada nos recursos.
spring.sql.init.schema-locations=classpath:db/upgrade.sql
# Define o tempo de inatividade da sessão HTTP.
server.servlet.session.timeout=30m
# Impede leitura do cookie de sessão por JavaScript; não impede o navegador de enviá-lo.
server.servlet.session.cookie.http-only=true
# Configura a política SameSite do cookie.
server.servlet.session.cookie.same-site=lax
```

O Spring configura um `DataSource` e um pool de conexões. O `JdbcTemplate` usa essa infraestrutura. O caminho principal desta trilha não depende de chamar manualmente `connection.java`.

Abra [WebConfig.java](smile/src/main/java/com/pure/smile/WebConfig.java). Estes são trechos de seus métodos:

```java
registry.addResourceHandler("/HTML/**") // Registra o padrão de URL das páginas.
        .addResourceLocations(VIEW + "HTML/", "classpath:/static/HTML/"); // Procura nos arquivos locais e nos recursos do pacote.

registry.addViewController("/") // Define o comportamento do endereço inicial.
        .setViewName("forward:/HTML/login.html"); // Encaminha internamente para a página de login.
```

O arquivo também registra CSS, JavaScript e imagens. `VIEW` é resolvido a partir das pastas do projeto; `classpath:` permite encontrar os recursos incluídos no JAR.

**Pare e explique:** por que `localhost:8080` e `localhost:1433` representam serviços diferentes? Por que abrir o HTML por duplo clique não reproduz todo esse fluxo?

## 3. A base: duas tabelas para duas responsabilidades

Abra [schema.sql](smile/db/schema.sql). Leia; não execute esse script de criação sobre o banco existente.

```sql
CREATE TABLE dbo.Usuario ( -- Cria a tabela de identidade/autenticação no esquema dbo.
    id_usuario BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY, -- Chave gerada pelo banco, iniciando em 1 e incrementando 1.
    nome NVARCHAR(150) NOT NULL, -- Texto Unicode obrigatório de até 150 caracteres.
    email NVARCHAR(254) NOT NULL UNIQUE, -- Email obrigatório, sem duplicidade pela regra do banco.
    senha NVARCHAR(255) NOT NULL, -- Armazena o hash, não a senha original em texto.
    role NVARCHAR(30) NOT NULL, -- Papel de acesso, como PACIENTE.
    ativo BIT NOT NULL DEFAULT (1), -- Estado ativo; o padrão é verdadeiro.
    data_criacao DATETIME2(0) NOT NULL DEFAULT (SYSDATETIME()) -- Data/hora padrão calculada no banco.
); -- Finaliza a criação da tabela.

CREATE TABLE dbo.Paciente ( -- Separa os dados específicos de paciente.
    id_paciente BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY, -- Identificador do paciente.
    id_usuario BIGINT NOT NULL UNIQUE REFERENCES dbo.Usuario(id_usuario), -- Liga a um usuário existente, sem repetir esse vínculo.
    cpf CHAR(11) NOT NULL UNIQUE, -- Identificador interno obrigatório e único.
    sexo NVARCHAR(30) NULL, -- Coluna permite ausência; o contrato atual da API restringe a entrada a M/F.
    telefone NVARCHAR(20) NULL, -- Telefone opcional.
    data_nasc DATE NULL, -- Só data, sem horário; a API pode impor regra mais forte que a coluna.
    id_convenio BIGINT NULL REFERENCES dbo.Convenio(id_convenio) -- Convênio opcional; se fornecido, precisa existir.
);
```

O mesmo paciente tem **dois IDs**. Exemplo ilustrativo: usuário 20 pode ser paciente 7. `/api/pacientes/7` procura o paciente 7, não necessariamente o usuário 7.

O CPF continua armazenado internamente. Ele não é devolvido em `PacienteResponse`. A verificação atual de formato aceita onze dígitos; isso não é um cálculo completo dos dígitos verificadores do CPF.

**Pare e explique:** qual gravação precisa acontecer primeiro: `Usuario` ou `Paciente`? Por que uma falha na segunda gravação deve desfazer a primeira?

## 4. Model: representar os dados dentro do Java

Abra [UserModel.java](smile/src/main/java/com/pure/smile/model/UserModel.java) e [PacienteModel.java](smile/src/main/java/com/pure/smile/model/PacienteModel.java).

Parte de `UserModel`:

```java
@Data // Lombok gera getters, setters e outros métodos, incluindo toString/equals/hashCode.
@NoArgsConstructor // Gera um construtor sem argumentos.
@AllArgsConstructor // Gera um construtor com os campos da classe.
public class UserModel { // Define os dados comuns aos usuários.
    private Long idUser; // Long pode representar um ID ainda ausente com null.
    private String nome; // Nome armazenado no objeto.
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) // Se este model for tratado pelo Jackson, a senha não é serializada na saída.
    private String senha; // No cadastro começa como entrada; antes da gravação vira hash.
    private String email; // Email usado na identidade.
    private LocalDate dataNasc; // Data sem hora.
    private UsuarioRole role; // Enum com os papéis permitidos no código Java.
    private boolean ativo; // Primitivo boolean: só true/false.
    private LocalDateTime dataCriacao; // Data e hora da criação.
}
```

`WRITE_ONLY` não protege automaticamente logs, `toString()` ou o banco. Não imprimam models contendo senha para estudar o fluxo.

```java
@Data // Gera métodos dos campos desta classe.
@EqualsAndHashCode(callSuper = true) // Inclui a classe mãe na igualdade/hash gerados.
@ToString(callSuper = true) // Inclui a classe mãe no toString gerado; exige cuidado com dados sensíveis.
@NoArgsConstructor // Permite new PacienteModel().
public class PacienteModel extends UserModel { // Herda os dados e métodos de usuário.
    private Long idPaciente; // Identidade específica de paciente.
    private String cpf; // Dado interno que não deve sair no response.
    private String sexo; // Valor de sexo no model.
    private String telefone; // Contato do paciente.
    private Long idConvenio; // ID da relação; não carrega sozinho o objeto Convênio.
}
```

Essas classes não criam tabelas automaticamente. Aqui usamos JDBC com SQL explícito, não mapeamento principal por JPA/Hibernate.

**Pare e explique:** por que `paciente.getEmail()` existe mesmo sem estar escrito em `PacienteModel.java`?

## 5. DTO: definir o que entra e o que sai

Abra [PacienteRequest.java](smile/src/main/java/com/pure/smile/dto/request/PacienteRequest.java).

```java
@Data // Gera os acessores usados pelo controller.
public class PacienteRequest { // Representa o JSON de entrada; não é uma tabela.
    public interface Cadastro {} // Marca um grupo de validação, sem comportamento próprio.

    @NotBlank(message = "Nome completo é obrigatório!") // Rejeita null, vazio e só espaços.
    @Size(max = 150, message = "Nome deve ter no máximo 150 caracteres") // Limita o tamanho.
    private String nomeCompleto; // Nome público do campo na entrada JSON.

    @NotBlank(message = "CPF é obrigatório!", groups = Cadastro.class) // Exige CPF no grupo de criação.
    @Pattern(regexp = "\\d{11}", message = "CPF deve conter 11 dígitos numéricos") // Confere onze dígitos quando não é null.
    private String cpf; // Recebido na criação; pode ser omitido na edição.

    @NotBlank(message = "Email é obrigatório!") // Exige preenchimento.
    @Email(message = "Email inválido") // Aplica a validação de formato de email.
    @Size(max = 254, message = "Email deve ter no máximo 254 caracteres") // Limita o texto.
    private String email; // Email recebido.

    @Size(min = 8, max = 72, message = "Senha deve ter entre 8 e 72 caracteres") // Limita quando fornecida; não exige sozinha o preenchimento.
    private String senha; // O service exige uma senha ao criar e aceita omissão ao editar.

    @Size(max = 30, message = "Sexo deve ter no máximo 30 caracteres") // Limite geral do campo.
    @Pattern(regexp = "(?i)[MF]?", message = "Informe M ou F no campo sexo") // M/F, sem diferenciar maiúscula/minúscula, ou vazio.
    private String sexo; // Opcional; null também não é rejeitado por Pattern.

    @Size(max = 20, message = "Telefone deve ter no máximo 20 caracteres") // Limita tamanho, sem impor máscara.
    private String telefone; // Não implica envio de SMS ou contato automático.

    @NotNull(message = "Data de nascimento é obrigatória") // Exige uma data.
    @Past(message = "Data de nascimento deve ser no passado") // Exige data passada.
    private LocalDate dataNascimento; // Entrada esperada como data ISO, por exemplo 1998-03-15.

    private Long idConvenio; // Pode ser null; a existência é verificada no service.
}
```

`"\\d{11}"` no código Java entrega `\d{11}` ao mecanismo de expressão regular. O escape existe em duas camadas: a `String` Java e a expressão regular.

Abra [PacienteResponse.java](smile/src/main/java/com/pure/smile/dto/response/PacienteResponse.java):

```java
@Data // Gera métodos para o controller preencher a resposta.
public class PacienteResponse { // Contrato público de saída da API.
    private Long idPaciente; // ID usado nas rotas de pacientes.
    private Long idUsuario; // ID da identidade vinculada.
    private String nomeCompleto; // Nome com a nomenclatura pública da API.
    private String email; // Email permitido nesse contrato.
    private boolean ativo; // Situação do cadastro.
    private String sexo; // Sexo informado.
    private String telefone; // Telefone.
    private LocalDate dataNascimento; // Data sem horário.
    private Long idConvenio; // Referência ao convênio.
} // Não possui cpf nem senha: não basta esconder esses dados no HTML.
```

| Mesma informação | JSON de entrada | Model interno | JSON de saída |
| --- | --- | --- | --- |
| Nome | `nomeCompleto` | `nome` | `nomeCompleto` |
| Nascimento | `dataNascimento` | `dataNasc` | `dataNascimento` |
| CPF | `cpf` na criação | `cpf` | Não existe |
| Senha | `senha` | `senha`, depois hash | Não existe |

**Pare e explique:** por que `@Size` sozinha não torna a senha obrigatória? Por que retirar o CPF do HTML não seria suficiente?

## 6. Montagem das dependências: quem cria quem?

Abra o início de [PacienteService.java](smile/src/main/java/com/pure/smile/service/PacienteService.java):

```java
@Service // Faz desta classe um componente descoberto pelo Spring.
public class PacienteService {
    private final UserRepository userRepository; // Guarda o componente que grava a identidade.
    private final PacienteRepository pacienteRepository; // Guarda o componente que grava dados específicos.
    private final ConvenioService convenioService; // Consulta as regras/busca de convênios.
    private final PasswordEncoder passwordEncoder; // Depende de uma abstração para codificar senhas.

    public PacienteService(UserRepository userRepository, // Parâmetros que o Spring fornece ao criar o service.
                           PacienteRepository pacienteRepository,
                           ConvenioService convenioService,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository; // Atributo à esquerda, parâmetro recebido à direita.
        this.pacienteRepository = pacienteRepository; // Conserva a dependência para outros métodos.
        this.convenioService = convenioService; // Não cria outro service manualmente.
        this.passwordEncoder = passwordEncoder; // Guarda o codificador configurado.
    }
} // Seleção do início da classe; os métodos de negócio vêm depois.
```

Com um único construtor, este código não precisa de `@Autowired` nele. O construtor é chamado ao montar o contexto, não a cada clique do usuário.

Abra [PasswordEncoderConfig.java](smile/src/main/java/com/pure/smile/service/PasswordEncoderConfig.java):

```java
@Configuration // Declara uma classe de configuração Spring.
public class PasswordEncoderConfig {
    @Bean // Registra o objeto devolvido pelo método como dependência gerenciada.
    public org.springframework.security.crypto.password.PasswordEncoder passwordEncoder() { // Expõe a abstração.
        return new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder(); // Fornece a implementação BCrypt.
    }
}
```

**Pare e explique:** quem atende ao parâmetro `PasswordEncoder` do service? Por que `final` não impede chamar setters em um paciente?

## 7. Antes de cadastrar: login e autorização

Abra [ApiSecurityConfig.java](smile/src/main/java/com/pure/smile/ApiSecurityConfig.java). Estes trechos fazem parte de um encadeamento maior; a ordem das regras importa:

```java
.requestMatchers(HttpMethod.GET, "/api/**").authenticated() // Requer autenticação nas leituras gerais da API.
.requestMatchers("/api/pacientes/**", "/api/dentistas/**", "/api/procedimentos/**", "/api/convenios/**") // Seleciona essas famílias de rotas.
.hasRole("ADMINISTRADOR") // Nas requisições que chegarem a esta regra, exige administrador.
```

O `GET` de pacientes encontra primeiro a regra de leitura autenticada. A restrição a registros próprios do paciente é aplicada também no controller/Acesso. O `POST`, `PUT` e `DELETE` de pacientes chegam à regra administrativa.

Outro trecho do mesmo encadeamento:

```java
.formLogin(form -> form // Configura o mecanismo de login por formulário.
    .loginPage("/HTML/login.html") // Página visual usada para entrar.
    .loginProcessingUrl("/api/auth/login") // URL cujo POST é processado pelo filtro de autenticação.
    .usernameParameter("email").passwordParameter("senha") // Nomes dos campos enviados pelo formulário.
    // Os handlers de sucesso e falha continuam no arquivo original.
)
```

Esse POST de login não é tratado por um método `@PostMapping` de pacientes. O Spring Security o intercepta. O navegador envia um cookie de sessão nas próximas chamadas e um token CSRF nas operações de escrita.

Abra [UsuariosAutenticacao.java](smile/src/main/java/com/pure/smile/security/UsuariosAutenticacao.java):

```java
public UserDetails loadUserByUsername(String email) { // O mecanismo de autenticação chama este método para localizar a identidade.
    var usuario = usuarios.findByEmail(email); // Consulta a tabela de usuários pelo repository.
    if (usuario == null) throw new UsernameNotFoundException("Credenciais inválidas"); // Encerra se não houver identidade.
    return User.withUsername(usuario.getEmail()) // Começa a construir os dados que o Security entende.
            .password(usuario.getSenha()) // Fornece o hash armazenado; não compara a senha neste método.
            .roles(usuario.getRole().name()) // Converte o enum para o nome de papel usado pela configuração.
            .disabled(!usuario.isAtivo()) // Uma conta inativa é marcada como desabilitada.
            .build(); // Produz o UserDetails final.
}
```

O provedor de autenticação usa o `PasswordEncoder` para verificar a senha recebida contra o hash. Não existe recuperação da senha original a partir do hash neste fluxo.

Depois leia [ContaAtivaFilter.java](smile/src/main/java/com/pure/smile/security/ContaAtivaFilter.java): ele verifica a conta de sessões autenticadas e invalida sessões de usuários que deixaram de estar ativos. Seu registro como filtro comum do servlet é desabilitado para que ele execute no ponto configurado da cadeia de segurança, sem registro duplicado.

**Pare e explique:** qual é a diferença entre estar autenticado, ter papel de administrador e ser dono de um registro? O menu pode substituir essas verificações?

## 8. O formulário: valores da tela viram dados

Abra [pacientes.html](smile/src/main/java/com/pure/smile/view/HTML/pacientes.html). Observe os pontos de montagem:

```html
<!-- A navegação é preenchida por layout.js. -->
<aside class="sidebar" id="ps-sidebar" aria-label="Navegação principal"></aside>
<!-- O conteúdo da seção é preenchido por app.js; o HTML também contém o indicador inicial. -->
<!-- Procure no arquivo original o elemento main com class="content". -->
<!-- Cada script define uma parte da interface. A ordem deixa as dependências disponíveis. -->
<script src="../JS/api.js"></script>
<script src="../JS/auxiliares.js"></script>
<script src="../JS/layout.js"></script>
<script src="../JS/app.js"></script>
```

Abra [app.js](smile/src/main/java/com/pure/smile/view/JS/app.js) e procure `patientFields`, `form` e o ramo `patient-` de `act`. O HTML do formulário é gerado por JavaScript; não há uma cópia de todos os inputs diretamente em `pacientes.html`.

Este é o auxiliar real que descreve um campo:

```javascript
field(name, label, type = 'text', extra = {}) { // Parâmetros padrão: texto e objeto vazio.
    return { name, label, type, ...extra }; // Cria um descritor; ... copia as opções adicionais para o objeto.
}
```

Estas chamadas reais aparecem dentro de `patientFields`:

```javascript
this.field('nomeCompleto', 'Nome completo', 'text', {required: true, maxlength: 150}); // Nome do dado, legenda, tipo de input e opções.
this.field('sexo', 'Sexo', 'text', { // Descreve o campo de texto; esta chamada é um item da lista de campos.
    maxlength: 1, // O navegador limita a digitação a um caractere.
    placeholder: 'M ou F', // Mostra um exemplo enquanto estiver vazio.
    pattern: '[MmFf]', // Validação de formato do HTML quando houver texto.
    help: 'M = masculino · F = feminino. Campo opcional.' // Legenda e descrição acessível.
});
```

`patientFields(edit, forDentist)` usa a condição `!edit || forDentist` para decidir se inclui o descritor de CPF. No fluxo de pacientes, a edição não inclui esse input. O parâmetro adicional permite reutilizar parte da descrição no formulário de dentistas, cujo contrato é diferente.

No handler real de envio de `form`:

```javascript
dialog.querySelector('form').onsubmit = async event => { // Registra a ação ao enviar; async permite usar await.
    event.preventDefault(); // Impede a submissão tradicional e a troca completa de documento.
    const btn = dialog.querySelector('[type=submit]'); // Seleciona o botão de envio deste formulário.
    btn.disabled = true; // Evita cliques repetidos enquanto a operação está em andamento.
    try { // Se houver uma falha dentro do bloco, segue para catch.
        const result = Object.fromEntries(new FormData(event.target)); // Lê os controles com name e monta um objeto de pares chave/valor.
        fields.forEach(f => { // Percorre os descritores do formulário.
            if (f.numeric) result[f.name] = result[f.name] === '' ? null : Number(result[f.name]); // Converte IDs/números; vazio opcional vira null.
        });
        const saved = await onSave(result); // Chama a função específica da operação e espera sua conclusão.
        dialog.close(); // Fecha o modal depois do sucesso da ação.
        if (saved === false) return; // Permite que ações especiais encerrem o fluxo, por exemplo após redirecionar ao login.
        await this.load(); // Busca novamente os dados atuais na API.
        await this.render(); // Refaz o conteúdo da seção com esses dados.
        this.message('Dados salvos no banco.'); // Confirmação mostrada após o fluxo de sucesso.
    } catch (e) { // Captura falhas da chamada ou das etapas seguintes desse bloco.
        dialog.querySelector('[role=alert]').textContent = e.message; // Mostra o texto da falha sem interpretá-lo como HTML.
    } finally { // Executa também quando ocorreu erro.
        btn.disabled = false; // Reabilita o botão.
    }
};
```

O auxiliar `save`, definido dentro de `act`, cria a função passada como `onSave`:

```javascript
const save = (path, method = 'POST', transform = x => x) => // Recebe endereço, método e uma transformação opcional.
    async values => // Devolve outra função, que mais tarde recebe os valores do formulário.
        PSApi.request(path, {method, body: transform(values)}); // Transforma os dados e chama o cliente HTTP.
```

No ramo de pacientes, `act` escolhe `/api/pacientes` e `POST` para criação; na edição acrescenta o ID e escolhe `PUT`. A transformação remove uma senha vazia e converte sexo para maiúscula antes do envio.

**Pare e explique:** por que os valores de `FormData` precisam de conversão para IDs numéricos? O que uma função que devolve outra função permite reutilizar aqui?

## 9. O cliente HTTP: sair do navegador e chegar ao servidor

Abra [api.js](smile/src/main/java/com/pure/smile/view/JS/api.js), no método `request`:

```javascript
const method = options.method || 'GET'; // Usa GET se a chamada não informar outro método.
if (method !== 'GET' && !this.token) await this.csrf(); // Obtém token antes da primeira escrita.
const headers = {...options.headers}; // Copia cabeçalhos informados, em vez de alterar o objeto original.
if (method !== 'GET') headers[this.token.headerName] = this.token.token; // Usa o nome de cabeçalho e o token fornecidos pelo servidor.
let body = options.body; // Guarda o corpo; let permite substituir sua representação.
if (body && !(body instanceof URLSearchParams)) { // Formulários de login recebem outro tratamento; objetos comuns viram JSON.
    headers['Content-Type'] = 'application/json'; // Informa como interpretar o corpo.
    body = JSON.stringify(body); // Transforma o objeto JavaScript em texto JSON.
}
const r = await fetch(path, { // Envia a requisição e espera pelos cabeçalhos da resposta.
    ...options, method, headers, body, // Repassa opções, com as definições finais acima.
    credentials: 'same-origin' // Inclui credenciais como o cookie de sessão em chamadas à mesma origem.
});
```

Antes de devolver dados, o método verifica `r.ok`, lê a mensagem de erro e lança `Error` se o status não indicar sucesso. Um `401` nas telas protegidas encaminha para o login. Não basta apenas chamar `r.json()` e supor que funcionou.

O retorno final real é:

```javascript
return r.status === 204 ? null // 204 não tem corpo a interpretar.
    : (r.headers.get('content-type') || '').includes('json') ? r.json() // Se houver resposta JSON, lê e converte para objeto/lista.
    : null; // Nas outras respostas deste cliente, não tenta interpretar JSON.
```

Um `POST /api/pacientes` bem-sucedido retorna `201` sem corpo. Portanto, não se deve esperar que ele devolva um `PacienteResponse`: o formulário chama `load()` para buscar a lista atualizada.

**Pare e explique:** onde estão o JSON, o cookie e o cabeçalho CSRF na aba Network? Qual deles identifica a sessão e qual protege as operações de escrita?

## 10. Controller: entrada HTTP e conversão para model

Abra [PacienteController.java](smile/src/main/java/com/pure/smile/control/PacienteController.java).

```java
@RestController // Registra um controller cujos retornos são escritos no corpo HTTP pelos conversores apropriados.
@RequestMapping("/api/pacientes") // Prefixo comum das rotas desta classe.
public class PacienteController {
    private final com.pure.smile.security.Acesso acesso; // Tipo escrito com pacote completo, sem import curto.
    private final PacienteService pacienteService; // Guarda o service recebido.

    public PacienteController(PacienteService pacienteService, com.pure.smile.security.Acesso acesso) { // Construtor usado pela injeção.
        this.acesso = acesso; // Armazena o componente de autorização.
        this.pacienteService = pacienteService; // Armazena o componente de negócio.
    }
} // Seleção da estrutura da classe.
```

O endpoint de criação completo:

```java
@PostMapping // Responde ao POST no prefixo da classe.
public ResponseEntity<Void> criar( // Resposta HTTP sem objeto no corpo.
        @org.springframework.validation.annotation.Validated({ // Pede validação com os grupos selecionados.
            jakarta.validation.groups.Default.class, // Regras padrão do DTO.
            PacienteRequest.Cadastro.class // Acrescenta a regra de CPF obrigatório na criação.
        })
        @RequestBody PacienteRequest request) { // Converte o JSON recebido para o DTO antes de executar o método.
    pacienteService.criar(toModel(request)); // Converte o DTO e entrega o resultado ao service.
    return ResponseEntity.status(201).build(); // Produz 201 Created, sem corpo.
}
```

`Void` é o tipo usado no genérico de `ResponseEntity`; `void`, na assinatura do service, é a indicação de que aquele método não devolve um valor.

O conversor privado real:

```java
private PacienteModel toModel(PacienteRequest request) { // Auxiliar usado dentro da classe.
    PacienteModel pacienteModel = new PacienteModel(); // Cria o objeto que o service entende.
    pacienteModel.setNome(request.getNomeCompleto()); // Nome do DTO muda de nomenclatura no model.
    pacienteModel.setCpf(request.getCpf()); // Copia CPF quando veio no cadastro; pode estar null numa edição.
    pacienteModel.setEmail(request.getEmail()); // Copia email.
    pacienteModel.setSenha(request.getSenha()); // Copia entrada de senha; ainda não codificada aqui.
    pacienteModel.setSexo(request.getSexo() == null || request.getSexo().isBlank()
            ? null : request.getSexo().toUpperCase(java.util.Locale.ROOT)); // Normaliza vazio para null e M/F para maiúscula sem depender do idioma da máquina.
    pacienteModel.setTelefone(request.getTelefone()); // Copia telefone.
    pacienteModel.setDataNasc(request.getDataNascimento()); // Copia a data entre nomes diferentes.
    pacienteModel.setIdConvenio(request.getIdConvenio()); // Copia a referência opcional.
    return pacienteModel; // Devolve o model preenchido.
}
```

Não há SQL neste conversor. Validar que o convênio existe e gravar duas tabelas são responsabilidades das etapas seguintes.

**Pare e explique:** o que acontece primeiro: converter o JSON em DTO ou executar `criar()`? Por que uma regra de negócio não deve depender apenas do `required` do formulário?

## 11. Service: aplicar regras e coordenar as gravações

Abra [PacienteService.java](smile/src/main/java/com/pure/smile/service/PacienteService.java), no método `criar`:

```java
@Transactional // Envolve as operações do método em uma transação gerenciada pelo Spring.
public void criar(PacienteModel paciente) { // Recebe o model e não devolve um valor.
    if (paciente.getSenha() == null || paciente.getSenha().isBlank()) { // Evita cadastrar uma identidade sem senha.
        throw new ValidacaoException("Senha é obrigatória"); // Interrompe o método com uma falha de negócio.
    }
    validar(paciente); // Executa as verificações comuns do cadastro.
    paciente.setRole(UsuarioRole.PACIENTE); // O servidor define o papel; não aceita o cliente se promover a administrador.
    paciente.setSenha(passwordEncoder.encode(paciente.getSenha())); // Substitui a senha original pelo hash BCrypt.
    Long idUsuario = userRepository.save(paciente); // Grava Usuario e recebe a chave gerada pelo banco.
    pacienteRepository.save(idUsuario, paciente); // Usa essa chave para gravar a linha ligada em Paciente.
}
```

O proxy de transação do Spring coordena a confirmação ao concluir normalmente o método. Por padrão, exceções não verificadas, como as exceções de negócio usadas aqui e falhas usuais de acesso a dados, provocam rollback. Não é correto generalizar que qualquer tipo de exceção Java sempre reverte automaticamente qualquer operação.

O método privado de validação:

```java
private void validar(PacienteModel paciente) { // Centraliza regras usadas no cadastro e na atualização.
    if (paciente.getNome() == null || paciente.getNome().isBlank()) { // Exige nome também na camada de negócio.
        throw new ValidacaoException("Nome é obrigatório"); // Interrompe antes da gravação.
    }
    if (paciente.getEmail() == null || !paciente.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) { // Faz uma verificação de formato de email.
        throw new ValidacaoException("E-mail inválido"); // Rejeita o formato inválido.
    }
    if (paciente.getCpf() == null || !paciente.getCpf().matches("\\d{11}")) { // Exige onze dígitos no model pronto para gravar.
        throw new ValidacaoException("CPF inválido"); // Não é uma consulta de CPF real nem cálculo de seus dígitos verificadores.
    }
    if (paciente.getIdConvenio() != null) { // Só tenta verificar convênio quando um ID foi informado.
        try { // Tenta executar a busca.
            convenioService.buscarPorId(paciente.getIdConvenio()); // Exige que a referência exista.
        } catch (RecursoNaoEncontradoException e) { // Captura a falha específica de convênio inexistente.
            throw new ValidacaoException("Convênio não encontrado"); // Apresenta isso como entrada inválida da operação.
        }
    }
}
```

Nesse regex de email, `^` marca início, `$` marca fim, `[^@\s]` exclui `@` e espaços, `+` exige uma ou mais ocorrências e `\.` representa um ponto literal no mecanismo da expressão. Isso é validação sintática; não confirma que a caixa postal existe.

**Pare e explique:** por que o service define `PACIENTE`? Qual seria o problema de gravar `Usuario` com sucesso e deixar uma falha em `Paciente` sem rollback?

## 12. Repository de usuário: SQL e chave gerada

Abra [UserRepository.java](smile/src/main/java/com/pure/smile/repository/UserRepository.java).

A estrutura usa a mesma ideia dos construtores que já vimos:

```java
@Repository // Registra o componente de persistência; integra o tratamento de exceções de acesso a dados.
public class UserRepository {
    private final JdbcTemplate jdbcTemplate; // Componente Spring que executa JDBC e administra recursos das operações.
    public UserRepository(JdbcTemplate jdbcTemplate) { // Recebe o template já configurado com o DataSource.
        this.jdbcTemplate = jdbcTemplate; // Guarda a dependência.
    }
} // Seleção da estrutura; os métodos SQL ficam dentro desta classe.
```

Agora o `save` real:

```java
public Long save(UserModel usuario) { // Aceita UserModel; PacienteModel também serve porque herda dele.
    String query = "INSERT INTO dbo.Usuario (nome, email, senha, role, ativo) VALUES (?, ?, ?, ?, ?)"; // Define cinco parâmetros, na ordem das colunas.
    KeyHolder keyHolder = new GeneratedKeyHolder(); // Objeto que receberá a chave gerada pelo banco.

    jdbcTemplate.update(connection -> { // O template fornece a conexão; a lambda prepara o comando nessa conexão.
        PreparedStatement ps = connection.prepareStatement(query, new String[]{"id_usuario"}); // Solicita o retorno dessa chave ao executar o INSERT.
        ps.setString(1, usuario.getNome()); // Primeiro ?, correspondente a nome.
        ps.setString(2, usuario.getEmail()); // Segundo ?, correspondente a email.
        ps.setString(3, usuario.getSenha()); // Terceiro ?: aqui o service já forneceu o hash.
        ps.setString(4, usuario.getRole().name()); // Quarto ?: transforma o enum em texto, como PACIENTE.
        ps.setBoolean(5, true); // Quinto ?: usuário nasce ativo neste fluxo.
        return ps; // Devolve o comando preparado para o template executá-lo.
    }, keyHolder); // O template executa e preenche o coletor de chaves.

    Number id = keyHolder.getKey(); // Lê o identificador devolvido pelo driver/banco.
    if (id == null) { // Trata o caso em que a chave não veio.
        throw new IllegalStateException("O banco não retornou o ID do usuário criado"); // Evita continuar sem poder montar a relação.
    }
    return id.longValue(); // Converte o valor para long; o retorno Long faz o empacotamento desse valor.
}
```

Os índices de parâmetros JDBC começam em **1**. Os dados não são colados dentro da `String` SQL: são fornecidos ao `PreparedStatement`. Isso mantém a separação entre comando e valores.

O template cuida da obtenção/liberação dos recursos JDBC da operação; com a transação ativa, participa da conexão/transação gerenciada pelo Spring. Não é necessário abrir outra conexão manual para cada repository nesse fluxo.

**Pare e explique:** `keyHolder.getKey()` e `jdbcTemplate.update(...)` representam a mesma coisa? Não: a chave gerada e a quantidade de linhas afetadas são informações diferentes.

## 13. Repository de paciente: completar a gravação

Abra [PacienteRepository.java](smile/src/main/java/com/pure/smile/repository/PacienteRepository.java), no método `save`:

```java
public int save(Long idUser, PacienteModel paciente) { // Recebe o ID do usuário já criado e os dados específicos.
    String sql = "INSERT INTO dbo.Paciente (id_usuario, cpf, sexo, telefone, data_nasc, id_convenio) VALUES (?, ?, ?, ?, ?, ?)"; // Define a segunda gravação.
    return jdbcTemplate.update(sql, // Executa SQL parametrizado e devolve quantas linhas foram afetadas.
            idUser, // Primeiro ?: liga a linha à tabela Usuario.
            paciente.getCpf(), // Segundo ?: CPF interno.
            paciente.getSexo(), // Terceiro ?: M/F ou ausência.
            paciente.getTelefone(), // Quarto ?: telefone.
            paciente.getDataNasc(), // Quinto ?: data de nascimento.
            paciente.getIdConvenio()); // Sexto ?: ID do convênio ou null.
}
```

O retorno `int` deste método é a quantidade de linhas afetadas, não o `id_paciente` criado. O service atual não usa esse retorno para construir uma resposta de cadastro.

### O cadastro acabou: como a execução volta?

1. O repository de paciente termina.
2. O service termina normalmente e sua transação pode ser confirmada.
3. O controller constrói a resposta `201`, sem corpo.
4. `PSApi.request` resolve com `null`, pois essa resposta não contém JSON.
5. O formulário chama `load()` para obter os dados atuais e depois `render()`.

Essa ordem explica por que não existe uma variável `PacienteModel criado = pacienteService.criar(...)`: o método do service é `void`.

**Pare e explique:** por que a lista na tela ainda precisa de uma nova leitura se o cadastro já foi gravado com sucesso?

## 14. A listagem: do SQL de volta a objetos Java

Continuem em [PacienteRepository.java](smile/src/main/java/com/pure/smile/repository/PacienteRepository.java).

```java
private static final String SQL_JOIN = """ // Constante de texto; as aspas triplas abrem um text block Java.
SELECT u.id_usuario, u.nome, u.email, u.role, u.ativo, u.data_criacao,
       p.id_paciente, p.cpf, p.sexo, p.telefone, p.data_nasc, p.id_convenio
FROM dbo.Paciente p
JOIN dbo.Usuario u ON u.id_usuario = p.id_usuario
    """; // Fecha o texto SQL e a instrução Java.
```

Linha por linha do SQL:

- `SELECT ...`: escolhe as colunas que serão usadas para montar o model.
- `u.` e `p.`: identificam de qual tabela vem cada coluna.
- `FROM dbo.Paciente p`: define Paciente como tabela da consulta, com o apelido `p`.
- `JOIN dbo.Usuario u`: junta os dados da identidade, apelidada de `u`.
- `ON u.id_usuario = p.id_usuario`: relaciona as linhas pela chave de usuário, não por nome ou por CPF.

O SQL lê CPF para o objeto interno, mas não seleciona senha nessa listagem. Ler internamente e expor numa resposta HTTP são decisões diferentes.

O mapeamento completo:

```java
private final RowMapper<PacienteModel> rowMapper = (rs, rowNum) -> { // Define como transformar cada linha em PacienteModel.
    PacienteModel p = new PacienteModel(); // Cria um objeto para a linha atual.
    p.setIdUser(rs.getLong("id_usuario")); // Lê o ID de usuário pelo nome da coluna.
    p.setNome(rs.getString("nome")); // Lê texto e preenche o nome.
    p.setEmail(rs.getString("email")); // Preenche email.
    p.setRole(UsuarioRole.valueOf(rs.getString("role"))); // Converte o texto para o enum correspondente.
    p.setAtivo(rs.getBoolean("ativo")); // Converte o BIT para boolean.
    p.setDataCriacao(rs.getObject("data_criacao", LocalDateTime.class)); // Pede conversão JDBC para data/hora Java.
    p.setIdPaciente(rs.getLong("id_paciente")); // Preenche o segundo ID, específico de paciente.
    p.setCpf(rs.getString("cpf")); // Mantém o CPF no model interno.
    p.setSexo(rs.getString("sexo")); // Preenche sexo.
    p.setTelefone(rs.getString("telefone")); // Preenche telefone.
    p.setDataNasc(rs.getObject("data_nasc", java.time.LocalDate.class)); // Converte a coluna DATE para LocalDate.
    p.setIdConvenio(rs.getObject("id_convenio", Long.class)); // Preserva null num ID de relacionamento opcional.
    return p; // Devolve o objeto montado para essa linha.
}; // Finaliza a atribuição da lambda ao atributo.
```

`rs` é o `ResultSet`, já posicionado na linha que será mapeada. O template percorre o resultado; a lambda não precisa executar `rs.next()`. `rowNum` informa o índice da linha, mas este código não precisa usá-lo.

Foi usado `getObject(..., Long.class)` no convênio porque `getLong()` devolve um primitivo e, para SQL NULL, exigiria também conferir `wasNull()` para não confundir ausência com zero.

```java
public List<PacienteModel> findAll() { // Contrato de leitura de vários objetos.
    return jdbcTemplate.query(SQL_JOIN, rowMapper); // Executa a consulta e aplica o mapper em cada linha.
}
```

O service apenas encaminha essa operação:

```java
public List<PacienteModel> listarTodos() { // Expõe a leitura pela camada de serviço.
    return pacienteRepository.findAll(); // Devolve os models lidos pelo repository.
}
```

**Pare e explique:** em qual ponto a linha do banco virou objeto? Qual propriedade Java recebeu `id_usuario` e qual recebeu `id_paciente`?

## 15. Autorização dos registros e conversão para resposta

Voltem ao [PacienteController.java](smile/src/main/java/com/pure/smile/control/PacienteController.java). A linha encadeada do método `listar` foi quebrada aqui para estudo:

```java
@GetMapping // Atende GET /api/pacientes.
public List<PacienteResponse> listar() { // Declara uma lista de respostas públicas, não de models.
    return pacienteService.listarTodos() // Obtém a lista de PacienteModel.
            .stream() // Abre uma sequência de processamento; não é uma nova consulta SQL.
            .filter(p -> acesso.podePaciente(p.getIdPaciente())) // Conserva somente os objetos que o usuário pode consultar.
            .map(this::toResponse) // Converte cada objeto permitido para o DTO de saída.
            .toList(); // Materializa o resultado em uma lista; sem resultados, devolve lista vazia.
}
```

`p -> ...` declara uma lambda cujo parâmetro é cada paciente. `this::toResponse` é uma referência a método: nesse caso equivale a `p -> this.toResponse(p)`.

Nesta implementação, o repository lê todos os registros e a filtragem de autorização acontece no Java antes da resposta. Não digam que essa listagem já aplica a restrição do usuário no SQL principal: não é o que esse método faz.

Abra [Acesso.java](smile/src/main/java/com/pure/smile/security/Acesso.java):

```java
public boolean podePaciente(Long id) { // Decide se pode consultar este paciente.
    if (!paciente()) return true; // Entre os papéis do sistema, não restringe administrador/dentista ao próprio paciente.
    return contas.donoPaciente(id, usuario().getIdUser()); // Para paciente, exige vínculo com o usuário autenticado.
}
```

O método `usuario()` lê a autenticação no `SecurityContextHolder`, busca a identidade pelo email autenticado e exige conta ativa. Ele não aceita um `idUsuario` enviado no JSON como prova de identidade.

Abra [ContaRepository.java](smile/src/main/java/com/pure/smile/repository/ContaRepository.java), no método usado por essa autorização:

```java
public boolean donoPaciente(Long paciente, Long usuario) { // Recebe o registro consultado e a identidade autenticada.
    return jdbc.queryForObject( // Executa uma consulta que produz um valor.
            "SELECT COUNT(*) FROM dbo.Paciente WHERE id_paciente=? AND id_usuario=?", // Conta apenas a combinação dos dois IDs.
            Integer.class, // Tipo esperado para esse resultado.
            paciente, usuario) > 0; // Substitui os parâmetros na ordem e verifica se existe vínculo.
}
```

O conversor de resposta do controller:

```java
private PacienteResponse toResponse(PacienteModel model) { // Recebe um model autorizado para consulta.
    PacienteResponse response = new PacienteResponse(); // Cria o DTO de saída.
    response.setIdUsuario(model.getIdUser()); // Converte nome interno para nome público.
    response.setIdPaciente(model.getIdPaciente()); // Copia o ID específico.
    response.setNomeCompleto(model.getNome()); // Copia nome com nomenclatura pública.
    response.setEmail(model.getEmail()); // Copia email.
    response.setAtivo(model.isAtivo()); // Getter de boolean gerado pelo Lombok usa isAtivo.
    response.setSexo(model.getSexo()); // Copia sexo.
    response.setTelefone(model.getTelefone()); // Copia telefone.
    response.setDataNascimento(model.getDataNasc()); // Converte nome do campo de data.
    response.setIdConvenio(model.getIdConvenio()); // Copia o relacionamento opcional.
    return response; // Devolve só o contrato selecionado: não há CPF ou senha.
}
```

O Spring usa seu conversor JSON para serializar essa lista de DTOs. `toResponse()` cria objetos Java; ele não escreve texto JSON manualmente. CPF omitido na resposta não significa CPF apagado do banco.

**Pare e explique:** o que ocorreria se trocássemos o retorno por todos os models diretamente? Por que esconder colunas na tabela da tela não resolveria sozinho a exposição da API?

## 16. A resposta chega ao navegador e vira tabela

Voltem a [api.js](smile/src/main/java/com/pure/smile/view/JS/api.js): `r.json()` transforma o corpo JSON da listagem em uma lista de objetos JavaScript.

Em [app.js](smile/src/main/java/com/pure/smile/view/JS/app.js), `load()` lê os recursos necessários. O trecho está reformatado, com a mesma lógica:

```javascript
const names = ['pacientes','dentistas','convenios','procedimentos','consultas','tratamentos']; // Recursos carregados.
const values = await Promise.all([ // Dispara as leituras e aguarda todas terem resultado.
    ...names.map(n => PSApi.request('/api/' + n)), // Cada nome gera uma chamada GET; ... inclui as Promises no array.
    this.user.role !== 'DENTISTA' // O financeiro não é solicitado por este carregamento para dentistas.
        ? PSApi.request('/api/financeiro') // Para os outros perfis, solicita a leitura financeira autorizada pelo servidor.
        : Promise.resolve([]) // Mantém uma posição na lista de resultados sem fazer essa requisição.
]);
const next = {}; // Prepara o novo conjunto em memória.
names.forEach((n, i) => next[n] = values[i]); // Associa cada resposta ao nome do recurso.
next.financeiro = values[names.length]; // Guarda a última resposta, que é a posição reservada ao financeiro.
this.data = next; // Substitui o conjunto depois de obter as respostas.
this.loadedAt = Date.now(); // Registra quando os dados foram carregados.
```

As leituras podem executar em paralelo; a ordem de conclusão não precisa ser igual à ordem do array. `Promise.all` conserva a ordem dos resultados conforme suas entradas.

Procurem em `patients()` estas operações do código real:

| Expressão | O que produz |
| --- | --- |
| `this.admin` | Indica se a identidade carregada é administrativa; controla apresentação, não substitui segurança do servidor |
| `this.data.pacientes.map((p,i) => [...])` | Transforma cada paciente em uma lista de células; `i` liga os botões ao índice do dado em memória |
| `this.esc(p.nomeCompleto)` | Escapa o texto antes de incluí-lo no HTML |
| `this.name('convenios', p.idConvenio)` | Procura o nome do convênio carregado usando o ID |
| `this.badge(p.ativo ? 'ATIVO' : 'INATIVO')` | Gera uma marca visual conforme o estado |
| `this.button('Histórico', 'patient-detail', i)` | Gera botão com atributos que identificam a ação e o registro |
| `this.table([...], [...])` | Monta cabeçalho e linhas da tabela |
| `this.section('Pacientes', ...)` | Envolve o conteúdo em uma seção visual |

No `render()`, esta linha finaliza a inserção do conteúdo:

```javascript
this.main.innerHTML = `...${html}`; // Trecho da atribuição: o arquivo inclui a introdução/feedback e depois o HTML da seção.
```

O prefixo `...` dessa última amostra representa a marcação de introdução omitida para estudo; não é o operador spread nesse texto. Vejam a atribuição completa no arquivo. `innerHTML` interpreta marcação; por isso o texto vindo do usuário/banco é escapado antes da montagem pelos helpers.

Os botões recebem eventos no mesmo `render()`:

```javascript
this.main.querySelectorAll('[data-action]').forEach(button => // Seleciona cada elemento que identifica uma ação.
    button.addEventListener('click', () => // Registra o comportamento do clique.
        this.act(button.dataset.action, Number(button.dataset.index)) // Lê os atributos data-* e converte o índice para número.
            .catch(e => this.message(e.message, true)) // Apresenta falhas da ação.
    )
);
```

CSS em [integracao.css](smile/src/main/java/com/pure/smile/view/css/integracao.css) e [shell.css](smile/src/main/java/com/pure/smile/view/css/shell.css) estiliza esse HTML. CSS não grava no banco nem concede permissões.

`navigate()`, `history.pushState()` e o evento `popstate` permitem mudar de seção sem recarregar o documento inteiro. Os dados clínicos usados nesse caminho ficam em memória; o `localStorage` não é usado como um banco de pacientes. A preferência de tema é um caso separado.

**Pare e explique:** por que dar F5 depois de cadastrar comprova mais do que apenas ver uma nova linha aparecer numa lista local?

## 17. Completar a trilha: buscar um paciente pelo ID

No controller:

```java
@GetMapping("/{id}") // Atende, por exemplo, GET /api/pacientes/7.
public PacienteResponse buscar(@PathVariable Long id) { // Converte o segmento da URL em um Long.
    acesso.exigirPaciente(id); // Exige autorização para esse registro antes de expor os dados.
    return toResponse(pacienteService.buscarPorId(id)); // Busca o model e converte para o contrato de saída.
}
```

No service:

```java
public PacienteModel buscarPorId(Long id) { // Expõe a busca na camada de negócio.
    try { // Tenta obter o paciente.
        return pacienteRepository.findById(id); // Delega a leitura JDBC.
    } catch (EmptyResultDataAccessException e) { // Captura a situação de nenhuma linha encontrada.
        throw new RecursoNaoEncontradoException("Paciente " + id + " não encontrado"); // Converte a falha técnica numa exceção do domínio.
    }
}
```

No repository:

```java
public PacienteModel findById(Long id) { // Retorna um objeto, não uma lista.
    return jdbcTemplate.queryForObject( // Exige uma linha; ausência produz a exceção tratada pelo service.
            SQL_JOIN + " WHERE p.id_paciente = ?", // Acrescenta o filtro ao SQL-base; apenas o trecho fixo é concatenado.
            rowMapper, // Usa o mesmo mapeamento da listagem.
            id); // Fornece o valor do parâmetro, sem colá-lo no SQL.
}
```

Em `Acesso.exigirPaciente`, a ausência de permissão lança `AccessDeniedException`. Para um paciente autenticado, um ID não autorizado pode produzir `403` antes de a busca do service produzir `404`. Isso depende do ponto em que o fluxo foi interrompido.

O histórico aberto pelo botão da tela utiliza também os conjuntos já carregados em memória para compor os dados relacionados; nem todo clique necessariamente dispara esse GET individual. O endpoint acima continua disponível e é importante para entender o contrato do back-end.

**Pare e explique:** como o mesmo número errado pode gerar `403` para um perfil e `404` para outro? Qual camada decide cada caso?

## 18. Editar sem pedir nem revelar CPF novamente

No controller:

```java
@PutMapping("/{id}") // Atualiza o recurso identificado na URL.
public PacienteResponse atualizar(@PathVariable Long id, // ID vem do caminho, não do CPF digitado.
        @Valid @RequestBody PacienteRequest request) { // Usa as regras padrão; não acrescenta o grupo Cadastro.
    return toResponse(pacienteService.atualizar(id, toModel(request))); // Converte entrada, atualiza e converte a leitura resultante em resposta.
}
```

No service:

```java
@Transactional // Agrupa as atualizações de usuário e paciente.
public PacienteModel atualizar(Long id, PacienteModel paciente) { // Recebe os dados novos e devolve o model atualizado.
    PacienteModel atual = buscarPorId(id); // Lê a versão já gravada, incluindo dados internos.
    if (paciente.getCpf() != null && !paciente.getCpf().equals(atual.getCpf())) { // Se alguém enviou outro CPF, não aceita a mudança.
        throw new ValidacaoException("CPF não pode ser alterado após o cadastro"); // Bloqueia a alteração do identificador.
    }
    paciente.setCpf(atual.getCpf()); // Preserva o CPF interno mesmo que tenha sido omitido na entrada.
    validar(paciente); // Confere as regras do model pronto para persistir.
    paciente.setIdPaciente(id); // Usa o ID da rota para a linha de paciente.
    paciente.setIdUser(atual.getIdUser()); // Preserva a identidade vinculada; não aceita remapeá-la pelo JSON.
    userRepository.update(paciente); // Atualiza nome/email na tabela Usuario.
    if (paciente.getSenha() != null && !paciente.getSenha().isBlank()) { // Só muda senha quando uma nova foi informada.
        userRepository.updatePassword(paciente.getIdUser(), passwordEncoder.encode(paciente.getSenha())); // Grava um novo hash, nunca o texto original.
    }
    pacienteRepository.update(paciente); // Atualiza os dados específicos da tabela Paciente.
    return buscarPorId(id); // Relê o estado persistido e devolve esse model ao controller.
}
```

O SQL da segunda atualização, em `PacienteRepository`:

```java
String sql = "UPDATE dbo.Paciente SET cpf = ?, sexo = ?, telefone = ?, data_nasc = ?, id_convenio = ? WHERE id_paciente = ?"; // Altera só a linha identificada no WHERE.
return jdbcTemplate.update(sql, // Devolve a quantidade de linhas afetadas.
        paciente.getCpf(), // Primeiro ?: CPF que o service preservou.
        paciente.getSexo(), // Segundo ?: sexo normalizado.
        paciente.getTelefone(), // Terceiro ?: telefone.
        paciente.getDataNasc(), // Quarto ?: nascimento.
        paciente.getIdConvenio(), // Quinto ?: convênio.
        paciente.getIdPaciente()); // Sexto ?: identificador do WHERE, essencial para não alterar todas as linhas.
```

O campo de senha na edição administrativa é opcional. Essa operação não é o mesmo fluxo da troca da própria senha pelo perfil, que verifica a senha atual em `ContaService`.

**Pare e explique:** por que o CPF ainda passa pela validação do service se o formulário de edição não o envia? Onde ele foi recuperado?

## 19. Desativar não é apagar

No controller:

```java
@DeleteMapping("/{id}") // Usa o verbo DELETE para a operação exposta nessa rota.
public ResponseEntity<Void> desativar(@PathVariable Long id) { // A semântica interna deste sistema é desativação.
    pacienteService.desativar(id); // Delega ao service.
    return ResponseEntity.noContent().build(); // Produz 204, sem corpo.
}
```

No service:

```java
public void desativar(Long id) { // Não retorna um objeto.
    userRepository.deactivate(buscarPorId(id).getIdUser()); // Resolve o paciente, obtém o ID de usuário e altera o estado da identidade.
}
```

No repository de usuário:

```java
public int deactivate(Long idUser) { // Recebe ID de usuário, que pode ser diferente do ID de paciente.
    String sql = "UPDATE dbo.Usuario SET ativo = 0 WHERE id_usuario = ?"; // Marca a conta como inativa; não executa DELETE físico.
    return jdbcTemplate.update(sql, idUser); // Executa com parâmetro e devolve o número de linhas afetadas.
}
```

O histórico continua no banco. As verificações de conta ativa passam a impedir o uso normal dessa conta. O paciente desativado também não atende às regras de agendamento que exigem paciente ativo.

**Pare e explique:** por que o verbo HTTP, sozinho, não é suficiente para saber se o banco executou um DELETE ou um UPDATE?

## 20. Quando algo dá errado

Abra [GlobalExceptionHandler.java](smile/src/main/java/com/pure/smile/service/GlobalExceptionHandler.java).

```java
@RestControllerAdvice // Registra tratamento compartilhado de exceções dos controllers.
public class GlobalExceptionHandler {
    @ExceptionHandler(RegraDeNegocioException.ValidacaoException.class) // Seleciona a exceção de validação de negócio.
    public ResponseEntity<String> validacao(ValidacaoException e) { // Recebe a exceção lançada no fluxo.
        return ResponseEntity.badRequest().body(e.getMessage()); // Devolve 400 com a mensagem no corpo.
    }
} // Seleção de um dos handlers; o arquivo tem os demais.
```

| Situação | Onde observar | Resposta esperada no caminho correspondente |
| --- | --- | --- |
| DTO inválido | `@Validated`/`@Valid` e handler de entrada | `400` |
| Regra de negócio inválida | Service e handler de validação | `400` |
| Sem autenticação | Cadeia Spring Security | `401` na API |
| Sem permissão para operação/registro | Security ou `Acesso` | `403` |
| Paciente inexistente numa busca autorizada | Repository → service → handler | `404` |
| Duplicidade ou integridade do banco | JDBC e handler de integridade | `409` |
| Sucesso de cadastro | Controller | `201`, sem corpo neste endpoint |
| Sucesso de desativação | Controller | `204`, sem corpo |

Falhas de autenticação/autorização não são todas resolvidas por `GlobalExceptionHandler`: parte do trabalho ocorre nos filtros e handlers de segurança.

No navegador, `PSApi.request` transforma uma resposta de erro em uma rejeição/`Error`; o formulário captura e exibe a mensagem. O botão volta a ficar disponível pelo `finally`.

**Pare e explique:** em qual etapa você procuraria a causa de cada erro? Não comecem alterando o HTML se o servidor respondeu que a referência de convênio não existe.

## 21. Confirmar a trilha com testes e depuração

Abra [FluxosIntegradosTests.java](smile/src/test/java/com/pure/smile/FluxosIntegradosTests.java), especialmente `cadastrosApiPersistemCamposDePacientesDentistasETratamentos` e os testes de acesso de pacientes.

Trecho do teste real de cadastro:

```java
mvc.perform(post("/api/pacientes") // Monta uma requisição POST para o endpoint.
        .session(s) // Usa uma sessão autenticada preparada no teste.
        .with(csrf()) // Fornece o token de teste de proteção CSRF.
        .contentType(APPLICATION_JSON) // Define o formato do corpo.
        .content(pacienteJson)) // Fornece o JSON de cadastro preparado pelo teste.
        .andExpect(status().isCreated()); // Verifica que o endpoint devolveu 201.
```

O mesmo teste atualiza um paciente sem CPF, confere que o response não contém esse campo e verifica no repository que o CPF original permaneceu. Também testa CPF ausente na criação e o comportamento do campo sexo.

Os testes de integração usam SQL Server e transações com rollback nos dados preparados. Isso não transforma o script de atualização de esquema em uma migração automaticamente revertida: são momentos diferentes.

Para a interface, abra [test-ui.cjs](smile/scripts/test-ui.cjs). Ele verifica, entre outros comportamentos, CPF só no formulário de criação, ausência nas telas de leitura, orientações M/F, navegação e simulação financeira sem gravação. Não substitui a revisão visual no navegador.

### Exercício guiado, sem editar o sistema

1. Inicie o sistema conforme [TESTE_LOCAL.md](TESTE_LOCAL.md).
2. Entre com o administrador de teste e abra Pacientes.
3. Abra o formulário e identifique quais campos são definidos por `patientFields()`.
4. Se forem testar cadastro, usem dados fictícios diferentes dos exemplos existentes.
5. Na aba Network, localizem `POST /api/pacientes`, seu JSON, CSRF e o `201`.
6. Localizem o `GET /api/pacientes` que atualiza a lista.
7. Confirmem que a resposta não tem CPF nem senha.
8. Editem o paciente; confiram que o `PUT` não precisa enviar CPF.
9. Recarreguem a página e confirmem que a edição persistiu.
10. Entrem como um paciente e comparem quais registros chegam na resposta.

### Pontos de parada sugeridos no depurador

1. Primeira linha de `PacienteController.criar` — observar o DTO sem imprimir senha em logs.
2. `toModel` — comparar nomes dos campos e normalização de sexo.
3. Primeira linha de `PacienteService.criar` — seguir validação, papel e codificação.
4. `UserRepository.save` — ver a criação do comando e o ID devolvido.
5. `PacienteRepository.save` — acompanhar a segunda gravação com a chave estrangeira.
6. `RowMapper` da listagem — observar uma linha virar objeto.
7. `toResponse` — conferir a ausência de CPF e senha no contrato público.

## 22. Fechar o raciocínio e seguir para os outros módulos

### Caminho de criação, em ordem de execução

```text
Formulário de pacientes
    → evento de envio e função onSave em app.js
    → PSApi.request: JSON, cookie e CSRF
    → filtros de segurança: conta ativa e permissão administrativa
    → PacienteRequest e validação dos grupos Default + Cadastro
    → PacienteController.criar → toModel
    → PacienteService.criar → validar → BCrypt
    → UserRepository.save → INSERT Usuario → ID de usuário
    → PacienteRepository.save → INSERT Paciente com a relação
    → conclusão da transação e HTTP 201
    → load() faz novas leituras
    → repository e RowMapper produzem models
    → filtro de autorização e toResponse produzem DTOs
    → JSON volta para api.js
    → app.js guarda os dados em memória e renderiza a tabela
```

### Seis perguntas para explicar sem decorar

- Onde o JSON vira objeto Java, e onde uma linha SQL vira objeto Java? São conversões diferentes.
- Quem define o papel de paciente e quem codifica a senha?
- Por que são gravadas duas tabelas e existem dois IDs?
- Quem decide o que pode aparecer na resposta?
- Por que o cadastro retorna `201` sem corpo e depois a interface busca a lista?
- Por que o mesmo formulário pode criar com CPF e editar sem precisar dele?

### Próximas trilhas, usando o mesmo método

| Trilha | Siga os arquivos equivalentes | Diferença que merece atenção |
| --- | --- | --- |
| Procedimentos | Request → Controller → Service → Repository → Response | `BigDecimal` e catálogo de preços |
| Convênios | Request → Controller → Service → Repository → Response | Preservar `ativo` ao editar |
| Dentistas | Request → Controller → Service → UserRepository + DentistaRepository → Response | Herança e papel profissional |
| Consultas | Request → Controller → Service → Repository → Response | Datas futuras, conflitos, estado ativo e status |
| Tratamentos/financeiro | TratamentoController e FinanceiroController → services → repositories | Relações, preço histórico, transação e pagamento único |
| Conta/perfil | ContaController → ContaService → ContaRepository/UserRepository | Identidade atual, preferências e troca de senha |

Esta trilha explica um fluxo completo, não cada linha de todos os módulos. Usem a tabela de próximas trilhas para continuar os estudos. O material está pronto para estudar; entender e testar cada etapa continua sendo trabalho do grupo.

## Organização sugerida para o grupo

- **Encontro 1:** etapas 1–6. Cada pessoa explica uma peça da inicialização, banco, models ou DTOs.
- **Encontro 2:** etapas 7–10. Sigam login, formulário, HTTP e controller.
- **Encontro 3:** etapas 11–16. Acompanhem a gravação e a resposta voltando à tela.
- **Encontro 4:** etapas 17–22. Façam busca, edição, desativação e leitura dos testes.

Ao terminar cada encontro, uma pessoa explica o caminho sem olhar o texto; outra aponta os arquivos que comprovam a explicação. Evitem apenas ler os comentários em voz alta sem executar ou acompanhar o fluxo.
