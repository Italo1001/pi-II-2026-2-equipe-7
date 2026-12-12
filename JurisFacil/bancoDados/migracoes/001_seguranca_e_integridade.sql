-- Aplicar UMA vez em bancos já existentes (produção no Supabase e volumes locais antigos).
-- Bancos novos criados pelo docker-compose já nascem com este formato (schema.sql).
-- O script pode ser executado de novo sem efeito colateral.

BEGIN;

-- 1. Remove as contas do seed antigo que ainda usam a senha pública "senha123".
--    Só apaga quem continua com exatamente o hash publicado no repositório; contas cuja
--    senha já foi trocada ficam intactas. Se todas forem apagadas, defina ADMIN_EMAIL e
--    ADMIN_PASSWORD no backend antes de reiniciá-lo: ele cria um administrador novo.
DELETE FROM administrador WHERE senha IN (
    '$2a$10$LhXN5b76QQqQKaoIzIn/duwf0Xo5PycfRcEkKxRQW5YWGRLv0vZd2',
    '$2a$10$9r0DpzwacfvUubUzkKd8POORjO2KAgA4Ebqiv.9/meo7Lgzt2DNA.',
    '$2a$10$2FlZusjt.S8J9bHWa4pRrumQdymYGWEjghG13utcqc6CWtsYcgBCC',
    '$2a$10$r9G/zSPUj1.oYX/x.nnkxOEcrfBEpJhmHug3.18bE9mgsEP4L2Gb.',
    '$2a$10$ycSxm0jWqVyZa8CqNEotr.SrGAM6.6dTTLpBHrEjUc4P1RFReuTgS',
    '$2a$10$sxGCunbzyd2ieluqRXv34uW8hRK3XG6XpHSi7SXQ47bND.B6LmKX2',
    '$2a$10$uRqPkrmUOiavZkcTgzpbguI7b86EopGpRh1pJQCIipPSUL.YGgW/q',
    '$2a$10$YCcmi7QfwCNbBTiWKrtmke980nlcfSB94rs2xvWwOGhjBL/ZSFgOS',
    '$2a$10$sM0gDKT8g3VqFHpN.ZvTz.9TghoU1j9qqM9Vgqz0qm..O1tgjJ3Ty',
    '$2a$10$IjMP22yXDMLXzoyjxoZ69OLIUHIE8eitdQNWz64OtUomCb1ZYkyp2'
);

-- 2. O cadastro pelo painel não envia a explicação simples: sem isto todo INSERT falha.
ALTER TABLE termo ALTER COLUMN explicacaoclara DROP NOT NULL;

-- 3. Excluir um termo remove os exemplos dele. Recria a FK seja qual for o nome dela.
DO $$
DECLARE fk record;
BEGIN
    FOR fk IN
        SELECT conname FROM pg_constraint
        WHERE conrelid = 'exemplo'::regclass AND contype = 'f'
          AND confrelid = 'termo'::regclass
    LOOP
        EXECUTE format('ALTER TABLE exemplo DROP CONSTRAINT %I', fk.conname);
    END LOOP;
END $$;
ALTER TABLE exemplo
    ADD CONSTRAINT exemplo_termo_id_fkey
    FOREIGN KEY (termo_id) REFERENCES termo(id) ON DELETE CASCADE;

-- 4. Mesmas restrições e índices do schema.sql.
--    Se um UNIQUE falhar, há nomes repetidos: corrija os dados e rode de novo.
CREATE UNIQUE INDEX IF NOT EXISTS area_direito_nome_key ON area_direito (nome);
CREATE UNIQUE INDEX IF NOT EXISTS categoria_nome_key ON categoria (nome);
CREATE UNIQUE INDEX IF NOT EXISTS ux_administrador_email_lower ON administrador (LOWER(email));
CREATE INDEX IF NOT EXISTS ix_termo_area_direito ON termo (area_direito_id);
CREATE INDEX IF NOT EXISTS ix_termo_categoria ON termo (categoria_id);
CREATE INDEX IF NOT EXISTS ix_exemplo_termo ON exemplo (termo_id);

-- 5. Tabela vazia "termos" criada por engano pelo antigo ddl-auto=update (só se estiver vazia).
DO $$
BEGIN
    IF to_regclass('public.termos') IS NOT NULL THEN
        IF NOT EXISTS (SELECT 1 FROM termos) THEN
            EXECUTE 'DROP TABLE termos';
        END IF;
    END IF;
END $$;

COMMIT;
