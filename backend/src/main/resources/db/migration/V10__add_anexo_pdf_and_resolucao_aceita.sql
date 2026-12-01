-- Flyway
-- Version: 10.0
-- Description: Adiciona anexo PDF genérico e referência de resolução aceita na tabela de questões
-- Author: João Müller

ALTER TABLE questoes
    ADD COLUMN anexo_pdf_url VARCHAR(500) NULL AFTER imagem_url,
    ADD COLUMN resolucao_aceita_id BIGINT NULL AFTER solucionada;

ALTER TABLE questoes
    ADD CONSTRAINT fk_questoes_resolucao_aceita
        FOREIGN KEY (resolucao_aceita_id) REFERENCES resolucoes (id)
        ON DELETE SET NULL;
