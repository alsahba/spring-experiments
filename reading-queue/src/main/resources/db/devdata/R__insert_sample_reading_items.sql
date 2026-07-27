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
VALUES
    (
        -1,
        'Domain-Driven Design',
        'https://www.domainlanguage.com/ddd/',
        'READING',
        'HIGH',
        'Continue with the strategic design chapters',
        '2026-07-27T08:00:00Z',
        NULL,
        0
    ),
    (
        -2,
        'Spring Boot Reference',
        'https://docs.spring.io/spring-boot/reference/',
        'BACKLOG',
        'MEDIUM',
        'Review production-ready features',
        '2026-07-27T09:00:00Z',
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
