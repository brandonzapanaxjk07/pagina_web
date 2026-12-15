-- =====================================================
-- Historial de accesos para el panel personal del jugador.
-- Ejecutar una sola vez sobre la base de datos juega_ya.
-- =====================================================
USE juega_ya;

CREATE TABLE IF NOT EXISTS acceso_jugador (
  id_acceso INT NOT NULL AUTO_INCREMENT,
  id_jugador INT NOT NULL,
  fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id_acceso),
  KEY idx_acceso_jugador (id_jugador, fecha),
  CONSTRAINT fk_acceso_jugador FOREIGN KEY (id_jugador)
    REFERENCES jugador (id_jugador) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Cada cuenta existente recibe un acceso inicial con su fecha de alta.
INSERT INTO acceso_jugador (id_jugador, fecha)
SELECT j.id_jugador, COALESCE(j.fecha_alta, NOW())
FROM jugador j
WHERE NOT EXISTS (
  SELECT 1 FROM acceso_jugador a WHERE a.id_jugador = j.id_jugador
);
