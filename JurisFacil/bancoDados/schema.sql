CREATE TABLE area_direito (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE,
    descricao VARCHAR(200),
    imagem_url VARCHAR(500)
);

CREATE TABLE categoria (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE termo (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    definicao_tecnica TEXT NOT NULL,
    -- Opcional: o cadastro pelo painel ainda não envia a explicação simples.
    explicacaoClara TEXT,
    area_direito_id INTEGER NOT NULL REFERENCES area_direito(id),
    fonte VARCHAR(255),
    -- Termos inativos não aparecem no site público.
    ativo BOOLEAN NOT NULL DEFAULT true
);

CREATE TABLE exemplo (
    id SERIAL PRIMARY KEY,
    texto TEXT NOT NULL,
    termo_id INTEGER NOT NULL REFERENCES termo(id) ON DELETE CASCADE
);

CREATE TABLE administrador (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    -- O master não pode ser removido e é o único que redefine senhas e remove usuários.
    master BOOLEAN NOT NULL DEFAULT false,
    -- Senha provisória: o próximo login só permite trocar a senha.
    trocar_senha BOOLEAN NOT NULL DEFAULT false,
    -- Tokens emitidos antes deste instante deixam de valer.
    senha_alterada_em TIMESTAMPTZ
);

-- Ajustes visuais do site editáveis pelo painel (ex.: hero_imagem_url).
CREATE TABLE configuracao_site (
    chave VARCHAR(50) PRIMARY KEY,
    valor VARCHAR(500)
);

-- O login busca o e-mail sem diferenciar maiúsculas de minúsculas.
CREATE UNIQUE INDEX ux_administrador_email_lower ON administrador (LOWER(email));
CREATE INDEX ix_termo_area_direito ON termo (area_direito_id);
CREATE TABLE IF NOT EXISTS termo_categoria (
    termo_id INTEGER PRIMARY KEY REFERENCES termo(id) ON DELETE CASCADE,
    categoria_id INTEGER NOT NULL REFERENCES categoria(id)
);
CREATE INDEX IF NOT EXISTS ix_termo_categoria_vinculo ON termo_categoria (categoria_id);
CREATE INDEX ix_termo_ativo ON termo (ativo);
CREATE INDEX ix_exemplo_termo ON exemplo (termo_id);

-- Pedidos de novos termos feitos pelos visitantes.
CREATE TABLE solicitacao_termo (
    id            BIGSERIAL PRIMARY KEY,
    termo         VARCHAR(120) NOT NULL,
    comentario    VARCHAR(500),
    status        VARCHAR(20)  NOT NULL DEFAULT 'PENDENTE'
                  CHECK (status IN ('PENDENTE', 'ADICIONADO', 'DESCARTADO')),
    quantidade    INTEGER      NOT NULL DEFAULT 1 CHECK (quantidade >= 1),
    criado_em     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    atualizado_em TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_solicitacao_termo_criado_em ON solicitacao_termo (criado_em DESC);
CREATE INDEX idx_solicitacao_termo_pendente ON solicitacao_termo (lower(termo)) WHERE status = 'PENDENTE';
