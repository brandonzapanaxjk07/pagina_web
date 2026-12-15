-- =====================================================
-- Contrasenas de demostracion para los jugadores de ejemplo.
-- Ejecutar una sola vez sobre la base de datos juega_ya.
--
-- Usuario:   cualquiera de los correos de ejemplo o el celular registrado
--            (por ejemplo luis.mamani@mail.com o 951000001)
-- Contrasena: 123456
--
-- El valor es un hash BCrypt, nunca la contrasena en texto plano.
-- =====================================================
USE juega_ya;

UPDATE jugador
SET clave_hash = '$2a$10$z.ipZQmQ1pRM6ZkdmvjRKOlVsBT0Keacudfm2MHTtj93I3yNMvD6q'
WHERE clave_hash = 'SIN_CLAVE_EJEMPLO';
