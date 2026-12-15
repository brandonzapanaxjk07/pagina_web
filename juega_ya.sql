-- =====================================================
-- BASE DE DATOS: juega_ya  (MySQL 8 / MySQL Workbench)
-- App de canchas deportivas con mapa: fútbol y vóley
-- Los datos de ejemplo son ficticios.
-- =====================================================
DROP DATABASE IF EXISTS juega_ya;
CREATE DATABASE juega_ya CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE juega_ya;

-- 1. Deportes
CREATE TABLE deporte (
  id_deporte INT AUTO_INCREMENT PRIMARY KEY,
  nombre     VARCHAR(30) NOT NULL UNIQUE
);

-- 2. Niveles de juego
CREATE TABLE nivel (
  id_nivel    INT AUTO_INCREMENT PRIMARY KEY,
  nombre      VARCHAR(30) NOT NULL UNIQUE,
  descripcion VARCHAR(120)
);

-- 3. Puestos de juego (según el deporte)
CREATE TABLE puesto (
  id_puesto  INT AUTO_INCREMENT PRIMARY KEY,
  id_deporte INT NOT NULL,
  nombre     VARCHAR(40) NOT NULL,
  UNIQUE (id_deporte, nombre),
  FOREIGN KEY (id_deporte) REFERENCES deporte(id_deporte)
);

-- 4. Jugadores
CREATE TABLE jugador (
  id_jugador   INT AUTO_INCREMENT PRIMARY KEY,
  nombres      VARCHAR(60) NOT NULL,
  apellidos    VARCHAR(60) NOT NULL,
  genero       ENUM('Varón','Mujer') NOT NULL,
  fecha_nac    DATE,
  celular      VARCHAR(15),
  correo       VARCHAR(80) UNIQUE,
  fecha_alta   DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 5. Perfil deportivo: un jugador puede jugar varios deportes
CREATE TABLE perfil_jugador (
  id_perfil  INT AUTO_INCREMENT PRIMARY KEY,
  id_jugador INT NOT NULL,
  id_deporte INT NOT NULL,
  id_nivel   INT NOT NULL,
  id_puesto  INT NOT NULL,
  UNIQUE (id_jugador, id_deporte),
  FOREIGN KEY (id_jugador) REFERENCES jugador(id_jugador) ON DELETE CASCADE,
  FOREIGN KEY (id_deporte) REFERENCES deporte(id_deporte),
  FOREIGN KEY (id_nivel)   REFERENCES nivel(id_nivel),
  FOREIGN KEY (id_puesto)  REFERENCES puesto(id_puesto)
);

-- 6. Canchas (con coordenadas para Google Maps)
CREATE TABLE cancha (
  id_cancha      INT AUTO_INCREMENT PRIMARY KEY,
  nombre         VARCHAR(80) NOT NULL,
  direccion      VARCHAR(120) NOT NULL,
  latitud        DECIMAL(10,7) NOT NULL,
  longitud       DECIMAL(10,7) NOT NULL,
  superficie     ENUM('Grass sintético','Grass natural','Losa de cemento','Parquet') NOT NULL,
  techada        BOOLEAN DEFAULT FALSE,
  precio_hora    DECIMAL(6,2) NOT NULL,
  telefono       VARCHAR(15),
  horario_inicio TIME DEFAULT '07:00:00',
  horario_fin    TIME DEFAULT '22:00:00'
);

-- 7. Deportes que se pueden jugar en cada cancha
CREATE TABLE cancha_deporte (
  id_cancha  INT NOT NULL,
  id_deporte INT NOT NULL,
  PRIMARY KEY (id_cancha, id_deporte),
  FOREIGN KEY (id_cancha)  REFERENCES cancha(id_cancha) ON DELETE CASCADE,
  FOREIGN KEY (id_deporte) REFERENCES deporte(id_deporte)
);

-- 8. Partidos organizados
CREATE TABLE partido (
  id_partido     INT AUTO_INCREMENT PRIMARY KEY,
  id_cancha      INT NOT NULL,
  id_deporte     INT NOT NULL,
  id_nivel       INT NOT NULL,
  id_organizador INT NOT NULL,
  categoria      ENUM('Varones','Mujeres','Mixto') NOT NULL,
  fecha_hora     DATETIME NOT NULL,
  cupo           INT NOT NULL,
  estado         ENUM('Abierto','Completo','Jugado','Cancelado') DEFAULT 'Abierto',
  FOREIGN KEY (id_cancha)      REFERENCES cancha(id_cancha),
  FOREIGN KEY (id_deporte)     REFERENCES deporte(id_deporte),
  FOREIGN KEY (id_nivel)       REFERENCES nivel(id_nivel),
  FOREIGN KEY (id_organizador) REFERENCES jugador(id_jugador)
);

-- 9. Inscripciones a partidos
CREATE TABLE inscripcion (
  id_partido INT NOT NULL,
  id_jugador INT NOT NULL,
  id_puesto  INT NOT NULL,
  fecha_ins  DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id_partido, id_jugador),
  FOREIGN KEY (id_partido) REFERENCES partido(id_partido) ON DELETE CASCADE,
  FOREIGN KEY (id_jugador) REFERENCES jugador(id_jugador),
  FOREIGN KEY (id_puesto)  REFERENCES puesto(id_puesto)
);

