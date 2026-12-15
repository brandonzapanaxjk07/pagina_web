-- Encargados de cancha: propietario y datos de ubicacion.
-- Ejecutar una vez sobre la base de datos juega_ya.

USE juega_ya;

ALTER TABLE cancha
    ADD COLUMN id_encargado INT NULL AFTER id_cancha,
    ADD COLUMN referencias VARCHAR(200) NULL AFTER direccion,
    ADD COLUMN detalles VARCHAR(255) NULL AFTER referencias;

ALTER TABLE cancha
    ADD CONSTRAINT fk_cancha_encargado FOREIGN KEY (id_encargado)
        REFERENCES jugador (id_jugador) ON DELETE SET NULL;

CREATE INDEX idx_cancha_encargado ON cancha (id_encargado);

-- Las canchas que ya existian quedan a cargo del administrador actual.
UPDATE cancha SET id_encargado = 10 WHERE id_encargado IS NULL;
