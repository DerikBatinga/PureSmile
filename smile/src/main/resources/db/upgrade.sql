IF OBJECT_ID('dbo.UsuarioPreferencia', 'U') IS NULL
CREATE TABLE dbo.UsuarioPreferencia (id_usuario BIGINT NOT NULL PRIMARY KEY REFERENCES dbo.Usuario(id_usuario), tema NVARCHAR(10) NOT NULL DEFAULT 'light', notificacoes BIT NOT NULL DEFAULT 1);
IF OBJECT_ID('dbo.Configuracao', 'U') IS NULL
CREATE TABLE dbo.Configuracao (chave NVARCHAR(50) PRIMARY KEY, valor NVARCHAR(500) NOT NULL);
IF COL_LENGTH('dbo.Tratamento', 'vencimento') IS NULL
ALTER TABLE dbo.Tratamento ADD vencimento DATE NULL;
IF COL_LENGTH('dbo.Tratamento', 'metodo_pagamento') IS NULL
ALTER TABLE dbo.Tratamento ADD metodo_pagamento NVARCHAR(30) NULL;
IF COL_LENGTH('dbo.TratamentoProcedimento', 'preco_unitario') IS NULL
ALTER TABLE dbo.TratamentoProcedimento ADD preco_unitario DECIMAL(10,2) NULL;
IF COL_LENGTH('dbo.Dentista', 'cpf') IS NULL
ALTER TABLE dbo.Dentista ADD cpf CHAR(11) NULL;
IF COL_LENGTH('dbo.Dentista', 'data_nasc') IS NULL
ALTER TABLE dbo.Dentista ADD data_nasc DATE NULL;
UPDATE tp SET preco_unitario = p.valor FROM dbo.TratamentoProcedimento tp JOIN dbo.Procedimento p ON p.id_procedimento = tp.id_procedimento WHERE tp.preco_unitario IS NULL;
