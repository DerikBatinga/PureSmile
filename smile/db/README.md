# Banco local PureSmile

`schema.sql` segue o MLR corrigido: oito tabelas, IDs `BIGINT`, `Tratamento` ligado a `Consulta` e associação `TratamentoProcedimento`. Inclui `Usuario.role` e os campos de pagamento do backend. Não insere dados de exemplo.

Execute **uma vez**, somente em um banco `puresmile` vazio. O script recusa uma base que já contém tabelas.

```bash
cd smile
bash -c 'set -a; source .env; set +a; docker compose up -d; docker compose exec -T -e SQLCMDPASSWORD="$DB_PASSWORD" sqlserver /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -C -d puresmile -b -i /dev/stdin < db/schema.sql'
```

Para validar os repositórios, com o container em execução e o `.env` preenchido:

```bash
./mvnw test
```

O teste de integração lê o `.env` local quando as variáveis `DB_*` não estão exportadas, abre uma transação e a reverte; os registros de teste não ficam no banco. Login pelo banco, rotas REST e registro manual de pagamentos estão implementados. Integração com operadora de pagamentos externa não está implementada.

Na inicialização, `src/main/resources/db/upgrade.sql` adiciona preferências por usuário, configurações da clínica, vencimento/método de pagamento, preço por procedimento associado e CPF/nascimento de dentistas. Esse script é idempotente e não apaga tabelas ou dados. O usuário do banco precisa de permissão para essas alterações. Os preços de associações antigas sem histórico são preenchidos com o valor atual do catálogo; revise esses registros. O teste reverte dados, mas não reverte essa migração executada na inicialização.
