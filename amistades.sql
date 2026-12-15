-- Sistema de amigos de JuegaYa.
-- Ejecutar una sola vez sobre la base existente:
--   mysql -h 127.0.0.1 -P 3309 -u juega_app -p juega_ya < amistades.sql

USE juega_ya;

CREATE TABLE IF NOT EXISTS amistad (
    id_amistad      INT AUTO_INCREMENT PRIMARY KEY,
    id_solicitante  INT NOT NULL,
    id_receptor     INT NOT NULL,
    estado          ENUM('Pendiente','Aceptada','Rechazada')
                    NOT NULL DEFAULT 'Pendiente',
    fecha_solicitud DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_respuesta DATETIME NULL,
    CONSTRAINT fk_amistad_solicitante
        FOREIGN KEY (id_solicitante) REFERENCES jugador (id_jugador)
        ON DELETE CASCADE,
    CONSTRAINT fk_amistad_receptor
        FOREIGN KEY (id_receptor) REFERENCES jugador (id_jugador)
        ON DELETE CASCADE,
    CONSTRAINT uq_amistad_direccion UNIQUE (id_solicitante, id_receptor),
    CONSTRAINT chk_amistad_distintos CHECK (id_solicitante <> id_receptor)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
