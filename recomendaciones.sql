-- Recomendaciones y calificación en estrellas de los jugadores.
-- Ejecutar una vez sobre la base de datos juega_ya.

USE juega_ya;

CREATE TABLE IF NOT EXISTS recomendacion_jugador (
    id_recomendacion INT NOT NULL AUTO_INCREMENT,
    id_jugador INT NOT NULL,
    id_autor INT NOT NULL,
    estrellas TINYINT NOT NULL,
    comentario VARCHAR(280) NOT NULL,
    fecha_alta DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_recomendacion),
    UNIQUE KEY uq_recomendacion_autor (id_jugador, id_autor),
    KEY idx_recomendacion_jugador (id_jugador),
    CONSTRAINT fk_recomendacion_jugador FOREIGN KEY (id_jugador)
        REFERENCES jugador (id_jugador) ON DELETE CASCADE,
    CONSTRAINT fk_recomendacion_autor FOREIGN KEY (id_autor)
        REFERENCES jugador (id_jugador) ON DELETE CASCADE,
    CONSTRAINT chk_recomendacion_estrellas
        CHECK (estrellas BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Recomendaciones de ejemplo entre las cuentas demo (Luis id 1, Rosa id 2).
INSERT IGNORE INTO recomendacion_jugador
    (id_jugador, id_autor, estrellas, comentario)
VALUES
    (2, 1, 5, 'Muy buena jugadora, siempre puntual y con buen nivel.'),
    (1, 2, 4, 'Buen compañero de equipo, juega limpio y motiva al grupo.');
