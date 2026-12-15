-- =====================================================================
-- JuegaYa · Separación real de roles y solicitudes de postergación
-- Ejecutar una sola vez sobre la base juega_ya.
-- =====================================================================

-- 1) El rol ADMIN pasa a llamarse ENCARGADO y se agrega ADMINISTRADOR.
ALTER TABLE jugador
    MODIFY COLUMN rol ENUM('ADMIN', 'ADMINISTRADOR', 'ENCARGADO', 'JUGADOR')
    NOT NULL DEFAULT 'JUGADOR';

UPDATE jugador SET rol = 'ENCARGADO' WHERE rol = 'ADMIN';

ALTER TABLE jugador
    MODIFY COLUMN rol ENUM('ADMINISTRADOR', 'ENCARGADO', 'JUGADOR')
    NOT NULL DEFAULT 'JUGADOR';

-- 2) Cuenta inicial del administrador de la plataforma.
--    Contraseña de demostración: 123456
INSERT INTO jugador
    (nombres, apellidos, genero, fecha_nac, celular, correo,
     clave_hash, estado, rol)
SELECT 'Administrador', 'JuegaYa', 'Varón', NULL, NULL,
       'admin@juegaya.com',
       '$2a$10$z.ipZQmQ1pRM6ZkdmvjRKOlVsBT0Keacudfm2MHTtj93I3yNMvD6q',
       'Activo', 'ADMINISTRADOR'
WHERE NOT EXISTS (
    SELECT 1 FROM jugador WHERE correo = 'admin@juegaya.com'
);

-- 3) Solicitudes de postergación o anulación de reservas pagadas.
CREATE TABLE IF NOT EXISTS solicitud_reserva (
    id_solicitud INT NOT NULL AUTO_INCREMENT,
    id_grupo VARCHAR(64) NOT NULL,
    id_jugador INT NOT NULL,
    id_cancha INT NOT NULL,
    tipo ENUM('POSTERGACION', 'ANULACION') NOT NULL,
    motivo VARCHAR(255) NOT NULL,
    estado ENUM('Pendiente', 'Aceptada', 'Rechazada') NOT NULL DEFAULT 'Pendiente',
    respuesta VARCHAR(255) DEFAULT NULL,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_respuesta DATETIME DEFAULT NULL,
    PRIMARY KEY (id_solicitud),
    KEY idx_solicitud_grupo (id_grupo),
    KEY idx_solicitud_cancha (id_cancha),
    CONSTRAINT fk_solicitud_jugador FOREIGN KEY (id_jugador)
        REFERENCES jugador (id_jugador),
    CONSTRAINT fk_solicitud_cancha FOREIGN KEY (id_cancha)
        REFERENCES cancha (id_cancha)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- 4) Todas las canchas existentes conservan sus deportes; si alguna quedó
--    sin deporte se le asigna Fútbol por compatibilidad.
INSERT INTO cancha_deporte (id_cancha, id_deporte)
SELECT c.id_cancha,
       (SELECT d.id_deporte FROM deporte d WHERE d.nombre = 'Fútbol' LIMIT 1)
FROM cancha c
WHERE NOT EXISTS (
    SELECT 1 FROM cancha_deporte cd WHERE cd.id_cancha = c.id_cancha
);

SELECT id_jugador, nombres, correo, rol, estado FROM jugador ORDER BY id_jugador;
