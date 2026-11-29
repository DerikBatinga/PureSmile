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

O módulo principal está em `smile/`: API Spring Boot com JDBC e banco SQL Server. As telas em `smile/src/main/java/com/pure/smile/view/` ainda são uma demonstração com dados em memória. O login visual seleciona um perfil demonstrativo; ele não autentica na API. A API usa a autenticação padrão do Spring Security. Os cadastros da tela não são gravados no banco.

`Banco/` é um aplicativo Swing e MySQL separado, com repositório Git próprio. Seu esquema de clientes não é o esquema do módulo `smile`; não execute esse SQL no banco `puresmile`.

Para o módulo principal, configure `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` a partir de `smile/env.example`. Consulte [o guia do banco](smile/db/README.md) antes de aplicar o esquema. Os testes de integração requerem um SQL Server disponível. A configuração Java do `pom.xml` ainda diverge entre as versões 21 e 25, portanto o build depende de um JDK 25 até que isso seja reconciliado.

```bash
cd smile
./mvnw test
./mvnw package
```

Veja [as convenções de contribuição](CONTRIBUTING.md) para mudanças futuras.

## 👨‍💻 Equipe

* Derik Soares - <a href="https://github.com/derikbatinga">Perfil</a>
* Douglas Soares - <a href="https://github.com/DouglasSoaresSilva">Perfil</a>
* Guilherme Izidio - <a href="https://github.com/Guilhermezi">Perfil</a>
* Isaac Nogueira - <a href="https://github.com/Isaac-Nogueira">Perfil</a>

Projeto desenvolvido pelos alunos do curso de Desenvolvimento de Sistemas para fins acadêmicos.

## 📄 Licença

Projeto acadêmico com fins comerciais.
