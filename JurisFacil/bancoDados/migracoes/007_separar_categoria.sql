BEGIN;
LOCK TABLE termo IN ACCESS EXCLUSIVE MODE;
CREATE TABLE IF NOT EXISTS termo_categoria (
    termo_id INTEGER PRIMARY KEY REFERENCES termo(id) ON DELETE CASCADE,
    categoria_id INTEGER NOT NULL REFERENCES categoria(id)
);
CREATE INDEX IF NOT EXISTS ix_termo_categoria_vinculo ON termo_categoria (categoria_id);
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = current_schema()
               AND table_name = 'termo' AND column_name = 'categoria_id') THEN
        INSERT INTO termo_categoria (termo_id, categoria_id)
            SELECT id, categoria_id FROM termo WHERE categoria_id IS NOT NULL;
        ALTER TABLE termo DROP COLUMN categoria_id;
    END IF;
END $$;
COMMIT;
