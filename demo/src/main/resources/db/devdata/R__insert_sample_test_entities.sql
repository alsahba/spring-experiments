INSERT INTO test_entities (id, name)
VALUES
    (-1, 'First'),
    (-2, 'Second')
ON CONFLICT (id) DO UPDATE
SET name = EXCLUDED.name;
