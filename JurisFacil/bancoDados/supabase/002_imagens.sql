-- Aplicar no Supabase DEPOIS de schema.sql, seed.sql e supabase/001_bloquear_data_api.sql
-- (instalação nova). Bancos antigos recebem o mesmo pela migracoes/003_imagens_e_areas.sql.

-- A Data API (chave anon, pública) não pode ler nem trocar as imagens configuradas do site.
ALTER TABLE configuracao_site ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON configuracao_site FROM anon, authenticated;

-- Bucket das imagens: público só para leitura; quem grava é o backend, com a chave service role.
INSERT INTO storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
VALUES ('jurisfacil-imagens', 'jurisfacil-imagens', true, 5242880, ARRAY['image/jpeg', 'image/png', 'image/webp'])
ON CONFLICT (id) DO NOTHING;
