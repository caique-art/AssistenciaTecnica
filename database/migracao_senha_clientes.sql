-- Migração: adiciona senha aos clientes em um banco que JÁ existe.
-- Execute este script UMA VEZ no MySQL (Workbench, DBeaver ou linha de comando).
-- Os clientes já cadastrados ficam com a senha inicial igual ao próprio CPF.
-- (Bancos novos criados pelo schema.sql já possuem a coluna e não precisam deste script.)

USE assistencia_tecnica;

-- 1. Cria a coluna (temporariamente aceitando vazio)
ALTER TABLE clientes ADD COLUMN senha VARCHAR(50) NULL;

-- 2. Define a senha inicial dos clientes existentes como o próprio CPF
--    (o "safe update" do Workbench bloqueia UPDATE sem chave, por isso é desativado aqui)
SET SQL_SAFE_UPDATES = 0;
UPDATE clientes SET senha = cpf WHERE senha IS NULL OR senha = '';
SET SQL_SAFE_UPDATES = 1;

-- 3. Torna a senha obrigatória
ALTER TABLE clientes MODIFY senha VARCHAR(50) NOT NULL;
