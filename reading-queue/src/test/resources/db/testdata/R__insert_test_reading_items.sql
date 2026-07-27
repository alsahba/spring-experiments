INSERT INTO reading_items (
    id,
    title,
    url,
    status,
    priority,
    notes,
    created_at,
    completed_at,
    version
)
VALUES (
    -101,
    'Test migration reading item',
    'https://example.com/test-migration',
    'BACKLOG',
    'LOW',
    'Inserted only for integration tests',
    '2026-07-27T10:00:00Z',
    NULL,
    0
)
ON CONFLICT (id) DO UPDATE
SET
    title = EXCLUDED.title,
    url = EXCLUDED.url,
    status = EXCLUDED.status,
    priority = EXCLUDED.priority,
    notes = EXCLUDED.notes,
    created_at = EXCLUDED.created_at,
    completed_at = EXCLUDED.completed_at;
