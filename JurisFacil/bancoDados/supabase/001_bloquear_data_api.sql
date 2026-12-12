-- Aplicar no Supabase DEPOIS de schema.sql e seed.sql.
--
-- O Supabase publica as tabelas do schema "public" na Data API (PostgREST). A chave "anon"
-- é pública por natureza; sem isto, qualquer pessoa com ela poderia ler os hashes de senha
-- da tabela administrador ou alterar termos sem passar pelo backend.
--
-- O JurisFácil não usa a Data API: o site fala só com o backend Spring Boot, que conecta
-- como o dono das tabelas (postgres) e por isso não é afetado pelo RLS.

ALTER TABLE area_direito  ENABLE ROW LEVEL SECURITY;
ALTER TABLE categoria     ENABLE ROW LEVEL SECURITY;
ALTER TABLE termo         ENABLE ROW LEVEL SECURITY;
ALTER TABLE exemplo       ENABLE ROW LEVEL SECURITY;
ALTER TABLE administrador ENABLE ROW LEVEL SECURITY;

-- Sem políticas: os papéis da Data API não enxergam nenhuma linha.
-- Além disso, retira as permissões que o Supabase concede por padrão a esses papéis.
REVOKE ALL ON area_direito, categoria, termo, exemplo, administrador FROM anon, authenticated;
REVOKE ALL ON ALL SEQUENCES IN SCHEMA public FROM anon, authenticated;
