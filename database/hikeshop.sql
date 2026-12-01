-- HikeShop - respaldo de la base de datos (estructura + datos)
-- Importar en MySQL Workbench o phpMyAdmin, o: mysql -u root -p < hikeshop.sql
-- Contraseñas guardadas con BCrypt. Usuarios de prueba en el README.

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

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `hikeshop` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ ;

USE `hikeshop`;
DROP TABLE IF EXISTS `boleta`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `boleta` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cupon` varchar(20) DEFAULT NULL,
  `descuento` int NOT NULL,
  `fecha` datetime(6) NOT NULL,
  `subtotal` int NOT NULL,
  `total` int NOT NULL,
  `usuario_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK62vn7tni2jyc0y0xv0ewyb6sj` (`usuario_id`),
  CONSTRAINT `FK62vn7tni2jyc0y0xv0ewyb6sj` FOREIGN KEY (`usuario_id`) REFERENCES `usuario` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `boleta` WRITE;
/*!40000 ALTER TABLE `boleta` DISABLE KEYS */;
/*!40000 ALTER TABLE `boleta` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `categoria`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categoria` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `descripcion` varchar(300) DEFAULT NULL,
  `icono` varchar(50) DEFAULT NULL,
  `nombre` varchar(50) NOT NULL,
  `resumen` varchar(200) DEFAULT NULL,
  `slug` varchar(50) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK35t4wyxqrevf09uwx9e9p6o75` (`nombre`),
  UNIQUE KEY `UK19ehowlhe18r6jvt2xime3llf` (`slug`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `categoria` WRITE;
/*!40000 ALTER TABLE `categoria` DISABLE KEYS */;
INSERT INTO `categoria` VALUES (1,'Zapatillas de trekking, botas de montaña y sandalias para cada tipo de terreno.','bi-person-walking','Calzado','Zapatillas de trekking, botas de montaña y sandalias.','calzado'),(2,'Pantalones, chaquetas, primeras capas, polares y accesorios para vestirte por capas.','bi-thermometer-snow','Vestuario','Pantalones, chaquetas, primeras capas, polares y guantes.','vestuario'),(3,'Carpas, sacos de dormir, colchonetas, termos y cocinillas para tus noches en la montaña.','bi-tree-fill','Camping','Carpas, sacos de dormir, colchonetas, termos y cocinillas.','camping'),(4,'Mochilas, bastones, linternas frontales e hidratacion para salir preparado al cerro.','bi-backpack2-fill','Equipamiento','Mochilas, bastones, linternas frontales e hidratacion.','equipamiento');
/*!40000 ALTER TABLE `categoria` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `detalle_boleta`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `detalle_boleta` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cantidad` int NOT NULL,
  `precio_unitario` int NOT NULL,
  `subtotal` int NOT NULL,
  `boleta_id` bigint NOT NULL,
  `producto_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK6ao8lmippvqnncrgwnfjjch18` (`boleta_id`),
  KEY `FKht1rfy8yukwexahhcscksj5ri` (`producto_id`),
  CONSTRAINT `FK6ao8lmippvqnncrgwnfjjch18` FOREIGN KEY (`boleta_id`) REFERENCES `boleta` (`id`),
  CONSTRAINT `FKht1rfy8yukwexahhcscksj5ri` FOREIGN KEY (`producto_id`) REFERENCES `producto` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `detalle_boleta` WRITE;
