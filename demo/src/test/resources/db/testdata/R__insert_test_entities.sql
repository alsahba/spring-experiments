INSERT INTO test_entities (id, name)
VALUES (-101, 'Test migration entity')
ON CONFLICT (id) DO UPDATE
SET name = EXCLUDED.name;
