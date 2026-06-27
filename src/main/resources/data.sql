-- Seed data: 10 franjas for the next 5 days (2 per day).
-- Uses DATEADD so dates stay relative on every startup (never stale).
-- MERGE INTO ensures idempotence if the script is ever re-run.

MERGE INTO franja_horaria (id, fecha, hora_inicio, hora_fin, estado) KEY (id) VALUES
    ('aaaaaaaa-0001-0001-0001-aaaaaaaaaaaa', DATEADD('DAY', 1, CURRENT_DATE), '09:00', '09:30', 'DISPONIBLE'),
    ('aaaaaaaa-0001-0002-0001-aaaaaaaaaaaa', DATEADD('DAY', 1, CURRENT_DATE), '09:30', '10:00', 'OCUPADA'),
    ('aaaaaaaa-0002-0001-0001-aaaaaaaaaaaa', DATEADD('DAY', 2, CURRENT_DATE), '09:00', '09:30', 'DISPONIBLE'),
    ('aaaaaaaa-0002-0002-0001-aaaaaaaaaaaa', DATEADD('DAY', 2, CURRENT_DATE), '10:00', '10:30', 'OCUPADA'),
    ('aaaaaaaa-0003-0001-0001-aaaaaaaaaaaa', DATEADD('DAY', 3, CURRENT_DATE), '09:00', '09:30', 'DISPONIBLE'),
    ('aaaaaaaa-0003-0002-0001-aaaaaaaaaaaa', DATEADD('DAY', 3, CURRENT_DATE), '10:00', '10:30', 'OCUPADA'),
    ('aaaaaaaa-0004-0001-0001-aaaaaaaaaaaa', DATEADD('DAY', 4, CURRENT_DATE), '09:00', '09:30', 'DISPONIBLE'),
    ('aaaaaaaa-0004-0002-0001-aaaaaaaaaaaa', DATEADD('DAY', 4, CURRENT_DATE), '10:00', '10:30', 'OCUPADA'),
    ('aaaaaaaa-0005-0001-0001-aaaaaaaaaaaa', DATEADD('DAY', 5, CURRENT_DATE), '09:00', '09:30', 'DISPONIBLE'),
    ('aaaaaaaa-0005-0002-0001-aaaaaaaaaaaa', DATEADD('DAY', 5, CURRENT_DATE), '10:00', '10:30', 'OCUPADA');
