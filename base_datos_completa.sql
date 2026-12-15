-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: juega_ya
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `juega_ya`
--

/*!40000 DROP DATABASE IF EXISTS `juega_ya`*/;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `juega_ya` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `juega_ya`;

--
-- Table structure for table `acceso_jugador`
--

DROP TABLE IF EXISTS `acceso_jugador`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `acceso_jugador` (
  `id_acceso` int NOT NULL AUTO_INCREMENT,
  `id_jugador` int NOT NULL,
  `fecha` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_acceso`),
  KEY `idx_acceso_jugador` (`id_jugador`,`fecha`),
  CONSTRAINT `fk_acceso_jugador` FOREIGN KEY (`id_jugador`) REFERENCES `jugador` (`id_jugador`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=134 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `acceso_jugador`
--

LOCK TABLES `acceso_jugador` WRITE;
/*!40000 ALTER TABLE `acceso_jugador` DISABLE KEYS */;
INSERT INTO `acceso_jugador` VALUES (1,1,'2026-11-30 14:36:53'),(16,1,'2026-12-02 11:42:20'),(17,1,'2026-12-02 11:42:44'),(22,1,'2026-12-02 17:44:21'),(23,1,'2026-12-03 17:52:35'),(24,1,'2026-12-03 17:52:59'),(25,1,'2026-12-03 17:56:17'),(32,1,'2026-12-03 18:37:51'),(35,1,'2026-12-03 18:57:55'),(36,1,'2026-12-03 18:58:25'),(45,1,'2026-12-03 19:50:31'),(49,1,'2026-12-03 20:20:49'),(52,1,'2026-12-03 20:21:04'),(54,1,'2026-12-03 20:21:13'),(55,1,'2026-12-03 20:23:12'),(58,1,'2026-12-03 20:25:04'),(60,1,'2026-12-03 20:27:39'),(75,1,'2026-12-10 19:34:13'),(83,1,'2026-12-10 19:37:18'),(89,1,'2026-12-10 19:38:23'),(93,1,'2026-12-10 20:23:16'),(108,1,'2026-12-11 15:45:35'),(112,1,'2026-12-11 15:55:43'),(114,1,'2026-12-11 16:05:25'),(116,1,'2026-12-11 16:18:24'),(118,1,'2026-12-11 16:30:45'),(120,1,'2026-12-11 16:31:25'),(122,1,'2026-12-11 16:32:11'),(124,1,'2026-12-11 16:34:09'),(125,1,'2026-12-11 16:37:47'),(126,1,'2026-12-11 16:38:16'),(127,1,'2026-12-11 16:43:46'),(128,1,'2026-12-11 16:44:51'),(129,1,'2026-12-11 16:44:53'),(132,1,'2026-12-11 16:55:21'),(2,2,'2026-11-30 14:36:53'),(18,2,'2026-12-02 11:45:29'),(19,2,'2026-12-02 11:45:39'),(40,2,'2026-12-03 19:33:54'),(47,2,'2026-12-03 19:57:30'),(61,2,'2026-12-03 20:27:39'),(119,2,'2026-12-11 16:30:45'),(121,2,'2026-12-11 16:31:44'),(3,3,'2026-11-30 14:36:53'),(62,3,'2026-12-03 20:27:40'),(4,4,'2026-11-30 14:36:53'),(63,4,'2026-12-03 20:27:40'),(5,5,'2026-11-30 14:36:53'),(64,5,'2026-12-03 20:27:40'),(6,6,'2026-11-30 14:36:53'),(65,6,'2026-12-03 20:27:40'),(72,6,'2026-12-03 20:35:05'),(7,8,'2026-12-01 18:35:37'),(66,8,'2026-12-03 20:27:40'),(8,9,'2026-12-01 18:37:40'),(67,9,'2026-12-03 20:27:40'),(9,10,'2026-12-01 18:38:54'),(21,10,'2026-12-02 12:01:40'),(26,10,'2026-12-03 18:11:48'),(27,10,'2026-12-03 18:11:48'),(28,10,'2026-12-03 18:12:22'),(29,10,'2026-12-03 18:13:18'),(30,10,'2026-12-03 18:16:44'),(31,10,'2026-12-03 18:37:50'),(33,10,'2026-12-03 18:38:09'),(34,10,'2026-12-03 18:46:30'),(37,10,'2026-12-03 18:58:57'),(39,10,'2026-12-03 19:31:06'),(41,10,'2026-12-03 19:48:57'),(43,10,'2026-12-03 19:49:43'),(46,10,'2026-12-03 19:51:21'),(48,10,'2026-12-03 20:20:49'),(50,10,'2026-12-03 20:20:54'),(51,10,'2026-12-03 20:21:04'),(53,10,'2026-12-03 20:21:12'),(56,10,'2026-12-03 20:24:01'),(57,10,'2026-12-03 20:24:24'),(59,10,'2026-12-03 20:25:15'),(68,10,'2026-12-03 20:27:41'),(74,10,'2026-12-10 19:34:02'),(78,10,'2026-12-10 19:36:25'),(80,10,'2026-12-10 19:36:46'),(82,10,'2026-12-10 19:37:04'),(84,10,'2026-12-10 19:37:18'),(87,10,'2026-12-10 19:37:25'),(88,10,'2026-12-10 19:38:04'),(92,10,'2026-12-10 20:23:16'),(96,10,'2026-12-11 15:23:50'),(107,10,'2026-12-11 15:45:35'),(111,10,'2026-12-11 15:54:27'),(20,11,'2026-12-02 12:00:39'),(69,11,'2026-12-03 20:27:41'),(38,12,'2026-12-03 19:08:55'),(71,16,'2026-12-03 20:33:37'),(85,16,'2026-12-10 19:37:25'),(113,16,'2026-12-11 16:02:19'),(115,16,'2026-12-11 16:07:57'),(117,16,'2026-12-11 16:20:15'),(123,16,'2026-12-11 16:32:24'),(73,17,'2026-12-10 19:34:02'),(76,17,'2026-12-10 19:34:14'),(77,17,'2026-12-10 19:34:39'),(79,17,'2026-12-10 19:36:45'),(81,17,'2026-12-10 19:37:04'),(86,17,'2026-12-10 19:37:25'),(90,17,'2026-12-10 19:38:34'),(94,17,'2026-12-10 20:23:16'),(95,17,'2026-12-11 13:57:18'),(97,17,'2026-12-11 15:23:56'),(98,17,'2026-12-11 15:43:10'),(99,17,'2026-12-11 15:43:20'),(101,17,'2026-12-11 15:44:57'),(104,17,'2026-12-11 15:45:04'),(106,17,'2026-12-11 15:45:34'),(109,17,'2026-12-11 15:49:54'),(110,17,'2026-12-11 15:52:00'),(130,17,'2026-12-11 16:47:09'),(131,17,'2026-12-11 16:55:02'),(133,17,'2026-12-11 16:55:31');
/*!40000 ALTER TABLE `acceso_jugador` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `amistad`
--

DROP TABLE IF EXISTS `amistad`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `amistad` (
  `id_amistad` int NOT NULL AUTO_INCREMENT,
  `id_solicitante` int NOT NULL,
  `id_receptor` int NOT NULL,
  `estado` enum('Pendiente','Aceptada','Rechazada') NOT NULL DEFAULT 'Pendiente',
  `fecha_solicitud` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `fecha_respuesta` datetime DEFAULT NULL,
  PRIMARY KEY (`id_amistad`),
  UNIQUE KEY `uq_amistad_direccion` (`id_solicitante`,`id_receptor`),
  KEY `fk_amistad_receptor` (`id_receptor`),
  CONSTRAINT `fk_amistad_receptor` FOREIGN KEY (`id_receptor`) REFERENCES `jugador` (`id_jugador`) ON DELETE CASCADE,
  CONSTRAINT `fk_amistad_solicitante` FOREIGN KEY (`id_solicitante`) REFERENCES `jugador` (`id_jugador`) ON DELETE CASCADE,
  CONSTRAINT `chk_amistad_distintos` CHECK ((`id_solicitante` <> `id_receptor`))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `amistad`
--

LOCK TABLES `amistad` WRITE;
/*!40000 ALTER TABLE `amistad` DISABLE KEYS */;
/*!40000 ALTER TABLE `amistad` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `boleta`
--

DROP TABLE IF EXISTS `boleta`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `boleta` (
  `id_boleta` int NOT NULL AUTO_INCREMENT,
  `id_grupo` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `numero` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_jugador` int NOT NULL,
  `id_cancha` int NOT NULL,
  `fecha_emision` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `fecha_reserva` date NOT NULL,
  `horas` decimal(6,2) NOT NULL,
  `subtotal` decimal(10,2) NOT NULL,
  `igv` decimal(10,2) NOT NULL,
  `total` decimal(10,2) NOT NULL,
  `metodo_pago` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `detalle` varchar(400) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id_boleta`),
  UNIQUE KEY `uk_boleta_grupo` (`id_grupo`),
  UNIQUE KEY `uk_boleta_numero` (`numero`),
  KEY `fk_boleta_jugador` (`id_jugador`),
  KEY `fk_boleta_cancha` (`id_cancha`),
  CONSTRAINT `fk_boleta_cancha` FOREIGN KEY (`id_cancha`) REFERENCES `cancha` (`id_cancha`),
  CONSTRAINT `fk_boleta_jugador` FOREIGN KEY (`id_jugador`) REFERENCES `jugador` (`id_jugador`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `boleta`
--

LOCK TABLES `boleta` WRITE;
/*!40000 ALTER TABLE `boleta` DISABLE KEYS */;
INSERT INTO `boleta` VALUES (1,'b206e0df-f4da-400e-b159-bf60a6788ee4','B-000001',6,6,'2026-12-03 20:38:48','2026-12-04',5.00,423.73,76.27,500.00,'Yape / Plin al +51987787676','Muy Muy Lejano · 04/12/2026 · 07:00–08:00, 08:00–09:00, 09:00–10:00, 20:00–21:00, 21:00–22:00'),(2,'b8f76047-48ac-49af-95f4-769560d849b8','B-000002',6,6,'2026-12-03 20:58:52','2026-12-05',1.00,84.75,15.25,100.00,'Yape / Plin al +51987787676','Muy Muy Lejano · 05/12/2026 · 09:00–10:00'),(3,'ca873271-0f04-4e70-92be-2ced30beaca1','B-000003',16,6,'2026-12-11 16:17:51','2026-12-11',2.00,169.49,30.51,200.00,'Yape / Plin al +51987787676','casona moya · 11/12/2026 · 17:00–18:00, 18:00–19:00'),(4,'cfce254a-8c9f-4186-a276-aa74574f11d1','B-000004',1,6,'2026-12-11 16:18:38','2026-12-12',3.00,254.24,45.76,300.00,'Yape / Plin al +51987787676','casona moya · 12/12/2026 · 07:00–08:00, 08:00–09:00, 09:00–10:00');
/*!40000 ALTER TABLE `boleta` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cancha`
--

DROP TABLE IF EXISTS `cancha`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cancha` (
  `id_cancha` int NOT NULL AUTO_INCREMENT,
  `id_encargado` int DEFAULT NULL,
  `nombre` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `direccion` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `referencias` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `detalles` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `latitud` decimal(10,7) NOT NULL,
  `longitud` decimal(10,7) NOT NULL,
  `superficie` enum('Grass sintético','Grass natural','Losa de cemento','Parquet') COLLATE utf8mb4_unicode_ci NOT NULL,
  `techada` tinyint(1) DEFAULT '0',
  `precio_hora` decimal(6,2) NOT NULL,
  `telefono` varchar(15) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `horario_inicio` time DEFAULT '07:00:00',
  `horario_fin` time DEFAULT '22:00:00',
  PRIMARY KEY (`id_cancha`),
  KEY `idx_cancha_encargado` (`id_encargado`),
  CONSTRAINT `fk_cancha_encargado` FOREIGN KEY (`id_encargado`) REFERENCES `jugador` (`id_jugador`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cancha`
--

LOCK TABLES `cancha` WRITE;
/*!40000 ALTER TABLE `cancha` DISABLE KEYS */;
INSERT INTO `cancha` VALUES (1,10,'Complejo Lago Azul','Jr. Lima 450, Puno','A pocas cuadras de la Plaza de Armas de Puno','Cancha con vestuarios, iluminacion y estacionamiento',-15.8402000,-70.0219000,'Grass sintético',0,60.00,'951100001','07:00:00','22:00:00'),(2,10,'Losa Municipal Alto Puno','Av. Floral 1200, Puno','A pocas cuadras de la Plaza de Armas de Puno','Cancha con vestuarios, iluminacion y estacionamiento',-15.8355000,-70.0301000,'Losa de cemento',0,25.00,'951100002','10:00:00','11:00:00'),(3,10,'Coliseo Ichu','Jr. Deustua 220, Puno','A pocas cuadras de la Plaza de Armas de Puno','Cancha con vestuarios, iluminacion y estacionamiento',-15.8431000,-70.0267000,'Parquet',1,50.00,'951100003','05:00:00','22:00:00'),(4,10,'Estadio Los Uros','Av. Costanera 800, Puno','A pocas cuadras de la Plaza de Armas de Puno','Cancha con vestuarios, iluminacion y estacionamiento',-15.8479000,-70.0185000,'Grass natural',0,80.00,'951100004','07:00:00','22:00:00'),(6,16,'casona moya','las torres','curva y semaforo','canchas  en buen estado',-15.8402000,-70.0219000,'Grass natural',1,50.00,'+51987787676','07:00:00','22:00:00');
/*!40000 ALTER TABLE `cancha` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cancha_deporte`
--

DROP TABLE IF EXISTS `cancha_deporte`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cancha_deporte` (
  `id_cancha` int NOT NULL,
  `id_deporte` int NOT NULL,
  PRIMARY KEY (`id_cancha`,`id_deporte`),
  KEY `id_deporte` (`id_deporte`),
  CONSTRAINT `cancha_deporte_ibfk_1` FOREIGN KEY (`id_cancha`) REFERENCES `cancha` (`id_cancha`) ON DELETE CASCADE,
  CONSTRAINT `cancha_deporte_ibfk_2` FOREIGN KEY (`id_deporte`) REFERENCES `deporte` (`id_deporte`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cancha_deporte`
--

LOCK TABLES `cancha_deporte` WRITE;
/*!40000 ALTER TABLE `cancha_deporte` DISABLE KEYS */;
INSERT INTO `cancha_deporte` VALUES (1,1),(2,1),(4,1),(6,1),(2,2),(3,2),(6,2);
/*!40000 ALTER TABLE `cancha_deporte` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `deporte`
--

DROP TABLE IF EXISTS `deporte`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `deporte` (
  `id_deporte` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id_deporte`),
  UNIQUE KEY `nombre` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `deporte`
--

LOCK TABLES `deporte` WRITE;
/*!40000 ALTER TABLE `deporte` DISABLE KEYS */;
INSERT INTO `deporte` VALUES (1,'Fútbol'),(2,'Vóley');
/*!40000 ALTER TABLE `deporte` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inscripcion`
--

DROP TABLE IF EXISTS `inscripcion`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inscripcion` (
  `id_partido` int NOT NULL,
  `id_jugador` int NOT NULL,
  `id_puesto` int NOT NULL,
  `victoria` tinyint(1) NOT NULL DEFAULT '0',
  `fecha_ins` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_partido`,`id_jugador`),
  KEY `id_jugador` (`id_jugador`),
  KEY `id_puesto` (`id_puesto`),
  CONSTRAINT `inscripcion_ibfk_1` FOREIGN KEY (`id_partido`) REFERENCES `partido` (`id_partido`) ON DELETE CASCADE,
  CONSTRAINT `inscripcion_ibfk_2` FOREIGN KEY (`id_jugador`) REFERENCES `jugador` (`id_jugador`),
  CONSTRAINT `inscripcion_ibfk_3` FOREIGN KEY (`id_puesto`) REFERENCES `puesto` (`id_puesto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inscripcion`
--

LOCK TABLES `inscripcion` WRITE;
/*!40000 ALTER TABLE `inscripcion` DISABLE KEYS */;
INSERT INTO `inscripcion` VALUES (1,2,1,0,'2026-12-01 18:49:45'),(1,3,1,1,'2026-11-30 14:36:53'),(1,5,3,0,'2026-11-30 14:36:53'),(2,2,5,1,'2026-11-30 14:36:53'),(2,4,7,0,'2026-11-30 14:36:53'),(2,6,9,0,'2026-12-03 20:53:50');
/*!40000 ALTER TABLE `inscripcion` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `jugador`
--

DROP TABLE IF EXISTS `jugador`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `jugador` (
  `id_jugador` int NOT NULL AUTO_INCREMENT,
  `nombres` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  `apellidos` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  `genero` enum('Varón','Mujer') COLLATE utf8mb4_unicode_ci NOT NULL,
  `fecha_nac` date DEFAULT NULL,
  `celular` varchar(15) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `correo` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `clave_hash` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `estado` enum('Activo','Suspendido') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Activo',
  `fecha_alta` datetime DEFAULT CURRENT_TIMESTAMP,
  `rol` enum('ADMINISTRADOR','ENCARGADO','JUGADOR') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'JUGADOR',
  PRIMARY KEY (`id_jugador`),
  UNIQUE KEY `correo` (`correo`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `jugador`
--

LOCK TABLES `jugador` WRITE;
/*!40000 ALTER TABLE `jugador` DISABLE KEYS */;
INSERT INTO `jugador` VALUES (1,'Luis','Mamani Quispe','Varón','2002-03-14','951000001','luis.mamani@mail.com','$2a$10$z.ipZQmQ1pRM6ZkdmvjRKOlVsBT0Keacudfm2MHTtj93I3yNMvD6q','Activo','2026-11-30 14:36:53','JUGADOR'),(2,'Rosa','Condori Apaza','Mujer','2001-08-22','951000002','rosa.condori@mail.com','$2a$10$z.ipZQmQ1pRM6ZkdmvjRKOlVsBT0Keacudfm2MHTtj93I3yNMvD6q','Activo','2026-11-30 14:36:53','JUGADOR'),(3,'Diego','Flores Huanca','Varón','1999-11-05','951000003','diego.flores@mail.com','$2a$10$z.ipZQmQ1pRM6ZkdmvjRKOlVsBT0Keacudfm2MHTtj93I3yNMvD6q','Activo','2026-11-30 14:36:53','JUGADOR'),(4,'Karen','Choque Ramos','Mujer','2003-01-30','951000004','karen.choque@mail.com','$2a$10$z.ipZQmQ1pRM6ZkdmvjRKOlVsBT0Keacudfm2MHTtj93I3yNMvD6q','Activo','2026-11-30 14:36:53','JUGADOR'),(5,'Jhon','Yucra Cutipa','Varón','2000-06-18','951000005','jhon.yucra@mail.com','$2a$10$z.ipZQmQ1pRM6ZkdmvjRKOlVsBT0Keacudfm2MHTtj93I3yNMvD6q','Activo','2026-11-30 14:36:53','JUGADOR'),(6,'Milagros','Ticona Paye','Mujer','2002-12-09','951000006','milagros.ticona@mail.com','$2a$10$z.ipZQmQ1pRM6ZkdmvjRKOlVsBT0Keacudfm2MHTtj93I3yNMvD6q','Activo','2026-11-30 14:36:53','JUGADOR'),(8,'Prueba','Registro','Mujer','2000-05-10','988777666','prueba.registro@mail.com','$2a$10$R.IJ81epIXVAW8bcsm4HD.WtP2ksrIroB12q8e5bTEoGenJogUexy','Activo','2026-12-01 18:35:37','JUGADOR'),(9,'manuel','turizo','Varón','2026-12-01','987654321','mail@mail.com','$2a$10$z.ipZQmQ1pRM6ZkdmvjRKOlVsBT0Keacudfm2MHTtj93I3yNMvD6q','Activo','2026-12-01 18:37:40','JUGADOR'),(10,'Brandon','Encargado','Varón','1985-03-15','951200001','encargado@juegaya.com','$2a$10$z.ipZQmQ1pRM6ZkdmvjRKOlVsBT0Keacudfm2MHTtj93I3yNMvD6q','Activo','2026-12-01 18:38:54','ENCARGADO'),(11,'Sandy','Quispecondori','Mujer','2004-11-11','978748117','quispecondorisandy@gmail.com','$2a$10$SJDJMnkk0vfosJQ5GEZLL.HwLwq9oRy5OwBPh0dzzfnpQ1A02cFfm','Activo','2026-12-02 12:00:39','JUGADOR'),(12,'luhin','CIETE','Varón','2026-12-17','','NCNNSID@GAMIL.COM','$2a$10$S2dL.XizpFbwzTuQ3ejtY.MHCx7Vh4m1ewDeELvBBCqPzG29i/YE.','Activo','2026-12-03 19:08:55','JUGADOR'),(16,'Manuel','Ortega','Varón','2026-12-03','+51987787676','manuel@mail.com','$2a$10$idQCMA2P2IwBypbqNecCj.s1MTqKe8pkKaSIXoNY9vEJ01aUOWdJe','Activo','2026-12-03 20:33:37','ENCARGADO'),(17,'Administrador','JuegaYa','Varón',NULL,NULL,'admin@juegaya.com','$2a$10$z.ipZQmQ1pRM6ZkdmvjRKOlVsBT0Keacudfm2MHTtj93I3yNMvD6q','Activo','2026-12-10 19:22:37','ADMINISTRADOR');
/*!40000 ALTER TABLE `jugador` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `metodo_pago`
--

DROP TABLE IF EXISTS `metodo_pago`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `metodo_pago` (
  `id_metodo` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `tipo` enum('QR','TARJETA') COLLATE utf8mb4_unicode_ci NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_metodo`),
  UNIQUE KEY `nombre` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `metodo_pago`
--

LOCK TABLES `metodo_pago` WRITE;
/*!40000 ALTER TABLE `metodo_pago` DISABLE KEYS */;
INSERT INTO `metodo_pago` VALUES (1,'Yape','QR',1),(2,'Plin','QR',1),(3,'Tarjeta de crédito/débito','TARJETA',1);
/*!40000 ALTER TABLE `metodo_pago` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `nivel`
--

DROP TABLE IF EXISTS `nivel`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `nivel` (
  `id_nivel` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `descripcion` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id_nivel`),
  UNIQUE KEY `nombre` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `nivel`
--

LOCK TABLES `nivel` WRITE;
/*!40000 ALTER TABLE `nivel` DISABLE KEYS */;
INSERT INTO `nivel` VALUES (1,'Principiante','Recién empieza o juega por diversión'),(2,'Intermedio','Juega con frecuencia y conoce las reglas'),(3,'Avanzado','Nivel competitivo en campeonatos');
/*!40000 ALTER TABLE `nivel` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pago`
--

DROP TABLE IF EXISTS `pago`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pago` (
  `id_pago` int NOT NULL AUTO_INCREMENT,
  `id_reserva` int NOT NULL,
  `id_metodo` int NOT NULL,
  `monto` decimal(8,2) NOT NULL,
  `moneda` char(3) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PEN',
  `estado` enum('Pendiente','Aprobado','Rechazado','Expirado','Reembolsado') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Pendiente',
  `codigo_qr` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `qr_expira` datetime DEFAULT NULL,
  `numero_operacion` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `tarjeta_marca` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `tarjeta_ultimos4` char(4) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `referencia_pasarela` varchar(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `fecha_creado` datetime DEFAULT CURRENT_TIMESTAMP,
  `fecha_pago` datetime DEFAULT NULL,
  PRIMARY KEY (`id_pago`),
  UNIQUE KEY `referencia_pasarela` (`referencia_pasarela`),
  KEY `id_reserva` (`id_reserva`),
  KEY `id_metodo` (`id_metodo`),
  CONSTRAINT `pago_ibfk_1` FOREIGN KEY (`id_reserva`) REFERENCES `reserva` (`id_reserva`),
  CONSTRAINT `pago_ibfk_2` FOREIGN KEY (`id_metodo`) REFERENCES `metodo_pago` (`id_metodo`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pago`
--

LOCK TABLES `pago` WRITE;
/*!40000 ALTER TABLE `pago` DISABLE KEYS */;
INSERT INTO `pago` VALUES (1,1,1,60.00,'PEN','Aprobado','JUEGAYA-RES1-60.00-PEN','2026-12-04 19:00:00','00123456',NULL,NULL,'qr_demo_0001','2026-11-30 14:36:53','2026-12-03 15:20:00'),(2,2,3,50.00,'PEN','Aprobado',NULL,NULL,NULL,'Visa','4242','chg_demo_0001','2026-11-30 14:36:53','2026-12-04 10:05:00');
/*!40000 ALTER TABLE `pago` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pago_notificacion`
--

DROP TABLE IF EXISTS `pago_notificacion`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pago_notificacion` (
  `id_notificacion` int NOT NULL AUTO_INCREMENT,
  `id_pago` int NOT NULL,
  `evento` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `contenido` json DEFAULT NULL,
  `fecha_recibido` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_notificacion`),
  KEY `id_pago` (`id_pago`),
  CONSTRAINT `pago_notificacion_ibfk_1` FOREIGN KEY (`id_pago`) REFERENCES `pago` (`id_pago`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pago_notificacion`
--

LOCK TABLES `pago_notificacion` WRITE;
/*!40000 ALTER TABLE `pago_notificacion` DISABLE KEYS */;
INSERT INTO `pago_notificacion` VALUES (1,1,'pago.aprobado','{\"estado\": \"aprobado\", \"referencia\": \"qr_demo_0001\"}','2026-11-30 14:36:54'),(2,2,'pago.aprobado','{\"estado\": \"aprobado\", \"referencia\": \"chg_demo_0001\"}','2026-11-30 14:36:54');
/*!40000 ALTER TABLE `pago_notificacion` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `partido`
--

DROP TABLE IF EXISTS `partido`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `partido` (
  `id_partido` int NOT NULL AUTO_INCREMENT,
  `id_cancha` int NOT NULL,
  `id_deporte` int NOT NULL,
  `id_nivel` int NOT NULL,
  `id_organizador` int NOT NULL,
  `id_reserva` int DEFAULT NULL,
  `categoria` enum('Varones','Mujeres','Mixto') COLLATE utf8mb4_unicode_ci NOT NULL,
  `fecha_hora` datetime NOT NULL,
  `cupo` int NOT NULL,
  `estado` enum('Abierto','Completo','Jugado','Cancelado') COLLATE utf8mb4_unicode_ci DEFAULT 'Abierto',
  PRIMARY KEY (`id_partido`),
  KEY `id_cancha` (`id_cancha`),
  KEY `id_deporte` (`id_deporte`),
  KEY `id_nivel` (`id_nivel`),
  KEY `id_organizador` (`id_organizador`),
  KEY `id_reserva` (`id_reserva`),
  CONSTRAINT `partido_ibfk_1` FOREIGN KEY (`id_cancha`) REFERENCES `cancha` (`id_cancha`),
  CONSTRAINT `partido_ibfk_2` FOREIGN KEY (`id_deporte`) REFERENCES `deporte` (`id_deporte`),
  CONSTRAINT `partido_ibfk_3` FOREIGN KEY (`id_nivel`) REFERENCES `nivel` (`id_nivel`),
  CONSTRAINT `partido_ibfk_4` FOREIGN KEY (`id_organizador`) REFERENCES `jugador` (`id_jugador`),
  CONSTRAINT `partido_ibfk_5` FOREIGN KEY (`id_reserva`) REFERENCES `reserva` (`id_reserva`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `partido`
--

LOCK TABLES `partido` WRITE;
/*!40000 ALTER TABLE `partido` DISABLE KEYS */;
INSERT INTO `partido` VALUES (1,1,1,2,1,1,'Varones','2026-12-05 19:00:00',10,'Abierto'),(2,3,2,2,2,2,'Mujeres','2026-12-06 18:00:00',12,'Abierto');
/*!40000 ALTER TABLE `partido` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `perfil_jugador`
--

DROP TABLE IF EXISTS `perfil_jugador`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `perfil_jugador` (
  `id_perfil` int NOT NULL AUTO_INCREMENT,
  `id_jugador` int NOT NULL,
  `id_deporte` int NOT NULL,
  `id_nivel` int NOT NULL,
  `id_puesto` int NOT NULL,
  PRIMARY KEY (`id_perfil`),
  UNIQUE KEY `id_jugador` (`id_jugador`,`id_deporte`),
  KEY `id_deporte` (`id_deporte`),
  KEY `id_nivel` (`id_nivel`),
  KEY `id_puesto` (`id_puesto`),
  CONSTRAINT `perfil_jugador_ibfk_1` FOREIGN KEY (`id_jugador`) REFERENCES `jugador` (`id_jugador`) ON DELETE CASCADE,
  CONSTRAINT `perfil_jugador_ibfk_2` FOREIGN KEY (`id_deporte`) REFERENCES `deporte` (`id_deporte`),
  CONSTRAINT `perfil_jugador_ibfk_3` FOREIGN KEY (`id_nivel`) REFERENCES `nivel` (`id_nivel`),
  CONSTRAINT `perfil_jugador_ibfk_4` FOREIGN KEY (`id_puesto`) REFERENCES `puesto` (`id_puesto`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `perfil_jugador`
--

LOCK TABLES `perfil_jugador` WRITE;
/*!40000 ALTER TABLE `perfil_jugador` DISABLE KEYS */;
INSERT INTO `perfil_jugador` VALUES (1,1,1,2,4),(2,2,2,3,5),(3,3,1,3,1),(4,4,2,2,7),(5,5,1,1,3),(6,6,2,1,9),(7,1,2,1,8);
/*!40000 ALTER TABLE `perfil_jugador` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `puesto`
--

DROP TABLE IF EXISTS `puesto`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `puesto` (
  `id_puesto` int NOT NULL AUTO_INCREMENT,
  `id_deporte` int NOT NULL,
  `nombre` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id_puesto`),
  UNIQUE KEY `id_deporte` (`id_deporte`,`nombre`),
  CONSTRAINT `puesto_ibfk_1` FOREIGN KEY (`id_deporte`) REFERENCES `deporte` (`id_deporte`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `puesto`
--

LOCK TABLES `puesto` WRITE;
/*!40000 ALTER TABLE `puesto` DISABLE KEYS */;
INSERT INTO `puesto` VALUES (1,1,'Arquero'),(2,1,'Defensa'),(4,1,'Delantero'),(3,1,'Volante'),(5,2,'Armador'),(6,2,'Central'),(9,2,'Líbero'),(8,2,'Opuesto'),(7,2,'Punta');
/*!40000 ALTER TABLE `puesto` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `recomendacion_jugador`
--

DROP TABLE IF EXISTS `recomendacion_jugador`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `recomendacion_jugador` (
  `id_recomendacion` int NOT NULL AUTO_INCREMENT,
  `id_jugador` int NOT NULL,
  `id_autor` int NOT NULL,
  `estrellas` tinyint NOT NULL,
  `comentario` varchar(280) NOT NULL,
  `fecha_alta` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_recomendacion`),
  UNIQUE KEY `uq_recomendacion_autor` (`id_jugador`,`id_autor`),
  KEY `idx_recomendacion_jugador` (`id_jugador`),
  KEY `fk_recomendacion_autor` (`id_autor`),
  CONSTRAINT `fk_recomendacion_autor` FOREIGN KEY (`id_autor`) REFERENCES `jugador` (`id_jugador`) ON DELETE CASCADE,
  CONSTRAINT `fk_recomendacion_jugador` FOREIGN KEY (`id_jugador`) REFERENCES `jugador` (`id_jugador`) ON DELETE CASCADE,
  CONSTRAINT `chk_recomendacion_estrellas` CHECK ((`estrellas` between 1 and 5))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `recomendacion_jugador`
--

LOCK TABLES `recomendacion_jugador` WRITE;
/*!40000 ALTER TABLE `recomendacion_jugador` DISABLE KEYS */;
INSERT INTO `recomendacion_jugador` VALUES (1,2,1,5,'Muy buena jugadora, siempre puntual y con buen nivel.','2026-12-03 18:58:29'),(2,1,2,4,'Buen compañero de equipo, juega limpio y motiva al grupo.','2026-12-03 18:55:37');
/*!40000 ALTER TABLE `recomendacion_jugador` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `reserva`
--

DROP TABLE IF EXISTS `reserva`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `reserva` (
  `id_reserva` int NOT NULL AUTO_INCREMENT,
  `id_grupo` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `metodo_pago` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `id_cancha` int NOT NULL,
  `id_jugador` int NOT NULL,
  `fecha` date NOT NULL,
  `hora_inicio` time NOT NULL,
  `hora_fin` time NOT NULL,
  `monto_total` decimal(8,2) NOT NULL,
  `estado` enum('Pendiente de pago','Aceptada','Pagada','Cancelada','Vencida') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Pendiente de pago',
  `visibilidad` enum('PUBLICA','PRIVADA') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PRIVADA',
  `forma_pago` enum('ORGANIZADOR','DIVIDIDA','APUESTA') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ORGANIZADOR',
  `cupo` int NOT NULL DEFAULT '1',
  `vence_en` datetime DEFAULT NULL,
  `fecha_alta` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_reserva`),
  KEY `idx_reserva_cancha_fecha` (`id_cancha`,`fecha`,`hora_inicio`),
  KEY `id_jugador` (`id_jugador`),
  KEY `idx_reserva_grupo` (`id_grupo`),
  CONSTRAINT `reserva_ibfk_1` FOREIGN KEY (`id_cancha`) REFERENCES `cancha` (`id_cancha`),
  CONSTRAINT `reserva_ibfk_2` FOREIGN KEY (`id_jugador`) REFERENCES `jugador` (`id_jugador`)
) ENGINE=InnoDB AUTO_INCREMENT=37 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reserva`
--

LOCK TABLES `reserva` WRITE;
/*!40000 ALTER TABLE `reserva` DISABLE KEYS */;
INSERT INTO `reserva` VALUES (1,'R1',NULL,1,1,'2026-12-05','19:00:00','20:00:00',60.00,'Pagada','PRIVADA','ORGANIZADOR',1,'2026-12-04 19:00:00','2026-11-30 14:36:53'),(2,'R2',NULL,3,2,'2026-12-06','18:00:00','19:00:00',50.00,'Pagada','PUBLICA','APUESTA',8,'2026-12-05 18:00:00','2026-11-30 14:36:53'),(3,'R3',NULL,2,1,'2026-12-10','10:00:00','11:00:00',25.00,'Pagada','PUBLICA','DIVIDIDA',10,'2026-12-02 18:41:38','2026-12-01 18:41:37'),(4,'R4',NULL,3,1,'2026-12-20','07:00:00','08:00:00',50.00,'Pagada','PRIVADA','ORGANIZADOR',1,'2026-12-02 18:42:08','2026-12-01 18:42:07'),(5,'R5',NULL,4,2,'2026-12-01','20:00:00','21:00:00',80.00,'Pagada','PRIVADA','ORGANIZADOR',1,'2026-12-02 18:55:14','2026-12-01 18:55:14'),(6,'R6',NULL,4,1,'2026-12-21','07:00:00','08:00:00',80.00,'Cancelada','PUBLICA','DIVIDIDA',6,'2026-12-03 10:46:34','2026-12-02 10:46:34'),(7,'R7',NULL,4,1,'2026-12-23','07:00:00','08:00:00',80.00,'Pagada','PUBLICA','DIVIDIDA',6,'2026-12-03 10:47:58','2026-12-02 10:47:57'),(8,'R8',NULL,3,1,'2026-12-03','18:00:00','19:00:00',50.00,'Pagada','PUBLICA','ORGANIZADOR',10,'2026-12-04 17:59:43','2026-12-03 17:59:43'),(9,'R9',NULL,3,10,'2026-12-03','20:00:00','21:00:00',50.00,'Cancelada','PRIVADA','ORGANIZADOR',1,'2026-12-04 18:23:22','2026-12-03 18:23:21'),(10,'R10',NULL,3,10,'2026-12-03','19:00:00','20:00:00',50.00,'Pendiente de pago','PUBLICA','ORGANIZADOR',11,'2026-12-04 18:24:10','2026-12-03 18:24:09'),(11,'R11',NULL,3,10,'2026-12-03','20:00:00','21:00:00',50.00,'Pendiente de pago','PUBLICA','DIVIDIDA',11,'2026-12-04 18:24:29','2026-12-03 18:24:29'),(12,'R12',NULL,3,10,'2026-12-03','21:00:00','22:00:00',50.00,'Pendiente de pago','PUBLICA','DIVIDIDA',11,'2026-12-04 18:24:47','2026-12-03 18:24:46'),(13,'R13',NULL,1,2,'2026-12-03','20:00:00','21:00:00',60.00,'Cancelada','PRIVADA','ORGANIZADOR',1,'2026-12-04 19:57:59','2026-12-03 19:57:59'),(14,'R14',NULL,1,2,'2026-12-03','21:00:00','22:00:00',60.00,'Cancelada','PRIVADA','ORGANIZADOR',1,'2026-12-04 19:58:03','2026-12-03 19:58:03'),(15,'R15',NULL,1,2,'2026-12-03','20:00:00','21:00:00',60.00,'Pendiente de pago','PRIVADA','ORGANIZADOR',1,'2026-12-04 19:59:21','2026-12-03 19:59:20'),(16,'R16',NULL,1,2,'2026-12-03','21:00:00','22:00:00',60.00,'Cancelada','PRIVADA','ORGANIZADOR',1,'2026-12-04 19:59:21','2026-12-03 19:59:21'),(17,'R17',NULL,1,2,'2026-12-03','21:00:00','22:00:00',60.00,'Cancelada','PRIVADA','ORGANIZADOR',1,'2026-12-04 20:08:06','2026-12-03 20:08:05'),(23,'b206e0df-f4da-400e-b159-bf60a6788ee4','Yape / Plin al +51987787676',6,6,'2026-12-04','07:00:00','08:00:00',100.00,'Pagada','PRIVADA','ORGANIZADOR',1,'2026-12-04 20:37:53','2026-12-03 20:37:53'),(24,'b206e0df-f4da-400e-b159-bf60a6788ee4','Yape / Plin al +51987787676',6,6,'2026-12-04','08:00:00','09:00:00',100.00,'Pagada','PRIVADA','ORGANIZADOR',1,'2026-12-04 20:37:53','2026-12-03 20:37:53'),(25,'b206e0df-f4da-400e-b159-bf60a6788ee4','Yape / Plin al +51987787676',6,6,'2026-12-04','09:00:00','10:00:00',100.00,'Pagada','PRIVADA','ORGANIZADOR',1,'2026-12-04 20:37:53','2026-12-03 20:37:53'),(26,'b206e0df-f4da-400e-b159-bf60a6788ee4','Yape / Plin al +51987787676',6,6,'2026-12-04','20:00:00','21:00:00',100.00,'Pagada','PRIVADA','ORGANIZADOR',1,'2026-12-04 20:37:53','2026-12-03 20:37:53'),(27,'b206e0df-f4da-400e-b159-bf60a6788ee4','Yape / Plin al +51987787676',6,6,'2026-12-04','21:00:00','22:00:00',100.00,'Pagada','PRIVADA','ORGANIZADOR',1,'2026-12-04 20:37:53','2026-12-03 20:37:53'),(28,'21fdcf0b-9a3d-4ef8-b66b-3b6c228e5659',NULL,6,6,'2026-12-04','12:00:00','13:00:00',100.00,'Cancelada','PRIVADA','ORGANIZADOR',1,'2026-12-04 20:45:16','2026-12-03 20:45:16'),(29,'21fdcf0b-9a3d-4ef8-b66b-3b6c228e5659',NULL,6,6,'2026-12-04','13:00:00','14:00:00',100.00,'Cancelada','PRIVADA','ORGANIZADOR',1,'2026-12-04 20:45:17','2026-12-03 20:45:16'),(30,'91ad0ac6-9d62-4be6-8abe-3a7e7d7448e5',NULL,3,6,'2026-12-05','08:00:00','09:00:00',50.00,'Pendiente de pago','PUBLICA','DIVIDIDA',16,'2026-12-04 20:54:32','2026-12-03 20:54:31'),(31,'b8f76047-48ac-49af-95f4-769560d849b8','Yape / Plin al +51987787676',6,6,'2026-12-05','09:00:00','10:00:00',100.00,'Pagada','PUBLICA','DIVIDIDA',16,'2026-12-04 20:58:19','2026-12-03 20:58:19'),(32,'ca873271-0f04-4e70-92be-2ced30beaca1','Yape / Plin al +51987787676',6,16,'2026-12-11','17:00:00','18:00:00',100.00,'Pagada','PRIVADA','ORGANIZADOR',1,'2026-12-12 16:03:22','2026-12-11 16:03:21'),(33,'ca873271-0f04-4e70-92be-2ced30beaca1','Yape / Plin al +51987787676',6,16,'2026-12-11','18:00:00','19:00:00',100.00,'Pagada','PRIVADA','ORGANIZADOR',1,'2026-12-12 16:03:22','2026-12-11 16:03:21'),(34,'cfce254a-8c9f-4186-a276-aa74574f11d1','Yape / Plin al +51987787676',6,1,'2026-12-12','07:00:00','08:00:00',100.00,'Pagada','PUBLICA','DIVIDIDA',10,'2026-12-12 16:07:12','2026-12-11 16:07:11'),(35,'cfce254a-8c9f-4186-a276-aa74574f11d1','Yape / Plin al +51987787676',6,1,'2026-12-12','08:00:00','09:00:00',100.00,'Pagada','PUBLICA','DIVIDIDA',10,'2026-12-12 16:07:12','2026-12-11 16:07:11'),(36,'cfce254a-8c9f-4186-a276-aa74574f11d1','Yape / Plin al +51987787676',6,1,'2026-12-12','09:00:00','10:00:00',100.00,'Pagada','PUBLICA','DIVIDIDA',10,'2026-12-12 16:07:12','2026-12-11 16:07:11');
/*!40000 ALTER TABLE `reserva` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `reserva_jugador`
--

DROP TABLE IF EXISTS `reserva_jugador`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `reserva_jugador` (
  `id_reserva` int NOT NULL,
  `id_jugador` int NOT NULL,
  `es_organizador` tinyint(1) NOT NULL DEFAULT '0',
  `fecha_alta` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_reserva`,`id_jugador`),
  KEY `idx_rj_jugador` (`id_jugador`),
  CONSTRAINT `fk_rj_jugador` FOREIGN KEY (`id_jugador`) REFERENCES `jugador` (`id_jugador`),
  CONSTRAINT `fk_rj_reserva` FOREIGN KEY (`id_reserva`) REFERENCES `reserva` (`id_reserva`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reserva_jugador`
--

LOCK TABLES `reserva_jugador` WRITE;
/*!40000 ALTER TABLE `reserva_jugador` DISABLE KEYS */;
INSERT INTO `reserva_jugador` VALUES (1,1,1,'2026-12-01 18:55:49'),(2,2,1,'2026-12-01 18:55:49'),(2,4,0,'2026-12-01 18:55:49'),(3,1,1,'2026-12-01 18:55:49'),(3,2,0,'2026-12-01 18:55:49'),(3,3,0,'2026-12-01 18:55:49'),(4,1,1,'2026-12-01 18:55:49'),(5,2,1,'2026-12-01 18:55:49'),(6,1,1,'2026-12-02 10:46:34'),(6,2,0,'2026-12-02 10:46:34'),(7,1,1,'2026-12-02 10:47:57'),(7,2,0,'2026-12-02 10:48:26'),(8,1,1,'2026-12-03 17:59:43'),(9,10,1,'2026-12-03 18:23:21'),(10,10,1,'2026-12-03 18:24:09'),(11,10,1,'2026-12-03 18:24:29'),(12,10,1,'2026-12-03 18:24:46'),(13,2,1,'2026-12-03 19:57:59'),(14,2,1,'2026-12-03 19:58:03'),(15,2,1,'2026-12-03 19:59:20'),(16,2,1,'2026-12-03 19:59:21'),(17,2,1,'2026-12-03 20:08:06'),(23,6,1,'2026-12-03 20:37:53'),(24,6,1,'2026-12-03 20:37:53'),(25,6,1,'2026-12-03 20:37:53'),(26,6,1,'2026-12-03 20:37:53'),(27,6,1,'2026-12-03 20:37:53'),(28,6,1,'2026-12-03 20:45:16'),(29,6,1,'2026-12-03 20:45:16'),(30,6,1,'2026-12-03 20:54:31'),(31,6,1,'2026-12-03 20:58:19'),(32,16,1,'2026-12-11 16:03:21'),(33,16,1,'2026-12-11 16:03:21'),(34,1,1,'2026-12-11 16:07:11'),(35,1,1,'2026-12-11 16:07:11'),(36,1,1,'2026-12-11 16:07:11');
/*!40000 ALTER TABLE `reserva_jugador` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `solicitud_reserva`
--

DROP TABLE IF EXISTS `solicitud_reserva`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `solicitud_reserva` (
  `id_solicitud` int NOT NULL AUTO_INCREMENT,
  `id_grupo` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_jugador` int NOT NULL,
  `id_cancha` int NOT NULL,
  `tipo` enum('POSTERGACION','ANULACION') COLLATE utf8mb4_unicode_ci NOT NULL,
  `motivo` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `estado` enum('Pendiente','Aceptada','Rechazada') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Pendiente',
  `respuesta` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `fecha_registro` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `fecha_respuesta` datetime DEFAULT NULL,
  PRIMARY KEY (`id_solicitud`),
  KEY `idx_solicitud_grupo` (`id_grupo`),
  KEY `idx_solicitud_cancha` (`id_cancha`),
  KEY `fk_solicitud_jugador` (`id_jugador`),
  CONSTRAINT `fk_solicitud_cancha` FOREIGN KEY (`id_cancha`) REFERENCES `cancha` (`id_cancha`),
  CONSTRAINT `fk_solicitud_jugador` FOREIGN KEY (`id_jugador`) REFERENCES `jugador` (`id_jugador`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `solicitud_reserva`
--

LOCK TABLES `solicitud_reserva` WRITE;
/*!40000 ALTER TABLE `solicitud_reserva` DISABLE KEYS */;
/*!40000 ALTER TABLE `solicitud_reserva` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'juega_ya'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-11 16:59:17
