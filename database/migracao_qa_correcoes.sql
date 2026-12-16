-- Migração: aplica as restrições de integridade das correções de QA em um banco que JÁ existe.
-- Execute este script UMA VEZ no MySQL (Workbench, DBeaver ou linha de comando).
-- Atenção:
--   - A constraint CHECK exige MySQL 8.0.16 ou superior.
--   - O ALTER TABLE falhará se já existir algum funcionário com numero_funcionario <= 0.
-- (Bancos novos criados pelo schema.sql já possuem essas restrições e não precisam deste script.)

USE assistencia_tecnica;

ALTER TABLE funcionarios
    ADD CONSTRAINT chk_numero_funcionario_positivo CHECK (numero_funcionario > 0);

DROP TRIGGER IF EXISTS trg_clientes_cpf_unico;
DROP TRIGGER IF EXISTS trg_funcionarios_cpf_unico;

DELIMITER $$

CREATE TRIGGER trg_clientes_cpf_unico
BEFORE INSERT ON clientes
FOR EACH ROW
BEGIN
    IF EXISTS (
        SELECT 1 FROM funcionarios
        WHERE REPLACE(REPLACE(cpf, '.', ''), '-', '') = REPLACE(REPLACE(NEW.cpf, '.', ''), '-', '')
    ) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'CPF já cadastrado como funcionário.';
    END IF;
END$$

CREATE TRIGGER trg_funcionarios_cpf_unico
BEFORE INSERT ON funcionarios
FOR EACH ROW
BEGIN
    IF EXISTS (
        SELECT 1 FROM clientes
        WHERE REPLACE(REPLACE(cpf, '.', ''), '-', '') = REPLACE(REPLACE(NEW.cpf, '.', ''), '-', '')
    ) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'CPF já cadastrado como cliente.';
    END IF;
END$$

DELIMITER ;
