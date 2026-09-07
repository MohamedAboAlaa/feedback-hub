INSERT INTO users (
    public_id,
    email,
    password,
    full_name,
    role,
    points,
    created_at,
    created_by
) VALUES (
    UUID(),
    'feedbackhubadmin@gmail.com',
    '$2a$10$LH0Uf5HDiwwDZI3CUUuuhuOuHdI7GaYkBAK3d5XCfRA4komLm4wWS',
    'Mohamed Alaa',
    'ADMIN',
    0,
    NOW(),
    'SYSTEM'
);