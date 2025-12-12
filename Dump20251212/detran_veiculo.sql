-- MySQL dump 10.13  Distrib 8.0.42, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: detran
-- ------------------------------------------------------
-- Server version	8.0.42

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `veiculo`
--

DROP TABLE IF EXISTS `veiculo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `veiculo` (
  `placa` char(7) NOT NULL,
  `marca` varchar(30) NOT NULL,
  `modelo` varchar(30) NOT NULL,
  `ano` int NOT NULL,
  `cor` varchar(20) NOT NULL,
  `tipo_placa` enum('antiga','mercosul') GENERATED ALWAYS AS ((case when regexp_like(`placa`,_utf8mb4'^[A-Z]{3}[0-9]{4}$') then _utf8mb4'antiga' when regexp_like(`placa`,_utf8mb4'^[A-Z]{3}[0-9][A-Z][0-9]{2}$') then _utf8mb4'mercosul' else NULL end)) STORED,
  `ativo` tinyint(1) NOT NULL DEFAULT '1',
  `cpf_proprietario` char(11) NOT NULL,
  PRIMARY KEY (`placa`),
  KEY `cpf_proprietario` (`cpf_proprietario`),
  CONSTRAINT `veiculo_ibfk_1` FOREIGN KEY (`cpf_proprietario`) REFERENCES `proprietario` (`cpf`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `veiculo`
--

LOCK TABLES `veiculo` WRITE;
/*!40000 ALTER TABLE `veiculo` DISABLE KEYS */;
INSERT INTO `veiculo` (`placa`, `marca`, `modelo`, `ano`, `cor`, `ativo`, `cpf_proprietario`) VALUES ('ABC1234','a','b',190,'c',1,'19783934074'),('ABC1D23','volks','pego',1900,'azul',0,'19783934074'),('CJV7C32','TESTE1','TESTE1',1,'TESTE1',1,'56686481092'),('DWU4X39','VOLKS','FUSCA',1990,'VERMELHO',1,'45574286068'),('VJD2K91','TESTE2','TESTE2',2,'TESTE2',0,'56686481092'),('YNB6V27','HONDA','DENNER',1945,'AZUL',0,'07392279718');
/*!40000 ALTER TABLE `veiculo` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-12-12 20:31:50