/*!40000 ALTER TABLE `detalle_boleta` DISABLE KEYS */;
/*!40000 ALTER TABLE `detalle_boleta` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `producto`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `producto` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `codigo` varchar(20) NOT NULL,
  `descripcion` varchar(500) DEFAULT NULL,
  `imagen` varchar(500) DEFAULT NULL,
  `nombre` varchar(100) NOT NULL,
  `precio` int NOT NULL,
  `stock` int NOT NULL,
  `stock_critico` int NOT NULL,
  `tipo` varchar(50) NOT NULL,
  `categoria_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKkxdt4u9c4w6vveo7ylph4pd09` (`codigo`),
  KEY `FKodqr7965ok9rwquj1utiamt0m` (`categoria_id`),
  CONSTRAINT `FKodqr7965ok9rwquj1utiamt0m` FOREIGN KEY (`categoria_id`) REFERENCES `categoria` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `producto` WRITE;
/*!40000 ALTER TABLE `producto` DISABLE KEYS */;
INSERT INTO `producto` VALUES (1,'CAL001','Zapatilla de trekking liviana con membrana Gore-Tex impermeable y suela Contagrip que agarra bien en roca y tierra suelta. Ideal para salidas de dia y travesias cortas.','img/productos/CAL001.jpg','Zapatilla Salomon X Ultra 5 GTX',159990,14,4,'Zapatilla de Trekking',1),(2,'CAL002','Un clasico del trekking: comoda desde el primer uso, con membrana impermeable, puntera reforzada y suela Vibram para senderos de todo tipo.','img/productos/CAL002.jpg','Zapatilla Merrell Moab 3 Waterproof',119990,18,5,'Zapatilla de Trekking',1),(3,'CAL003','Zapatilla de trail running precisa y estable, pensada para terreno tecnico, pedreros y bajadas rapidas en la montaña.','img/productos/CAL003.jpg','Zapatilla La Sportiva Bushido III',149990,9,3,'Zapatilla de Trail Running',1),(4,'CAL004','Bota de caña media con Gore-Tex, gran soporte de tobillo y suela Vibram. Pensada para travesias de varios dias cargando mochila.','img/productos/CAL004.jpg','Bota Lowa Renegade EVO GTX Mid',219990,7,2,'Bota de Trekking',1),(5,'CAL005','Bota tecnica de alta montaña, aislada y compatible con crampones automaticos. Para ascensiones en nieve y hielo sobre los 4.000 metros.','img/productos/CAL005.jpg','Bota Scarpa Mont Blanc Pro GTX',469990,2,2,'Bota de Alta Montaña',1),(6,'CAL006','Bota de trekking impermeable de cuero y malla, con buena amortiguacion y precio accesible para quienes se inician en el cerro.','img/productos/CAL006.jpg','Bota Columbia Newton Ridge Plus II WP',89990,16,4,'Bota de Trekking',1),(7,'CAL007','Sandalia de secado rapido con correas ajustables, perfecta para cruzar rios y descansar los pies en el campamento.','img/productos/CAL007.jpg','Sandalia Teva Hurricane XLT2',54990,20,5,'Sandalia Outdoor',1),(8,'VES001','Pantalon desmontable que se convierte en short, de secado rapido y con proteccion solar UPF 50. Muy practico para los dias de calor en el cerro.','img/productos/VES001.jpg','Pantalon Columbia Silver Ridge Utility Convertible',54990,22,6,'Pantalon',2),(9,'VES002','Pantalon de trekking elasticado y resistente a la abrasion, con tratamiento repelente al agua y bolsillos con cierre.','img/productos/VES002.jpg','Pantalon The North Face Basin Convertible',69990,15,4,'Pantalon',2),(10,'VES003','Chaqueta impermeable y respirable de tres capas, con capucha ajustable y ventilaciones bajo los brazos. Tu escudo contra la lluvia y el viento.','img/productos/VES003.jpg','Chaqueta Patagonia Torrentshell 3L',159990,10,3,'Chaqueta Impermeable',2),(11,'VES004','Chaqueta con aislamiento sintetico que abriga incluso humeda. Liviana y compresible, cabe en un bolsillo de la mochila.','img/productos/VES004.jpg','Chaqueta The North Face ThermoBall',179990,8,2,'Chaqueta Aislante',2),(12,'VES005','Polar de abrigo intermedio, suave y transpirable. Funciona como segunda capa en la montaña o como chaqueta liviana en la ciudad.','img/productos/VES005.jpg','Polar Lippi Paicavi Therm-Pro',49990,19,5,'Polar',2),(13,'VES006','Polera termica de manga larga en lana merino: regula la temperatura, seca rapido y no guarda olores despues de varios dias de uso.','img/productos/VES006.jpg','Primera Capa Icebreaker 200 Oasis Merino',79990,12,3,'Primera Capa',2),(14,'VES007','Calcetines de lana merino con amortiguacion media, pensados para evitar ampollas en jornadas largas de caminata.','img/productos/VES007.jpg','Calcetines Darn Tough Hiker Micro Crew',24990,40,10,'Calcetines',2),(15,'VES008','Guantes softshell cortaviento con palma reforzada, ideales para usar bastones, hacer trepadas cortas y enfrentar mañanas frias.','img/productos/VES008.jpg','Guantes Black Diamond Midweight Softshell',34990,3,3,'Guantes',2),(16,'CAM001','Carpa ultraliviana para dos personas, de doble pared y montaje rapido. Dos puertas y dos absides para guardar mochilas y botas.','img/productos/CAM001.jpg','Carpa MSR Hubba Hubba LT 2',449990,4,2,'Carpa',3),(17,'CAM002','Carpa familiar para cuatro personas, facil de armar y con buena ventilacion. Ideal para acampar en zonas habilitadas.','img/productos/CAM002.jpg','Carpa Coleman Sundome 4 Personas',99990,11,3,'Carpa',3),(18,'CAM003','Carpa liviana para dos personas con muy buena relacion entre precio y peso. Buena opcion para tus primeras travesias.','img/productos/CAM003.jpg','Carpa Naturehike Cloud Up UL 2',139990,6,2,'Carpa',3),(19,'CAM004','Saco de dormir tipo momia con relleno sintetico y temperatura de confort cercana a los 0 °C. Para noches frias de primavera y verano en la cordillera.','img/productos/CAM004.jpg','Saco de Dormir Marmot Trestles Elite Eco 20',129990,9,3,'Saco de Dormir',3),(20,'CAM005','Colchoneta inflable ultraliviana con alto aislamiento del suelo. Se guarda del tamaño de una botella y mejora mucho el descanso.','img/productos/CAM005.jpg','Colchoneta Therm-a-Rest NeoAir XLite NXT',219990,5,2,'Colchoneta',3),(21,'CAM006','Termo de acero inoxidable que mantiene el agua caliente por horas. El compañero infaltable para el mate o el cafe en la cumbre.','img/productos/CAM006.jpg','Termo Stanley Classic 1 Litro',44990,25,6,'Termo',3),(22,'CAM007','Botella termica de boca ancha que mantiene tus bebidas frias o calientes durante todo el dia y es facil de rellenar.','img/productos/CAM007.jpg','Termo Hydro Flask 32 oz Wide Mouth',49990,18,5,'Termo',3),(23,'CAM008','Sistema de coccion compacto que hierve medio litro de agua en pocos minutos. Incluye olla aislada y encendido piezoelectrico.','img/productos/CAM008.jpg','Cocinilla Jetboil Flash',139990,1,1,'Cocinilla',3),(24,'EQU001','Mochila de travesia de 65 litros con espaldar ventilado Anti-Gravity, cinturon ajustable y multiples accesos. Para rutas de varios dias.','img/productos/EQU001.jpg','Mochila Osprey Atmos AG LT 65',299990,6,2,'Mochila',4),(25,'EQU002','Mochila de 50 litros ampliable a 60, con espaldar regulable y gran comodidad al cargar peso. Muy buena para circuitos como el W o el O.','img/productos/EQU002.jpg','Mochila Deuter Aircontact Core 50+10',229990,8,2,'Mochila',4),(26,'EQU003','Mochila de dia de 22 litros, liviana y ajustada al cuerpo, con porta bastones y espacio para bolsa de hidratacion.','img/productos/EQU003.jpg','Mochila Osprey Talon 22',99990,14,4,'Mochila de Dia',4),(27,'EQU004','Par de bastones telescopicos de aluminio con mangos de corcho. Reducen el impacto en las rodillas en las bajadas largas.','img/productos/EQU004.jpg','Bastones Black Diamond Trail Cork',89990,12,3,'Bastones',4),(28,'EQU005','Bastones plegables de carbono, muy livianos y rigidos, que se guardan facilmente en la mochila cuando no los necesitas.','img/productos/EQU005.jpg','Bastones Leki Makalu FX Carbon',159990,5,2,'Bastones',4),(29,'EQU006','Linterna frontal recargable de 600 lumenes con luz roja. Indispensable para partir de madrugada o volver cuando se hace de noche.','img/productos/EQU006.jpg','Linterna Frontal Petzl Actik Core',69990,20,5,'Linterna Frontal',4),(30,'EQU007','Deposito de hidratacion de 3 litros con valvula de mordida y apertura rapida. Toma agua sin detenerte ni sacarte la mochila.','img/productos/EQU007.jpg','Bolsa de Hidratacion CamelBak Crux 3L',39990,17,4,'Hidratacion',4);
/*!40000 ALTER TABLE `producto` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `apellidos` varchar(100) NOT NULL,
  `clave` varchar(100) NOT NULL,
  `comuna` varchar(100) NOT NULL,
  `correo` varchar(100) NOT NULL,
  `direccion` varchar(300) NOT NULL,
  `fecha_nacimiento` date DEFAULT NULL,
  `nombre` varchar(50) NOT NULL,
  `region` varchar(100) NOT NULL,
  `rol` enum('ADMINISTRADOR','CLIENTE','VENDEDOR') NOT NULL,
  `run` varchar(9) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK2mlfr087gb1ce55f2j87o74t` (`correo`),
  UNIQUE KEY `UKboxe2nbk8bf7qn3s3ig45xb69` (`run`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `usuario` WRITE;
/*!40000 ALTER TABLE `usuario` DISABLE KEYS */;
INSERT INTO `usuario` VALUES (1,_binary '','Mallada','$2a$10$0nkzLTas2d0cbd/RS3CUauyHdVskmxbGsZcRW6qR7nReZdQLsEBDu','Providencia','pipemallada@duoc.cl','Av. Providencia 2150',NULL,'Luis Felipe','Región Metropolitana','ADMINISTRADOR','190110222'),(2,_binary '','Soto Vera','$2a$10$7jJ9uXjHHV5bcyi6z5zTXeXu4XYrKHRRnVmZ5ng1v8o9lnVrUSjoS','Providencia','vendedor@duoc.cl','Av. Providencia 2150',NULL,'Victor','Región Metropolitana','VENDEDOR','111111111'),(3,_binary '','Rojas Soto','$2a$10$/yxbxTLCyqFQv8gUQY3e8.dI7WjAyyxQHOooaYg0A80uLj4qdlTw.','Providencia','cliente@gmail.com','Av. Providencia 2150',NULL,'Camila','Región Metropolitana','CLIENTE','212345679');
/*!40000 ALTER TABLE `usuario` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

