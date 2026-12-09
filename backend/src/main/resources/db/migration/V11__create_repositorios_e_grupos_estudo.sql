-- Flyway
-- Version: 11
-- Description: Criação das tabelas para repositórios compartilháveis e grupos de estudo com trilhas
-- Author: Joao Muller

CREATE TABLE repositorios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(180) NOT NULL,
    descricao TEXT,
    slug VARCHAR(120) NOT NULL,
    visibilidade VARCHAR(20) NOT NULL DEFAULT 'PRIVADO',
    token_compartilhamento VARCHAR(64) NULL,
    usuario_id BIGINT NOT NULL,
    criado_em DATETIME NOT NULL,
    CONSTRAINT uq_repositorios_slug UNIQUE (slug),
    CONSTRAINT uq_repositorios_token UNIQUE (token_compartilhamento),
    CONSTRAINT fk_repositorios_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
);

CREATE TABLE repositorio_questoes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    repositorio_id BIGINT NOT NULL,
    questao_id BIGINT NOT NULL,
    adicionado_em DATETIME NOT NULL,
    CONSTRAINT fk_repo_questoes_repo FOREIGN KEY (repositorio_id) REFERENCES repositorios (id) ON DELETE CASCADE,
    CONSTRAINT fk_repo_questoes_questao FOREIGN KEY (questao_id) REFERENCES questoes (id) ON DELETE CASCADE,
    CONSTRAINT uq_repositorio_questao UNIQUE (repositorio_id, questao_id)
);

CREATE TABLE repositorio_trilhas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    repositorio_id BIGINT NOT NULL,
    trilha_id BIGINT NOT NULL,
    adicionado_em DATETIME NOT NULL,
    CONSTRAINT fk_repo_trilhas_repo FOREIGN KEY (repositorio_id) REFERENCES repositorios (id) ON DELETE CASCADE,
    CONSTRAINT fk_repo_trilhas_trilha FOREIGN KEY (trilha_id) REFERENCES trilhas (id) ON DELETE CASCADE,
    CONSTRAINT uq_repositorio_trilha UNIQUE (repositorio_id, trilha_id)
);

CREATE TABLE repositorio_membros (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    repositorio_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    papel VARCHAR(20) NOT NULL DEFAULT 'LEITOR',
    adicionado_em DATETIME NOT NULL,
    CONSTRAINT fk_repo_membros_repo FOREIGN KEY (repositorio_id) REFERENCES repositorios (id) ON DELETE CASCADE,
    CONSTRAINT fk_repo_membros_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE,
    CONSTRAINT uq_repositorio_membro UNIQUE (repositorio_id, usuario_id)
);

CREATE TABLE grupos_estudo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(180) NOT NULL,
    descricao TEXT,
    codigo_convite VARCHAR(24) NOT NULL,
    lider_id BIGINT NOT NULL,
    criado_em DATETIME NOT NULL,
    CONSTRAINT uq_grupos_codigo_convite UNIQUE (codigo_convite),
    CONSTRAINT fk_grupos_lider FOREIGN KEY (lider_id) REFERENCES usuarios (id) ON DELETE CASCADE
);

CREATE TABLE grupo_membros (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    grupo_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    papel VARCHAR(20) NOT NULL DEFAULT 'MEMBRO',
    entrou_em DATETIME NOT NULL,
    CONSTRAINT fk_grupo_membros_grupo FOREIGN KEY (grupo_id) REFERENCES grupos_estudo (id) ON DELETE CASCADE,
    CONSTRAINT fk_grupo_membros_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE,
    CONSTRAINT uq_grupo_membro UNIQUE (grupo_id, usuario_id)
);

CREATE TABLE grupo_trilhas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    grupo_id BIGINT NOT NULL,
    trilha_id BIGINT NOT NULL,
    prazo DATETIME NULL,
    atribuida_em DATETIME NOT NULL,
    CONSTRAINT fk_grupo_trilhas_grupo FOREIGN KEY (grupo_id) REFERENCES grupos_estudo (id) ON DELETE CASCADE,
    CONSTRAINT fk_grupo_trilhas_trilha FOREIGN KEY (trilha_id) REFERENCES trilhas (id) ON DELETE CASCADE,
    CONSTRAINT uq_grupo_trilha UNIQUE (grupo_id, trilha_id)
);

CREATE INDEX idx_repositorios_visibilidade ON repositorios (visibilidade);
CREATE INDEX idx_repositorios_usuario ON repositorios (usuario_id);
CREATE INDEX idx_repo_membros_usuario ON repositorio_membros (usuario_id);
CREATE INDEX idx_grupos_lider ON grupos_estudo (lider_id);
CREATE INDEX idx_grupo_membros_usuario ON grupo_membros (usuario_id);
