-- Aplicar no Supabase depois de migracoes/005_pedidos_de_termos.sql.
-- Mesma proteção de 001_bloquear_data_api.sql: a Data API não enxerga os pedidos.
ALTER TABLE solicitacao_termo ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON solicitacao_termo FROM anon, authenticated;
REVOKE ALL ON ALL SEQUENCES IN SCHEMA public FROM anon, authenticated;
