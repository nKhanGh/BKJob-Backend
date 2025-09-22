-- MySQL dump 10.13  Distrib 8.0.36, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: bkjob
-- ------------------------------------------------------
-- Server version	8.0.43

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
-- Table structure for table `addresses`
--

DROP TABLE IF EXISTS `addresses`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `addresses` (
  `id` binary(16) NOT NULL,
  `district` varchar(255) DEFAULT NULL,
  `province` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `addresses`
--

LOCK TABLES `addresses` WRITE;
/*!40000 ALTER TABLE `addresses` DISABLE KEYS */;
INSERT INTO `addresses` VALUES (_binary '^;\“WlLgê∑p\Ê\”tE','B√¨nh T√¢n','H·ªì Ch√≠ Minh'),(_binary '†µ“á/\œC2≥\\&Ù\’\∆\ZΩ','B√¨nh Ch√°nh','H·ªì Ch√≠ Minh'),(_binary '\Ó2´\‰∞B•é©\»\»b/\¬','B√¨nh Th·∫°nh','H·ªì Ch√≠ Minh');
/*!40000 ALTER TABLE `addresses` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `applies`
--

DROP TABLE IF EXISTS `applies`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `applies` (
  `id` binary(16) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `cover_letter` varchar(255) DEFAULT NULL,
  `cv` varchar(255) DEFAULT NULL,
  `status` enum('ACCEPTED','HIRED','INTERVIEWING','PENDING','REJECTED','REVIEWING') DEFAULT NULL,
  `job_id` binary(16) DEFAULT NULL,
  `job_seeker_id` binary(16) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKb2u5cxacbm121vv4o8hrfhyjw` (`job_id`),
  KEY `FKhf4uv8rsin2cbq0ispabu6i16` (`job_seeker_id`),
  CONSTRAINT `FKb2u5cxacbm121vv4o8hrfhyjw` FOREIGN KEY (`job_id`) REFERENCES `jobs` (`id`),
  CONSTRAINT `FKhf4uv8rsin2cbq0ispabu6i16` FOREIGN KEY (`job_seeker_id`) REFERENCES `job_seekers` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `applies`
--

LOCK TABLES `applies` WRITE;
/*!40000 ALTER TABLE `applies` DISABLE KEYS */;
INSERT INTO `applies` VALUES (_binary 'ÜW`ûgN2óÍ≥ΩêN','2025-09-20 07:10:32.738199',NULL,'2025-09-20 07:10:32.738199','T√¥i y√™u coding h√£y nh·∫≠n t√¥i','cb2a43df-2555-41bb-be51-4d14b62e2a9f_anh-conan_5.jpg','PENDING',_binary 'äÆ\—]¶F8å\rS¸Ó°ãn',_binary '\Á\Ó-\Œd<@2••bˇ)â_5');
/*!40000 ALTER TABLE `applies` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `industries`
--

DROP TABLE IF EXISTS `industries`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `industries` (
  `id` binary(16) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `icon_url` varchar(255) DEFAULT NULL,
  `is_active` bit(1) NOT NULL,
  `name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `industries`
--

LOCK TABLES `industries` WRITE;
/*!40000 ALTER TABLE `industries` DISABLE KEYS */;
INSERT INTO `industries` VALUES (_binary 'B ôQ)T@ õeA\ﬁ\œ\Î;','2025-09-20 07:04:58.457934',NULL,'2025-09-20 07:04:58.457934','IT is perfect',NULL,_binary '','IT'),(_binary 'Yˆ\ÂÇ\‡ˆN´ΩL“¨u','2025-09-21 03:06:44.714398',NULL,'2025-09-21 03:06:44.714398','software is boring',NULL,_binary '','Software Development');
/*!40000 ALTER TABLE `industries` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `job_seekers`
--

DROP TABLE IF EXISTS `job_seekers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `job_seekers` (
  `user_id` binary(16) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `bio` varchar(255) DEFAULT NULL,
  `cv` varchar(255) DEFAULT NULL,
  `dob` date DEFAULT NULL,
  `experience` varchar(255) DEFAULT NULL,
  `full_name` varchar(255) DEFAULT NULL,
  `gender` varchar(255) DEFAULT NULL,
  `job_status` enum('AVAILABLE','EMPLOYED','NOT_WORKING') DEFAULT NULL,
  `language` varchar(255) DEFAULT NULL,
  `skill` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  CONSTRAINT `FKf2dpxy39o5v22tus4bppaynyb` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `job_seekers`
--

LOCK TABLES `job_seekers` WRITE;
/*!40000 ALTER TABLE `job_seekers` DISABLE KEYS */;
INSERT INTO `job_seekers` VALUES (_binary '\Á\Ó-\Œd<@2••bˇ)â_5','2025-09-20 07:04:09.329148',NULL,'2025-09-20 07:04:09.329148','Sinh vi√™n nƒÉm cu·ªëi CNTT, th√≠ch l·∫≠p tr√¨nh backend.',NULL,'2003-09-10','2 nƒÉm th·ª±c t·∫≠p Java backend','Long Dep Trai','MALE','AVAILABLE','English, Vietnamese','Java, Spring Boot, SQL, Docker');
/*!40000 ALTER TABLE `job_seekers` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `jobs`
--

DROP TABLE IF EXISTS `jobs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `jobs` (
  `id` binary(16) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `application_deadline` date DEFAULT NULL,
  `benefits` varchar(255) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `education_required` varchar(255) DEFAULT NULL,
  `experience_required` enum('ENTRY','JUNIOR','LEAD','MID','SENIOR') DEFAULT NULL,
  `job_type` enum('CONTRACT','FREELANCE','FULL_TIME','INTERNSHIP','PART_TIME') DEFAULT NULL,
  `requirements` varchar(255) DEFAULT NULL,
  `salary_max` double DEFAULT NULL,
  `salary_min` double DEFAULT NULL,
  `skill_required` varchar(255) DEFAULT NULL,
  `status` enum('ACTIVE','CLOSED','DRAFT','PAUSED') DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `work_location` enum('HYBRID','ON_SITE','REMOTE') DEFAULT NULL,
  `industry_id` binary(16) DEFAULT NULL,
  `recruiter_id` binary(16) DEFAULT NULL,
  `address_id` binary(16) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKi7dnuv1gf4mye497dv29nuk7o` (`industry_id`),
  KEY `FKd8fvy5t8ref40fode1t1bku14` (`recruiter_id`),
  KEY `FKs2acj0bahfjlp5iuklqu4nd0c` (`address_id`),
  CONSTRAINT `FKd8fvy5t8ref40fode1t1bku14` FOREIGN KEY (`recruiter_id`) REFERENCES `recruiters` (`user_id`),
  CONSTRAINT `FKi7dnuv1gf4mye497dv29nuk7o` FOREIGN KEY (`industry_id`) REFERENCES `industries` (`id`),
  CONSTRAINT `FKs2acj0bahfjlp5iuklqu4nd0c` FOREIGN KEY (`address_id`) REFERENCES `addresses` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `jobs`
--

LOCK TABLES `jobs` WRITE;
/*!40000 ALTER TABLE `jobs` DISABLE KEYS */;
INSERT INTO `jobs` VALUES (_binary 'äÆ\—]¶F8å\rS¸Ó°ãn','2025-09-20 07:07:56.639282',NULL,'2025-09-20 07:07:56.639282','2025-12-31','L∆∞∆°ng th∆∞·ªüng h·∫•p d·∫´n, c∆° h·ªôi thƒÉng ti·∫øn','Tham gia ph√°t tri·ªÉn h·ªá th·ªëng backend cho n·ªÅn t·∫£ng tuy·ªÉn d·ª•ng','ƒê√£ t·ªët nghi·ªáp','ENTRY','FULL_TIME','Th√†nh th·∫°o GoLang',2000,1000,'GoLang','ACTIVE','GoLang Software Development','HYBRID',_binary 'B ôQ)T@ õeA\ﬁ\œ\Î;',_binary '¯˝@è\Ë\ÏM—Ç/\Ã\ﬂ*fX',_binary '^;\“WlLgê∑p\Ê\”tE'),(_binary 'öcûlä\“L»âo\◊\n1@\Ê','2025-09-20 07:08:28.576810',NULL,'2025-09-20 07:08:28.576810','2025-12-31','L∆∞∆°ng th∆∞·ªüng h·∫•p d·∫´n, c∆° h·ªôi thƒÉng ti·∫øn','Tham gia ph√°t tri·ªÉn h·ªá th·ªëng backend cho n·ªÅn t·∫£ng tuy·ªÉn d·ª•ng','ƒê√£ t·ªët nghi·ªáp','JUNIOR','PART_TIME','Th√†nh th·∫°o Python',3000,1000,'Python','ACTIVE','Python Intern','ON_SITE',_binary 'B ôQ)T@ õeA\ﬁ\œ\Î;',_binary '¯˝@è\Ë\ÏM—Ç/\Ã\ﬂ*fX',_binary '†µ“á/\œC2≥\\&Ù\’\∆\ZΩ'),(_binary 'Æ˚nÄl\‰L»≠\»4D\›\ÌN~','2025-09-20 07:08:20.974494',NULL,'2025-09-20 07:08:20.974494','2025-12-31','L∆∞∆°ng th∆∞·ªüng h·∫•p d·∫´n, c∆° h·ªôi thƒÉng ti·∫øn','Tham gia ph√°t tri·ªÉn h·ªá th·ªëng backend cho n·ªÅn t·∫£ng tuy·ªÉn d·ª•ng','ƒê√£ t·ªët nghi·ªáp','LEAD','INTERNSHIP','Th√†nh th·∫°o Java',1500,500,'Spring','ACTIVE','Java Intern','HYBRID',_binary 'B ôQ)T@ õeA\ﬁ\œ\Î;',_binary '¯˝@è\Ë\ÏM—Ç/\Ã\ﬂ*fX',_binary '\Ó2´\‰∞B•é©\»\»b/\¬'),(_binary '‘µf*Lï8@ÖR¡Ω','2025-09-21 05:10:55.940684',NULL,'2025-09-21 05:10:55.940684','2025-12-31','L∆∞∆°ng th∆∞·ªüng h·∫•p d·∫´n, c∆° h·ªôi thƒÉng ti·∫øn','Tham gia ph√°t tri·ªÉn h·ªá th·ªëng backend cho n·ªÅn t·∫£ng tuy·ªÉn d·ª•ng','ƒê√£ t·ªët nghi·ªáp','JUNIOR','CONTRACT','Th√†nh th·∫°o Python',1800,800,'Python','ACTIVE','Intern Software Developmer','REMOTE',_binary 'Yˆ\ÂÇ\‡ˆN´ΩL“¨u',_binary 'HMn<uxMUºxäE´\Í\⁄',_binary '^;\“WlLgê∑p\Ê\”tE');
/*!40000 ALTER TABLE `jobs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `recruiters`
--

DROP TABLE IF EXISTS `recruiters`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `recruiters` (
  `user_id` binary(16) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `address` varchar(255) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  CONSTRAINT `FK1edjvp9udx35rophqr7imremb` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `recruiters`
--

LOCK TABLES `recruiters` WRITE;
/*!40000 ALTER TABLE `recruiters` DISABLE KEYS */;
INSERT INTO `recruiters` VALUES (_binary 'HMn<uxMUºxäE´\Í\⁄','2025-09-21 03:05:16.795625',NULL,'2025-09-21 03:05:16.795625','HCM City','C√¥ng ty top 1 server','NAB CTY TOI YEU'),(_binary '¯˝@è\Ë\ÏM—Ç/\Ã\ﬂ*fX','2025-09-20 07:04:01.880199',NULL,'2025-09-20 07:04:01.880199','HCM City','C√¥ng ty d·ªèm','ABC Company');
/*!40000 ALTER TABLE `recruiters` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `saves`
--

DROP TABLE IF EXISTS `saves`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `saves` (
  `id` binary(16) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `job_id` binary(16) DEFAULT NULL,
  `job_seeker_id` binary(16) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKh1p2kddd6ahjgkpkvha9s4u` (`job_id`),
  KEY `FKcj81k6u9x8v6vct90ams5slkx` (`job_seeker_id`),
  CONSTRAINT `FKcj81k6u9x8v6vct90ams5slkx` FOREIGN KEY (`job_seeker_id`) REFERENCES `job_seekers` (`user_id`),
  CONSTRAINT `FKh1p2kddd6ahjgkpkvha9s4u` FOREIGN KEY (`job_id`) REFERENCES `jobs` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `saves`
--

LOCK TABLES `saves` WRITE;
/*!40000 ALTER TABLE `saves` DISABLE KEYS */;
/*!40000 ALTER TABLE `saves` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` binary(16) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `avatar_url` varchar(255) DEFAULT NULL,
  `email` varchar(255) NOT NULL,
  `password` varchar(255) DEFAULT NULL,
  `phone_number` varchar(255) DEFAULT NULL,
  `status` enum('ACTIVE','INACTIVE','PENDING') DEFAULT NULL,
  `type` enum('JOB_SEEKER','RECRUITER') DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`),
  UNIQUE KEY `UK9q63snka3mdh91as4io72espi` (`phone_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (_binary 'HMn<uxMUºxäE´\Í\⁄','2025-09-21 03:04:24.988273',NULL,'2025-09-21 03:05:16.804890','https://f003.backblazeb2.com/file/tiktokImages14102005/default_avatar.jpg','c@gmail.com','$2a$10$0cb2K3XL0HmxhsmASrCA/e/KFx6x98fJz2OsSZRj2BI9JeUViKBym','0123456798','ACTIVE','RECRUITER'),(_binary '\Á\Ó-\Œd<@2••bˇ)â_5','2025-09-20 07:03:28.157488',NULL,'2025-09-20 07:04:09.333444','https://f003.backblazeb2.com/file/tiktokImages14102005/default_avatar.jpg','b@gmail.com','$2a$10$YNuMST6Jkp8AY8TfRtk1QOiKu4ndELWfc7KuBCcFqvPmU2ALpBkdS','0123456788','ACTIVE','JOB_SEEKER'),(_binary '¯˝@è\Ë\ÏM—Ç/\Ã\ﬂ*fX','2025-09-20 07:00:48.268950',NULL,'2025-09-20 07:04:01.888402','https://f003.backblazeb2.com/file/tiktokImages14102005/default_avatar.jpg','a@gmail.com','$2a$10$K59RfcTb5rQlM69KN/AmQOlY2XibmyBjo.Bms0FRqL6D9jnfDlJpG','0123456789','ACTIVE','RECRUITER');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-09-22 23:34:29
