-- Pedidos de novos termos feitos pelos visitantes. Só acrescenta: compatível com a versão anterior.
CREATE TABLE IF NOT EXISTS solicitacao_termo (
    id            BIGSERIAL PRIMARY KEY,
    termo         VARCHAR(120) NOT NULL,
    comentario    VARCHAR(500),
    status        VARCHAR(20)  NOT NULL DEFAULT 'PENDENTE'
                  CHECK (status IN ('PENDENTE', 'ADICIONADO', 'DESCARTADO')),
    quantidade    INTEGER      NOT NULL DEFAULT 1 CHECK (quantidade >= 1),
    criado_em     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    atualizado_em TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_solicitacao_termo_criado_em ON solicitacao_termo (criado_em DESC);
CREATE INDEX IF NOT EXISTS idx_solicitacao_termo_pendente ON solicitacao_termo (lower(termo)) WHERE status = 'PENDENTE';
