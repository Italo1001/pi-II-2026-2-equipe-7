-- Usuários do painel: admin master, troca obrigatória de senha e encerramento de sessões antigas.
-- Só acrescenta: compatível com a versão anterior do backend.
ALTER TABLE administrador ADD COLUMN IF NOT EXISTS master BOOLEAN NOT NULL DEFAULT false;
ALTER TABLE administrador ADD COLUMN IF NOT EXISTS trocar_senha BOOLEAN NOT NULL DEFAULT false;
ALTER TABLE administrador ADD COLUMN IF NOT EXISTS senha_alterada_em TIMESTAMPTZ;

-- O administrador mais antigo vira o master, se ainda não houver um.
UPDATE administrador SET master = true
WHERE id = (SELECT MIN(id) FROM administrador)
  AND NOT EXISTS (SELECT 1 FROM administrador WHERE master);
