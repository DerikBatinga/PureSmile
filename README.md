# 🦷 Pure Smile

Sistema de Gerenciamento para Clínica Odontológica desenvolvido como projeto acadêmico do curso de Desenvolvimento de Sistemas.

## 📋 Sobre o Projeto

O **Pure Smile** é uma aplicação desenvolvida para auxiliar no gerenciamento de clínicas odontológicas, permitindo o controle de pacientes, consultas, procedimentos odontológicos, pagamentos e perfis de usuários.

O sistema foi projetado para centralizar as informações da clínica em uma única plataforma, proporcionando mais organização, eficiência e praticidade no atendimento.

## 🎯 Missão do Sistema

Oferecer uma solução moderna, intuitiva e eficiente para a gestão de clínicas odontológicas, contribuindo para uma melhor experiência tanto para os profissionais quanto para os pacientes.

## 🏥 Nome da Clínica

**Pure Smile**

Slogan sugerido:

> Seu sorriso, nossa prioridade.


## 🖥️ Módulos do Sistema

* Login
* Dashboard
* Pacientes
* Agenda
* Procedimentos
* Pagamentos
* Perfil

## 🏗️ Tecnologias Utilizadas

* Java
* Spring Boot
* SQL Server (módulo `smile`)
* JDBC
* MVC (Model-View-Controller)
* AbacatePay (integração planejada; não implementada)

## Estado atual e execução

O módulo principal está em `smile/`: API Spring Boot com JDBC e banco SQL Server. As telas consultam e gravam dados reais pela API. O login usa email e senha dos usuários do banco, com sessão HTTP, proteção CSRF e bloqueio de contas inativas. Não existem contas ou senhas padrão.

Administradores gerenciam cadastros, clínica e financeiro. Dentistas consultam os cadastros clínicos e alteram consultas e tratamentos ligados ao próprio atendimento. Pacientes só consultam seus próprios dados clínicos e financeiros. Todos podem editar nome/email, trocar a própria senha e salvar preferências de tema e exibição de próximas consultas. Nome/email e senha exigem novo login após a alteração.

No financeiro, os procedimentos são associados ao tratamento com quantidade e preço registrado no momento da associação. A administração informa vencimento e método, e registra a quitação integral de um tratamento finalizado. Não há parcelamento nem cobrança automática por banco, Pix ou AbacatePay; selecionar o método apenas registra como o valor foi recebido. Tratamentos pagos ficam bloqueados para alterações e recebimentos duplicados.

O paciente tem uma simulação de pagamento local (Pix, cartão ou boleto), sem cobrança, transmissão de dados bancários ou alteração financeira no banco. Seu painel mostra total pago e valores em aberto. O perfil de dentista não recebe CPF de pacientes pela API. A navegação interna mantém o documento e o menu, usando a History API e dados apenas em memória, sem cache clínico persistente no navegador.

O CPF de paciente é solicitado somente no cadastro e mantido internamente: não aparece nas respostas da API, listas, históricos ou edição, inclusive para administradores. A edição preserva o CPF já cadastrado. O campo sexo aceita M ou F (opcional), com indicação no formulário. A paleta azul/cinza original e o dentinho animado do login foram preservados.

Verificações de interface: execute `node smile/scripts/test-ui.cjs` na raiz para testar os indicadores por perfil, ausência de CPF no atendimento, simulação sem gravação e navegação sem recarregamento.

`Banco/` é um aplicativo Swing e MySQL separado, com repositório Git próprio. Seu esquema de clientes não é o esquema do módulo `smile`; não execute esse SQL no banco `puresmile`.

Para o módulo principal, use JDK 21 e configure `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` a partir de `smile/env.example`. Consulte [o guia do banco](smile/db/README.md) antes de aplicar o esquema. Os testes de integração requerem um SQL Server disponível.

```bash
cd smile
./mvnw test
./mvnw package
```

### Iniciar e testar as telas

Para os acessos de demonstração e um roteiro de teste manual, veja [TESTE_LOCAL.md](TESTE_LOCAL.md).

A [trilha comentada de pacientes](TRILHA_PACIENTES_COMENTADA.md) acompanha um fluxo completo, com trechos explicados linha por linha, da inicialização até a tela.

1. Configure `smile/.env` usando `smile/env.example`, sem versionar credenciais.
2. Para criar o primeiro administrador, informe um email novo em `BOOTSTRAP_ADMIN_EMAIL` e uma senha de 8 a 72 caracteres em `BOOTSTRAP_ADMIN_PASSWORD`. A inicialização cria a conta somente se o email não existir; ela não promove contas existentes. Remova essas duas configurações após a criação.
3. Na pasta `smile`, execute `./mvnw spring-boot:run` e abra `http://localhost:8080/`. O programa lê o `.env` dessa pasta; variáveis do ambiente têm prioridade.
4. Entre com o administrador e cadastre convênios e dentistas em **Gestão da clínica**, pacientes em **Pacientes** e preços no catálogo em **Tratamentos e procedimentos**.
5. Agende uma consulta, crie um tratamento vinculado a ela e adicione procedimentos/quantidades. Finalize o tratamento e registre vencimento e quitação no **Financeiro**.
6. Confira persistência recarregando as telas e testando logins de dentista e paciente. Pacientes não devem visualizar registros de outros pacientes; dentistas não acessam o financeiro.

O esquema base precisa existir (`smile/db/schema.sql`, somente para banco vazio). A inicialização aplica automaticamente `src/main/resources/db/upgrade.sql`, uma atualização aditiva e idempotente que preserva os registros. Faça backup antes de atualizar um banco importante. Associações antigas sem preço registrado usam o preço atual do catálogo na migração; revise esses valores históricos antes de registrar recebimentos.

O JAR inclui HTML, CSS, JavaScript e imagens; também pode ser executado com `java -jar target/smile-0.0.1-SNAPSHOT.jar` a partir da pasta `smile`. Em hospedagem, configure HTTPS e `SERVER_SERVLET_SESSION_COOKIE_SECURE=true`.

Os testes de integração usam transações com rollback para os dados de teste. A atualização aditiva de esquema permanece aplicada. A suíte cobre login/logout, CSRF, isolamento de pacientes, permissões, convênios, consultas, perfil, preferências e quitação financeira. A revisão visual e melhorias adicionais de interface ficam para a etapa seguinte aos testes de uso.

Veja [as convenções de contribuição](CONTRIBUTING.md) para mudanças futuras.

## 👨‍💻 Equipe

* Derik Soares - <a href="https://github.com/derikbatinga">Perfil</a>
* Douglas Soares - <a href="https://github.com/DouglasSoaresSilva">Perfil</a>
* Guilherme Izidio - <a href="https://github.com/Guilhermezi">Perfil</a>
* Isaac Nogueira - <a href="https://github.com/Isaac-Nogueira">Perfil</a>

Projeto desenvolvido pelos alunos do curso de Desenvolvimento de Sistemas para fins acadêmicos.

## 📄 Licença

Projeto acadêmico com fins comerciais.
