-- Sistema de Energia (geradora com venda de lote) - PostgreSQL
-- Execute: psql -U postgres -d energia -f schema.sql

CREATE TABLE cliente (
    id_cliente   SERIAL PRIMARY KEY,
    nome         VARCHAR(120) NOT NULL,
    cpf_cnpj     VARCHAR(18)  NOT NULL UNIQUE,
    tipo_pessoa  CHAR(1)      NOT NULL CHECK (tipo_pessoa IN ('F', 'J')),
    email        VARCHAR(120),
    telefone     VARCHAR(20),
    ativo        BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE classe_consumo (
    id_classe  SERIAL PRIMARY KEY,
    nome       VARCHAR(40) NOT NULL UNIQUE,
    ativo      BOOLEAN     NOT NULL DEFAULT TRUE
);

CREATE TABLE tarifa (
    id_tarifa        SERIAL PRIMARY KEY,
    id_classe        INT           NOT NULL REFERENCES classe_consumo (id_classe),
    valor_kwh        NUMERIC(10,4) NOT NULL CHECK (valor_kwh > 0),
    vigencia_inicio  DATE          NOT NULL,
    vigencia_fim     DATE,
    CHECK (vigencia_fim IS NULL OR vigencia_fim >= vigencia_inicio)
);

CREATE TABLE unidade_geradora (
    id_geradora  SERIAL PRIMARY KEY,
    nome         VARCHAR(100) NOT NULL,
    tipo_fonte   VARCHAR(20)  NOT NULL CHECK (tipo_fonte IN ('SOLAR', 'EOLICA', 'HIDRICA', 'OUTRA')),
    potencia_kw  NUMERIC(12,2) NOT NULL CHECK (potencia_kw > 0),
    cidade       VARCHAR(80),
    uf           CHAR(2),
    status       VARCHAR(20) NOT NULL DEFAULT 'ATIVA' CHECK (status IN ('ATIVA', 'INATIVA'))
);

CREATE TABLE geracao (
    id_geracao       SERIAL PRIMARY KEY,
    id_geradora      INT           NOT NULL REFERENCES unidade_geradora (id_geradora),
    mes_referencia   DATE          NOT NULL,  -- sempre o dia 1 do mes
    kwh_gerado       NUMERIC(14,2) NOT NULL CHECK (kwh_gerado >= 0),
    UNIQUE (id_geradora, mes_referencia)
);

CREATE TABLE unidade_consumidora (
    id_unidade           SERIAL PRIMARY KEY,
    id_cliente           INT           NOT NULL REFERENCES cliente (id_cliente),
    id_classe            INT           NOT NULL REFERENCES classe_consumo (id_classe),
    logradouro           VARCHAR(150)  NOT NULL,
    cidade               VARCHAR(80)   NOT NULL,
    uf                   CHAR(2)       NOT NULL,
    saldo_excedente_kwh  NUMERIC(14,2) NOT NULL DEFAULT 0 CHECK (saldo_excedente_kwh >= 0),
    status               VARCHAR(20)   NOT NULL DEFAULT 'ATIVA' CHECK (status IN ('ATIVA', 'INATIVA'))
);

CREATE TABLE contrato (
    id_contrato          SERIAL PRIMARY KEY,
    id_unidade           INT           NOT NULL REFERENCES unidade_consumidora (id_unidade),
    qtd_kwh_lote         NUMERIC(14,2) NOT NULL CHECK (qtd_kwh_lote > 0),
    percentual_desconto  NUMERIC(5,2)  NOT NULL CHECK (percentual_desconto >= 0 AND percentual_desconto < 100),
    data_inicio          DATE          NOT NULL,
    data_fim             DATE,
    status               VARCHAR(20)   NOT NULL DEFAULT 'ATIVO' CHECK (status IN ('ATIVO', 'ENCERRADO', 'CANCELADO')),
    CHECK (data_fim IS NULL OR data_fim >= data_inicio)
);

-- no maximo um contrato ativo por unidade consumidora
CREATE UNIQUE INDEX uq_contrato_ativo_por_uc ON contrato (id_unidade) WHERE status = 'ATIVO';

CREATE TABLE medidor (
    id_medidor       SERIAL PRIMARY KEY,
    id_unidade       INT         NOT NULL REFERENCES unidade_consumidora (id_unidade),
    numero_serie     VARCHAR(40) NOT NULL UNIQUE,
    data_instalacao  DATE        NOT NULL,
    ativo            BOOLEAN     NOT NULL DEFAULT TRUE
);

-- no maximo um medidor ativo por unidade
CREATE UNIQUE INDEX uq_medidor_ativo_por_uc ON medidor (id_unidade) WHERE ativo;

CREATE TABLE leitura (
    id_leitura    SERIAL PRIMARY KEY,
    id_medidor    INT           NOT NULL REFERENCES medidor (id_medidor),
    data_leitura  DATE          NOT NULL,
    leitura_kwh   NUMERIC(14,2) NOT NULL CHECK (leitura_kwh >= 0),
    UNIQUE (id_medidor, data_leitura)
);

CREATE TABLE fatura (
    id_fatura             SERIAL PRIMARY KEY,
    id_unidade            INT           NOT NULL REFERENCES unidade_consumidora (id_unidade),
    id_contrato           INT           NOT NULL REFERENCES contrato (id_contrato),
    id_tarifa             INT           NOT NULL REFERENCES tarifa (id_tarifa),
    mes_referencia        DATE          NOT NULL,  -- sempre o dia 1 do mes
    consumo_kwh           NUMERIC(14,2) NOT NULL CHECK (consumo_kwh >= 0),
    kwh_lote_cobrado      NUMERIC(14,2) NOT NULL CHECK (kwh_lote_cobrado >= 0),
    kwh_acima_lote        NUMERIC(14,2) NOT NULL DEFAULT 0 CHECK (kwh_acima_lote >= 0),
    kwh_abatido_saldo     NUMERIC(14,2) NOT NULL DEFAULT 0 CHECK (kwh_abatido_saldo >= 0),
    kwh_excedente_gerado  NUMERIC(14,2) NOT NULL DEFAULT 0 CHECK (kwh_excedente_gerado >= 0),
    valor_lote            NUMERIC(14,2) NOT NULL CHECK (valor_lote >= 0),
    valor_acima_lote      NUMERIC(14,2) NOT NULL DEFAULT 0 CHECK (valor_acima_lote >= 0),
    valor_total           NUMERIC(14,2) NOT NULL CHECK (valor_total >= 0),
    numero_boleto         VARCHAR(48)   NOT NULL UNIQUE,
    data_vencimento       DATE          NOT NULL,
    status                VARCHAR(20)   NOT NULL DEFAULT 'ABERTA' CHECK (status IN ('ABERTA', 'PAGA', 'ATRASADA', 'CANCELADA')),
    UNIQUE (id_unidade, mes_referencia),
    CHECK (kwh_abatido_saldo <= kwh_acima_lote)
);

CREATE TABLE pagamento (
    id_pagamento     SERIAL PRIMARY KEY,
    id_fatura        INT           NOT NULL REFERENCES fatura (id_fatura),
    data_pagamento   DATE          NOT NULL,
    valor_pago       NUMERIC(14,2) NOT NULL CHECK (valor_pago > 0),
    forma_pagamento  VARCHAR(20)   NOT NULL CHECK (forma_pagamento IN ('PIX', 'BOLETO', 'CARTAO', 'TRANSFERENCIA'))
);

CREATE TABLE movimento_excedente (
    id_movimento    SERIAL PRIMARY KEY,
    id_unidade      INT           NOT NULL REFERENCES unidade_consumidora (id_unidade),
    id_fatura       INT           NOT NULL REFERENCES fatura (id_fatura),
    tipo            VARCHAR(10)   NOT NULL CHECK (tipo IN ('CREDITO', 'DEBITO')),
    kwh             NUMERIC(14,2) NOT NULL CHECK (kwh > 0),
    data_movimento  DATE          NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE sobra_mensal (
    id_sobra              SERIAL PRIMARY KEY,
    mes_referencia        DATE          NOT NULL UNIQUE,  -- sempre o dia 1 do mes
    kwh_gerado_total      NUMERIC(14,2) NOT NULL,
    kwh_contratado_total  NUMERIC(14,2) NOT NULL,
    kwh_sobra             NUMERIC(14,2) NOT NULL  -- gerado - contratado (pode ser negativo)
);

-- acesso administrativo (login por CPF + senha)
-- a senha NUNCA fica em texto puro: guarda-se apenas o hash (ex.: BCrypt gerado no Java)
CREATE TABLE usuario_admin (
    id_admin    SERIAL PRIMARY KEY,
    nome        VARCHAR(120) NOT NULL,
    cpf         CHAR(11)     NOT NULL UNIQUE CHECK (cpf ~ '^[0-9]{11}$'),  -- somente digitos
    senha_hash  VARCHAR(100) NOT NULL,
    ativo       BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- exemplo de criacao de admin direto no banco (troque o CPF e a senha; requer a extensao pgcrypto):
-- CREATE EXTENSION IF NOT EXISTS pgcrypto;
-- INSERT INTO usuario_admin (nome, cpf, senha_hash)
-- VALUES ('Nome do Admin', '00000000000', crypt('SUA_SENHA_AQUI', gen_salt('bf')));
--
-- exemplo de validacao de login (retorna a linha se CPF e senha conferem):
-- SELECT id_admin, nome FROM usuario_admin
--  WHERE cpf = '00000000000' AND ativo AND senha_hash = crypt('SENHA_DIGITADA', senha_hash);

-- indices nas chaves estrangeiras mais consultadas
CREATE INDEX idx_uc_cliente        ON unidade_consumidora (id_cliente);
CREATE INDEX idx_fatura_contrato   ON fatura (id_contrato);
CREATE INDEX idx_pagamento_fatura  ON pagamento (id_fatura);
CREATE INDEX idx_mov_unidade       ON movimento_excedente (id_unidade);

-- dados iniciais
INSERT INTO classe_consumo (nome) VALUES ('Residencial'), ('Comercial'), ('Industrial'), ('Rural');

-- fechamento mensal da sobra (exemplo para o mes 2026-12-01)
-- INSERT INTO sobra_mensal (mes_referencia, kwh_gerado_total, kwh_contratado_total, kwh_sobra)
-- SELECT DATE '2026-12-01',
--        COALESCE((SELECT SUM(kwh_gerado)   FROM geracao  WHERE mes_referencia = DATE '2026-12-01'), 0),
--        COALESCE((SELECT SUM(qtd_kwh_lote) FROM contrato WHERE status = 'ATIVO'), 0),
--        COALESCE((SELECT SUM(kwh_gerado)   FROM geracao  WHERE mes_referencia = DATE '2026-12-01'), 0)
--      - COALESCE((SELECT SUM(qtd_kwh_lote) FROM contrato WHERE status = 'ATIVO'), 0);
