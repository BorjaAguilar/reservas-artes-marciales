ALTER TABLE reservas.clase_programada
    ALTER COLUMN id RESTART WITH 101;

INSERT INTO reservas.clase_programada
    (disciplina_id, fecha, hora_inicio)
VALUES
    (1, DATE '2026-11-23', TIME '18:00:00'),
    (2, DATE '2026-11-23', TIME '18:00:00'),
    (3, DATE '2026-11-23', TIME '19:30:00');