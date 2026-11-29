-- Atualiza apenas os exemplos conhecidos. Não altera valores, pagamentos ou credenciais.
SET XACT_ABORT ON;
BEGIN TRANSACTION;
UPDATE dbo.Usuario SET nome=N'Ana Ribeiro' WHERE email=N'dentista1.demo@puresmile.test' AND nome=N'Ana Dentista DEMO';
UPDATE dbo.Usuario SET nome=N'Bruno Martins' WHERE email=N'dentista2.demo@puresmile.test' AND nome=N'Bruno Dentista DEMO';
UPDATE dbo.Usuario SET nome=N'Carla Souza' WHERE email=N'paciente1.demo@puresmile.test' AND nome=N'Carla Paciente DEMO';
UPDATE dbo.Usuario SET nome=N'Diego Almeida' WHERE email=N'paciente2.demo@puresmile.test' AND nome=N'Diego Paciente DEMO';
UPDATE dbo.Usuario SET nome=N'Mariana Costa' WHERE email=N'admin.demo@puresmile.test' AND nome=N'Administrador';
UPDATE dbo.Dentista SET cro=N'SP-10001' WHERE cro=N'DEMO-CRO-1' AND id_usuario IN (SELECT id_usuario FROM dbo.Usuario WHERE email=N'dentista1.demo@puresmile.test');
UPDATE dbo.Dentista SET cro=N'SP-10002' WHERE cro=N'DEMO-CRO-2' AND id_usuario IN (SELECT id_usuario FROM dbo.Usuario WHERE email=N'dentista2.demo@puresmile.test');
UPDATE dbo.Convenio SET nome=N'Sorriso Saúde',cobertura_descricao=N'Avaliações e procedimentos preventivos.' WHERE cnpj='99000000000100' AND nome=N'DEMO — Convênio de testes';
UPDATE dbo.Procedimento SET nome=N'Limpeza',descricao=N'Profilaxia e remoção de placa bacteriana.' WHERE nome=N'DEMO — Limpeza';
UPDATE dbo.Procedimento SET nome=N'Avaliação',descricao=N'Avaliação clínica e planejamento do cuidado.' WHERE nome=N'DEMO — Avaliação';
UPDATE dbo.Tratamento SET nome=N'Plano preventivo',descricao=N'Avaliação e acompanhamento da saúde bucal.' WHERE nome=N'DEMO — Tratamento agendado' AND id_paciente IN (SELECT p.id_paciente FROM dbo.Paciente p JOIN dbo.Usuario u ON u.id_usuario=p.id_usuario WHERE u.email=N'paciente1.demo@puresmile.test');
UPDATE dbo.Tratamento SET nome=N'Avaliação e acompanhamento',descricao=N'Avaliação e acompanhamento da saúde bucal.' WHERE nome=N'DEMO — Tratamento a receber' AND id_paciente IN (SELECT p.id_paciente FROM dbo.Paciente p JOIN dbo.Usuario u ON u.id_usuario=p.id_usuario WHERE u.email=N'paciente2.demo@puresmile.test');
UPDATE dbo.Tratamento SET nome=N'Cuidado preventivo concluído',descricao=N'Profilaxia e avaliação odontológica.' WHERE nome=N'DEMO — Tratamento quitado' AND id_paciente IN (SELECT p.id_paciente FROM dbo.Paciente p JOIN dbo.Usuario u ON u.id_usuario=p.id_usuario WHERE u.email=N'paciente1.demo@puresmile.test');
UPDATE dbo.Consulta SET observacoes=N'Avaliação odontológica e planejamento preventivo.' WHERE observacoes IN (N'DEMO — Tratamento agendado — consulta de exemplo',N'DEMO — Tratamento a receber — consulta de exemplo',N'DEMO — Tratamento quitado — consulta de exemplo') AND id_paciente IN (SELECT p.id_paciente FROM dbo.Paciente p JOIN dbo.Usuario u ON u.id_usuario=p.id_usuario WHERE u.email IN (N'paciente1.demo@puresmile.test',N'paciente2.demo@puresmile.test'));
COMMIT;
