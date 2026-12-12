-- O painel passou a usar só as áreas do Direito: a categoria do termo vira opcional.
-- Os termos que já têm categoria continuam com ela. Compatível com a versão anterior do backend.
ALTER TABLE termo ALTER COLUMN categoria_id DROP NOT NULL;
