-- Imagens e descrições editáveis pelo painel. Só acrescenta: compatível com a versão anterior do backend.
ALTER TABLE area_direito ADD COLUMN IF NOT EXISTS descricao VARCHAR(200);
ALTER TABLE area_direito ADD COLUMN IF NOT EXISTS imagem_url VARCHAR(500);

CREATE TABLE IF NOT EXISTS configuracao_site (
    chave VARCHAR(50) PRIMARY KEY,
    valor VARCHAR(500)
);

-- Supabase: a Data API não acessa a tabela (o site lê pelo backend). Ignorado fora do Supabase.
ALTER TABLE configuracao_site ENABLE ROW LEVEL SECURITY;
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'anon') THEN
        EXECUTE 'REVOKE ALL ON configuracao_site FROM anon, authenticated';
    END IF;
END $$;
