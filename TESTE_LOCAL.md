# PureSmile — acesso para testes locais

## Abrir no navegador

Acesse **http://localhost:8080/**. O servidor Spring Boot entrega o HTML, CSS, JavaScript e API; não abra o HTML por duplo clique nem inicie outro servidor para o front-end.

As contas abaixo foram solicitadas para demonstração local. Os dados são fictícios, mas são registros persistidos no SQL Server. Não são os antigos arrays de demonstração do JavaScript. Não use essas contas/senhas conhecidas em uma publicação ou com dados reais.

| Perfil | Email | Senha de demonstração |
| --- | --- | --- |
| Administrador | `admin.demo@puresmile.test` | `TestePureSmile2026!` |
| Dentista Ana | `dentista1.demo@puresmile.test` | `TestePureSmile2026!` |
| Dentista Bruno | `dentista2.demo@puresmile.test` | `TestePureSmile2026!` |
| Paciente Carla | `paciente1.demo@puresmile.test` | `TestePureSmile2026!` |
| Paciente Diego | `paciente2.demo@puresmile.test` | `TestePureSmile2026!` |

Os identificadores CPF, CNPJ, CRO e contatos de demonstração são artificiais e não devem ser usados fora deste teste. O script não envia mensagens nem acessa operadoras de pagamento.

## Exemplos preparados

- Seis convênios de exemplo, incluindo Sorriso Saúde, Odonto Essencial e Bem Viver Dental.
- Seis dentistas e oito pacientes com contas próprias, sem rótulos DEMO nos nomes.
- Doze procedimentos no catálogo, incluindo limpeza de R$ 150 e avaliação de R$ 80.
- Dez consultas e tratamentos em diferentes situações.
- Tratamentos agendados, finalizados com cobrança vencida e finalizados/quitados.
- Cada tratamento de exemplo possui itens que totalizam R$ 230.

Os exemplos ficam no banco para você testar; não são apagados ao sair. O recebimento de exemplo é apenas um registro fictício no sistema, sem movimentação de dinheiro.

As contas adicionais usam `dentista3.demo@puresmile.test` até `dentista6.demo@puresmile.test` e `paciente3.demo@puresmile.test` até `paciente8.demo@puresmile.test`, com a mesma senha de testes. Os emails anteriores foram preservados para não quebrar seus acessos.

## Roteiro de testes

1. Entre como administrador e confira os números do início.
2. Abra Pacientes e os históricos de Carla e Diego.
3. Em Gestão da clínica, confira dentistas e convênio. Edite o nome de um convênio ativo e confirme que ele continua ativo.
4. Na Agenda, encontre a consulta agendada e teste a remarcação. Horários duplicados do mesmo dentista devem ser recusados.
5. Em Tratamentos e procedimentos, consulte os itens e seus preços. Alterar o catálogo não deve alterar preços já registrados nos itens.
6. No Financeiro, compare o tratamento a receber com o quitado. Não deve ser possível pagar novamente o quitado. Para quitar outro, ele precisa estar finalizado e o valor precisa corresponder ao total dos itens.
7. Entre com cada dentista: o financeiro não deve estar disponível e alterações clínicas devem respeitar o dentista da consulta.
8. Entre com Carla e depois Diego. Cada paciente deve ver somente seus próprios registros; confirme que os históricos são diferentes.
9. Salve preferências de tema e recarregue. Saia e entre novamente para conferir persistência.
10. Se alterar email ou senha de uma conta, anote a nova credencial: o sistema exigirá novo login e a tabela acima deixará de valer para essa conta.

11. Como paciente, em Meus pagamentos, abra os detalhes de uma cobrança pendente e clique em Simular pagamento. Escolha Pix, cartão ou boleto. A simulação não envia pagamento à API, não pede dados de cartão e não altera a situação ou o valor pago.
12. Confirme, inclusive como administrador, que o CPF de paciente não aparece nas listas, históricos ou respostas da API. Ele é obrigatório somente ao cadastrar; a edição o preserva internamente. No campo sexo, use M ou F conforme a legenda.
13. Navegue pelo menu, volte e avance no navegador. As seções devem mudar sem recarregar o documento ou apagar o menu. Nenhum dado clínico é armazenado em localStorage/sessionStorage para produzir esse efeito.

Evite excluir ou desativar todas as contas enquanto estiver seguindo este roteiro. O script não redefine senhas nem restaura o estado de registros existentes.

## Reiniciar o servidor depois

Na pasta `smile`, com o SQL Server funcionando e o `.env` configurado:

```bash
java -jar target/smile-0.0.1-SNAPSHOT.jar
```

Ou execute `./mvnw spring-boot:run` para trabalhar com o código-fonte. Use apenas uma instância na porta 8080.

As contas já criadas permanecem no banco. Não é necessário manter as variáveis de bootstrap para continuar usando o administrador de demonstração.

## Recriar exemplos ausentes, se necessário

O script é opt-in, usa a API local e procura registros existentes antes de cadastrar. Ele não apaga dados nem redefine registros que você já alterou.

```bash
cd smile
PURESMILE_DEMO_PASSWORD='TestePureSmile2026!' python3 scripts/seed-demo.py
```

O servidor precisa estar funcionando e o administrador da tabela deve existir com essa senha. Se você mudar a senha do administrador ou de uma conta demo, não execute o script esperando que ele a restaure.

Para entender a arquitetura e estudar cada camada, consulte [TRILHA_PACIENTES_COMENTADA.md](TRILHA_PACIENTES_COMENTADA.md).
