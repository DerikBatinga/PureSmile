# Contribuição

## Escopo

`smile/` é a API Spring Boot e a interface demonstrativa. `Banco/` é um aplicativo Swing/MySQL independente; não misture seus esquemas ou bibliotecas. Evite alterar arquivos gerados (`target/`), configurações locais, `.env` e arquivos de IDE.

## Convenções

- Use UTF-8, LF e quatro espaços em Java, JavaScript, CSS e HTML; `.editorconfig` registra o básico.
- Mantenha controladores REST para entrada/saída HTTP, serviços para regras de negócio e repositórios para SQL. Use consultas parametrizadas.
- Preserve nomes de campos e rotas públicas sem uma revisão explícita de contrato. Para código novo de domínio, prefira os nomes em português já usados nos métodos `buscarPorId` e `listarTodos`.
- Defina validações de entrada em DTOs e mantenha regras de negócio verificáveis nos serviços. Novas mudanças de contrato devem manter DTO, serviço, esquema e teste alinhados.
- Trate valores de formulários como texto ao renderizar HTML. Se for necessário usar templates HTML, escape o valor na saída.
- Associe cada `label` ao controle correspondente e garanta um nome acessível para controles apenas com ícone.
- Explique alterações de esquema, autenticação, rotas e modelo de pagamento antes de implementá-las; essas decisões afetam dados ou comportamento.

## Verificação

No módulo `smile`, rode `./mvnw test` e `./mvnw package` com JDK e SQL Server configurados. Para JavaScript, `node --check` verifica sintaxe; ainda não há lint nem testes automatizados da interface. O `pom.xml` contém versões Java divergentes e deve ser reconciliado antes de exigir um JDK único na equipe.
