-- Script de criação do banco usado pela aplicação AssistenciaTecnica.
-- Execute no MySQL (Workbench, DBeaver ou linha de comando) antes de rodar o programa.

CREATE DATABASE IF NOT EXISTS assistencia_tecnica
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE assistencia_tecnica;

CREATE TABLE IF NOT EXISTS clientes (
    cpf      VARCHAR(14)  NOT NULL,
    nome     VARCHAR(100) NOT NULL,
    telefone VARCHAR(20),
    email    VARCHAR(100),
    senha    VARCHAR(50)  NOT NULL,
    PRIMARY KEY (cpf)
);

CREATE TABLE IF NOT EXISTS funcionarios (
    cpf                VARCHAR(14)  NOT NULL,
    nome               VARCHAR(100) NOT NULL,
    telefone           VARCHAR(20),
    email              VARCHAR(100),
    numero_funcionario INT          NOT NULL,
    senha              VARCHAR(50)  NOT NULL,
    PRIMARY KEY (cpf),
    UNIQUE (numero_funcionario)
);

-- Cada linha representa um equipamento do cliente e a sua ordem de serviço.
-- status guarda o nome da constante do enum OrdemServico.Status (ex.: NAO_ABERTA, ABERTA...).
CREATE TABLE IF NOT EXISTS ordens_servico (
    id          INT          NOT NULL AUTO_INCREMENT,
    cpf_cliente VARCHAR(14)  NOT NULL,
    produto     VARCHAR(100) NOT NULL,
    marca       VARCHAR(100),
    modelo      VARCHAR(100),
    servico     VARCHAR(100),
    defeito     VARCHAR(255),
    status      VARCHAR(30)  NOT NULL DEFAULT 'NAO_ABERTA',
    PRIMARY KEY (id),
    FOREIGN KEY (cpf_cliente) REFERENCES clientes (cpf) ON DELETE CASCADE
);
