-- ============================================================
-- JuegaYa · Reservas multiples, pagos y boletas
-- Ejecutar UNA vez sobre la base juega_ya (MySQL 8, puerto 3309).
-- ============================================================

-- 1. Nuevo estado "Aceptada": el encargado acepto la solicitud y el
--    jugador aun debe pagar. "Pagada" queda para cuando se realiza el pago.
ALTER TABLE reserva
  MODIFY COLUMN estado ENUM(
    'Pendiente de pago',
    'Aceptada',
    'Pagada',
    'Cancelada',
    'Vencida'
  ) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Pendiente de pago';

-- 2. Una solicitud puede abarcar varios bloques de horas no consecutivos.
--    Todos los bloques comparten el mismo id_grupo.
ALTER TABLE reserva
  ADD COLUMN id_grupo VARCHAR(40) NULL AFTER id_reserva,
  ADD COLUMN metodo_pago VARCHAR(120) NULL AFTER id_grupo,
  ADD INDEX idx_reserva_grupo (id_grupo);

-- Las reservas que ya existian forman un grupo de un solo bloque.
UPDATE reserva
   SET id_grupo = CONCAT('R', id_reserva)
 WHERE id_grupo IS NULL;

-- 3. Boleta emitida al realizar el pago. Los importes se guardan con el
--    IGV incluido en el precio de la cancha.
CREATE TABLE IF NOT EXISTS boleta (
  id_boleta      INT NOT NULL AUTO_INCREMENT,
  id_grupo       VARCHAR(40) NOT NULL,
  numero         VARCHAR(20) NOT NULL,
  id_jugador     INT NOT NULL,
  id_cancha      INT NOT NULL,
  fecha_emision  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  fecha_reserva  DATE NOT NULL,
  horas          DECIMAL(6,2) NOT NULL,
  subtotal       DECIMAL(10,2) NOT NULL,
  igv            DECIMAL(10,2) NOT NULL,
  total          DECIMAL(10,2) NOT NULL,
  metodo_pago    VARCHAR(120) NOT NULL,
  detalle        VARCHAR(400) NOT NULL,
  PRIMARY KEY (id_boleta),
  UNIQUE KEY uk_boleta_grupo (id_grupo),
  UNIQUE KEY uk_boleta_numero (numero),
  CONSTRAINT fk_boleta_jugador FOREIGN KEY (id_jugador)
    REFERENCES jugador (id_jugador),
  CONSTRAINT fk_boleta_cancha FOREIGN KEY (id_cancha)
    REFERENCES cancha (id_cancha)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
