DROP DATABASE IF EXISTS controle_estoque;
CREATE DATABASE controle_estoque
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE controle_estoque;

CREATE TABLE usuarios (
    id_usuario  BIGINT       NOT NULL AUTO_INCREMENT,
    nome        VARCHAR(100) NOT NULL,
    login       VARCHAR(50)  NOT NULL,
    senha       VARCHAR(100) NOT NULL,
    CONSTRAINT pk_usuarios PRIMARY KEY (id_usuario),
    CONSTRAINT uk_usuarios_login UNIQUE (login)
) ENGINE=InnoDB;

CREATE TABLE categorias (
    id_categoria BIGINT       NOT NULL AUTO_INCREMENT,
    nome         VARCHAR(100) NOT NULL,
    descricao    VARCHAR(255) NULL,
    CONSTRAINT pk_categorias PRIMARY KEY (id_categoria)
) ENGINE=InnoDB;

CREATE TABLE produtos (
    id_produto   BIGINT        NOT NULL AUTO_INCREMENT,
    nome         VARCHAR(150)  NOT NULL,
    quantidade   INT           NOT NULL DEFAULT 0,
    preco        DECIMAL(10,2) NOT NULL,
    id_categoria BIGINT        NOT NULL,
    id_usuario   BIGINT        NOT NULL,
    CONSTRAINT pk_produtos PRIMARY KEY (id_produto),
    CONSTRAINT fk_produtos_categoria FOREIGN KEY (id_categoria)
        REFERENCES categorias (id_categoria) ON DELETE RESTRICT,
    CONSTRAINT fk_produtos_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuarios (id_usuario) ON DELETE RESTRICT,
    CONSTRAINT ck_produtos_quantidade CHECK (quantidade >= 0),
    CONSTRAINT ck_produtos_preco CHECK (preco > 0)
) ENGINE=InnoDB;

CREATE INDEX idx_produtos_nome ON produtos (nome);

CREATE TABLE movimentacoes (
    id_movimentacao BIGINT   NOT NULL AUTO_INCREMENT,
    tipo            ENUM('ENTRADA','SAIDA') NOT NULL,
    quantidade      INT      NOT NULL,
    data_hora       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_produto      BIGINT   NOT NULL,
    id_usuario      BIGINT   NOT NULL,
    CONSTRAINT pk_movimentacoes PRIMARY KEY (id_movimentacao),
    CONSTRAINT fk_movimentacoes_produto FOREIGN KEY (id_produto)
        REFERENCES produtos (id_produto) ON DELETE RESTRICT,
    CONSTRAINT fk_movimentacoes_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuarios (id_usuario) ON DELETE RESTRICT,
    CONSTRAINT ck_movimentacoes_quantidade CHECK (quantidade > 0)
) ENGINE=InnoDB;

CREATE INDEX idx_movimentacoes_data ON movimentacoes (data_hora);

INSERT INTO categorias (nome, descricao) VALUES
    ('Eletrônicos', 'Computadores, periféricos e acessórios'),
    ('Papelaria',   'Material de escritório'),
    ('Limpeza',     'Produtos de limpeza e higiene');