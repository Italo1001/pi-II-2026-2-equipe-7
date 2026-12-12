-- Termos desativados somem do site público, mas continuam no painel administrativo.
-- Só acrescenta: a versão anterior do backend continua funcionando com esta coluna.
ALTER TABLE termo ADD COLUMN IF NOT EXISTS ativo BOOLEAN NOT NULL DEFAULT true;
CREATE INDEX IF NOT EXISTS ix_termo_ativo ON termo (ativo);