-- =====================================================
-- DATOS DE EJEMPLO
-- =====================================================
INSERT INTO deporte (nombre) VALUES ('Fútbol'), ('Vóley');

INSERT INTO nivel (nombre, descripcion) VALUES
 ('Principiante', 'Recién empieza o juega por diversión'),
 ('Intermedio',   'Juega con frecuencia y conoce las reglas'),
 ('Avanzado',     'Nivel competitivo en campeonatos');

INSERT INTO puesto (id_deporte, nombre) VALUES
 (1,'Arquero'), (1,'Defensa'), (1,'Volante'), (1,'Delantero'),
 (2,'Armador'), (2,'Central'), (2,'Punta'), (2,'Opuesto'), (2,'Líbero');

INSERT INTO jugador (nombres, apellidos, genero, fecha_nac, celular, correo) VALUES
 ('Luis',   'Mamani Quispe',   'Varón', '2002-03-14', '951000001', 'luis.mamani@mail.com'),
 ('Rosa',   'Condori Apaza',   'Mujer', '2001-08-22', '951000002', 'rosa.condori@mail.com'),
 ('Diego',  'Flores Huanca',   'Varón', '1999-11-05', '951000003', 'diego.flores@mail.com'),
 ('Karen',  'Choque Ramos',    'Mujer', '2003-01-30', '951000004', 'karen.choque@mail.com'),
 ('Jhon',   'Yucra Cutipa',    'Varón', '2000-06-18', '951000005', 'jhon.yucra@mail.com'),
 ('Milagros','Ticona Paye',    'Mujer', '2002-12-09', '951000006', 'milagros.ticona@mail.com');

INSERT INTO perfil_jugador (id_jugador, id_deporte, id_nivel, id_puesto) VALUES
 (1,1,2,4), (2,2,3,5), (3,1,3,1), (4,2,2,7), (5,1,1,3), (6,2,1,9), (1,2,1,8);

INSERT INTO cancha (nombre, direccion, latitud, longitud, superficie, techada, precio_hora, telefono) VALUES
 ('Complejo Lago Azul',  'Jr. Lima 450, Puno',        -15.8402000, -70.0219000, 'Grass sintético', FALSE, 60.00, '951100001'),
 ('Losa Municipal Alto Puno', 'Av. Floral 1200, Puno', -15.8355000, -70.0301000, 'Losa de cemento', FALSE, 25.00, '951100002'),
 ('Coliseo Ichu',        'Jr. Deustua 220, Puno',     -15.8431000, -70.0267000, 'Parquet',         TRUE,  50.00, '951100003'),
 ('Estadio Los Uros',    'Av. Costanera 800, Puno',   -15.8479000, -70.0185000, 'Grass natural',   FALSE, 80.00, '951100004');

INSERT INTO cancha_deporte VALUES (1,1), (2,1), (2,2), (3,2), (4,1);

INSERT INTO partido (id_cancha, id_deporte, id_nivel, id_organizador, categoria, fecha_hora, cupo) VALUES
 (1,1,2,1,'Varones', '2026-11-28 19:00:00', 10),
 (3,2,2,2,'Mujeres', '2026-11-29 18:00:00', 12);

INSERT INTO inscripcion (id_partido, id_jugador, id_puesto) VALUES
 (1,1,4), (1,3,1), (1,5,3), (2,2,5), (2,4,7), (2,6,9);

-- =====================================================
-- CONSULTAS ÚTILES
-- =====================================================

-- Canchas con sus deportes
SELECT c.nombre, c.direccion, c.precio_hora, GROUP_CONCAT(d.nombre) AS deportes
FROM cancha c
JOIN cancha_deporte cd ON cd.id_cancha = c.id_cancha
JOIN deporte d ON d.id_deporte = cd.id_deporte
GROUP BY c.id_cancha;

-- Jugadores por deporte, nivel y puesto
SELECT CONCAT(j.nombres,' ',j.apellidos) AS jugador, j.genero,
       d.nombre AS deporte, n.nombre AS nivel, p.nombre AS puesto
FROM perfil_jugador pj
JOIN jugador j ON j.id_jugador = pj.id_jugador
JOIN deporte d ON d.id_deporte = pj.id_deporte
JOIN nivel   n ON n.id_nivel   = pj.id_nivel
JOIN puesto  p ON p.id_puesto  = pj.id_puesto
ORDER BY d.nombre, n.id_nivel DESC;

-- Partidos abiertos con cupos libres
SELECT pa.id_partido, c.nombre AS cancha, d.nombre AS deporte, pa.categoria,
       pa.fecha_hora, pa.cupo - COUNT(i.id_jugador) AS cupos_libres
FROM partido pa
JOIN cancha c  ON c.id_cancha  = pa.id_cancha
JOIN deporte d ON d.id_deporte = pa.id_deporte
LEFT JOIN inscripcion i ON i.id_partido = pa.id_partido
WHERE pa.estado = 'Abierto'
GROUP BY pa.id_partido;
