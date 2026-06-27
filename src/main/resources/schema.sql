CREATE TABLE IF NOT EXISTS franja_horaria (
    id          UUID         NOT NULL DEFAULT RANDOM_UUID(),
    fecha       DATE         NOT NULL,
    hora_inicio TIME         NOT NULL,
    hora_fin    TIME         NOT NULL,
    estado      VARCHAR(20)  NOT NULL DEFAULT 'DISPONIBLE',
    CONSTRAINT pk_franja_horaria         PRIMARY KEY (id),
    CONSTRAINT chk_hora_fin_after_inicio CHECK (hora_fin > hora_inicio),
    CONSTRAINT chk_estado                CHECK (estado IN ('DISPONIBLE', 'OCUPADA'))
);

CREATE INDEX IF NOT EXISTS idx_franja_horaria_fecha ON franja_horaria (fecha);
