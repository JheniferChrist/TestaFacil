/* =====================================================================
   PROJETO INTEGRADOR - TestaFácil (gestão de casos de teste e bugs)
   Aluna: Jhenifer Christ Souza
   Script 1 de 2: cria o banco, o usuário da aplicação, as tabelas e a view.

   Como usar no MySQL Workbench (conectado como root):
     File > Open SQL Script > 01_criar_banco.sql > Execute (raio)
     Depois execute o 02_dados_iniciais.sql.
   ATENÇÃO: o script apaga e recria o banco db_testafacil (volta ao estado inicial).
   ===================================================================== */

DROP DATABASE IF EXISTS db_testafacil;
CREATE DATABASE db_testafacil
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_testafacil;

-- Usuário usado pela aplicação (ConexaoBD.java): só lê e grava dados, não altera estrutura (RNF003)
CREATE USER IF NOT EXISTS 'testafacil'@'localhost' IDENTIFIED BY 'testafacil123';
GRANT SELECT, INSERT, UPDATE, DELETE ON db_testafacil.* TO 'testafacil'@'localhost';
FLUSH PRIVILEGES;

-- Pessoas que acessam o sistema (RF001, RF002)
CREATE TABLE usuario (
    id         INT          NOT NULL AUTO_INCREMENT,
    nome       VARCHAR(80)  NOT NULL,
    email      VARCHAR(100) NOT NULL,
    senha_hash CHAR(64)     NOT NULL,                          -- SHA-256 em hexadecimal
    perfil     ENUM('ADMINISTRADOR','ANALISTA_QA','DESENVOLVEDOR') NOT NULL,
    ativo      BOOLEAN      NOT NULL DEFAULT TRUE,             -- RN08: inativa em vez de excluir
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuario_email (email)                        -- RN09: e-mail único
);

-- Sistemas que estão sendo testados (RF003, RF004)
CREATE TABLE projeto (
    id        INT          NOT NULL AUTO_INCREMENT,
    nome      VARCHAR(60)  NOT NULL,
    descricao VARCHAR(255),
    ativo     BOOLEAN      NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    UNIQUE KEY uk_projeto_nome (nome)
);

-- Casos de teste (RF005, RF006)
CREATE TABLE caso_teste (
    id                 INT          NOT NULL AUTO_INCREMENT,
    codigo             VARCHAR(10)  NOT NULL,                  -- RN01: CT-001, CT-002... por projeto
    titulo             VARCHAR(120) NOT NULL,
    pre_condicao       TEXT,
    passos             TEXT         NOT NULL,                  -- um passo por linha
    resultado_esperado TEXT         NOT NULL,
    prioridade         ENUM('BAIXA','MEDIA','ALTA') NOT NULL DEFAULT 'MEDIA',
    projeto_id         INT          NOT NULL,
    autor_id           INT          NOT NULL,
    ativo              BOOLEAN      NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    UNIQUE KEY uk_caso_codigo (projeto_id, codigo),
    CONSTRAINT fk_caso_projeto FOREIGN KEY (projeto_id) REFERENCES projeto (id),
    CONSTRAINT fk_caso_autor   FOREIGN KEY (autor_id)   REFERENCES usuario (id)
);

-- Cada vez que um caso é executado (RF007, RF008)
CREATE TABLE execucao (
    id            INT      NOT NULL AUTO_INCREMENT,
    caso_teste_id INT      NOT NULL,
    testador_id   INT      NOT NULL,
    resultado     ENUM('PASSOU','FALHOU','BLOQUEADO') NOT NULL,
    observacao    TEXT,                                        -- RN02: obrigatória se falhou/bloqueou
    data_hora     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    bug_id        INT      NULL,                               -- bug aberto, ligado, fechado ou reaberto por esta execução
    PRIMARY KEY (id),
    KEY ix_execucao_caso_data (caso_teste_id, data_hora),
    CONSTRAINT fk_exec_caso     FOREIGN KEY (caso_teste_id) REFERENCES caso_teste (id),
    CONSTRAINT fk_exec_testador FOREIGN KEY (testador_id)   REFERENCES usuario (id)
);

-- Defeitos encontrados (RF009, RF010)
CREATE TABLE bug (
    id             INT          NOT NULL AUTO_INCREMENT,
    titulo         VARCHAR(200) NOT NULL,
    descricao      TEXT,                                       -- "Esperado: ...\nObtido: ..."
    prioridade     ENUM('BAIXA','MEDIA','ALTA') NOT NULL,
    status         ENUM('ABERTO','EM_CORRECAO','RESOLVIDO','FECHADO') NOT NULL DEFAULT 'ABERTO',
    data_registro  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    projeto_id     INT          NOT NULL,
    execucao_id    INT          NULL,                          -- execução que falhou e abriu o bug (RN03)
    relator_id     INT          NOT NULL,                      -- QA que encontrou
    responsavel_id INT          NULL,                          -- desenvolvedor que corrige (RN06)
    PRIMARY KEY (id),
    KEY ix_bug_projeto_status (projeto_id, status),
    CONSTRAINT fk_bug_projeto     FOREIGN KEY (projeto_id)     REFERENCES projeto (id),
    CONSTRAINT fk_bug_execucao    FOREIGN KEY (execucao_id)    REFERENCES execucao (id),
    CONSTRAINT fk_bug_relator     FOREIGN KEY (relator_id)     REFERENCES usuario (id),
    CONSTRAINT fk_bug_responsavel FOREIGN KEY (responsavel_id) REFERENCES usuario (id)
);

-- A execução aponta para o bug, e o bug aponta para a execução de origem
ALTER TABLE execucao
  ADD CONSTRAINT fk_exec_bug FOREIGN KEY (bug_id) REFERENCES bug (id);

-- Histórico do bug: cada mudança de status ou de responsável (linha do tempo da tela Bugs)
CREATE TABLE evento_bug (
    id         INT          NOT NULL AUTO_INCREMENT,
    bug_id     INT          NOT NULL,
    titulo     VARCHAR(100) NOT NULL,                          -- "Aberto", "Em Correção", "Responsável: Luana Dev"
    detalhe    VARCHAR(255),                                   -- "reteste falhou", "CT-007 falhou"
    usuario_id INT          NOT NULL,
    data_hora  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY ix_evento_bug (bug_id, data_hora),
    CONSTRAINT fk_evento_bug     FOREIGN KEY (bug_id)     REFERENCES bug (id),
    CONSTRAINT fk_evento_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id)
);

-- Última execução de cada caso de teste (usada no Painel e nas listas: RF006, RF011)
CREATE VIEW vw_ultima_execucao AS
SELECT e.*
  FROM execucao e
 WHERE e.id = (SELECT e2.id
                 FROM execucao e2
                WHERE e2.caso_teste_id = e.caso_teste_id
                ORDER BY e2.data_hora DESC, e2.id DESC
                LIMIT 1);
