-- MySQL dump 10.13  Distrib 8.0.40, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: yyky
-- ------------------------------------------------------
-- Server version	8.0.37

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
-- Table structure for table `ach_achievement`
--

DROP TABLE IF EXISTS `ach_achievement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ach_achievement` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `code` varchar(64) DEFAULT NULL,
  `type` varchar(32) NOT NULL,
  `title` varchar(255) NOT NULL,
  `status` varchar(32) NOT NULL DEFAULT 'draft',
  `project_id` bigint DEFAULT NULL,
  `project_code` varchar(64) DEFAULT NULL,
  `project_name` varchar(200) DEFAULT NULL,
  `department` varchar(64) DEFAULT NULL,
  `creator` varchar(64) DEFAULT NULL,
  `author` varchar(128) DEFAULT NULL,
  `corresponding_author` varchar(128) DEFAULT NULL,
  `co_authors` text,
  `journal_name` varchar(200) DEFAULT NULL,
  `journal_zone` varchar(32) DEFAULT NULL,
  `impact_factor` decimal(8,2) DEFAULT NULL,
  `publish_date` date DEFAULT NULL,
  `doi` varchar(128) DEFAULT NULL,
  `patent_type` varchar(32) DEFAULT NULL,
  `patent_number` varchar(128) DEFAULT NULL,
  `inventor` varchar(255) DEFAULT NULL,
  `patent_holder` varchar(255) DEFAULT NULL,
  `application_date` date DEFAULT NULL,
  `authorization_date` date DEFAULT NULL,
  `patent_status` varchar(32) DEFAULT NULL,
  `book_type` varchar(32) DEFAULT NULL,
  `publisher` varchar(200) DEFAULT NULL,
  `isbn` varchar(64) DEFAULT NULL,
  `word_count` decimal(10,2) DEFAULT NULL,
  `award_name` varchar(200) DEFAULT NULL,
  `award_level` varchar(64) DEFAULT NULL,
  `award_grade` varchar(64) DEFAULT NULL,
  `awardee` varchar(255) DEFAULT NULL,
  `award_organization` varchar(200) DEFAULT NULL,
  `award_date` date DEFAULT NULL,
  `certificate_number` varchar(128) DEFAULT NULL,
  `transformation_type` varchar(32) DEFAULT NULL,
  `transformation_result` varchar(200) DEFAULT NULL,
  `partner_organization` varchar(200) DEFAULT NULL,
  `principal` varchar(64) DEFAULT NULL,
  `transformation_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `contract_date` date DEFAULT NULL,
  `transformation_status` varchar(32) DEFAULT NULL,
  `abstract_text` text,
  `remark` text,
  `submit_time` datetime DEFAULT NULL,
  `reviewer` varchar(64) DEFAULT NULL,
  `review_time` datetime DEFAULT NULL,
  `review_comment` text,
  `approve_time` datetime DEFAULT NULL,
  `archive_time` datetime DEFAULT NULL,
  `archived_by` varchar(64) DEFAULT NULL,
  `created_by` varchar(64) DEFAULT NULL,
  `updated_by` varchar(64) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ach_achievement_code` (`code`),
  KEY `idx_ach_achievement_type` (`type`),
  KEY `idx_ach_achievement_status` (`status`),
  KEY `idx_ach_achievement_project` (`project_id`),
  KEY `idx_ach_achievement_department` (`department`),
  KEY `idx_ach_achievement_created` (`created_at`),
  CONSTRAINT `fk_ach_achievement_project` FOREIGN KEY (`project_id`) REFERENCES `proj_project` (`id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Achievement main table';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ach_achievement`
--

LOCK TABLES `ach_achievement` WRITE;
/*!40000 ALTER TABLE `ach_achievement` DISABLE KEYS */;
/*!40000 ALTER TABLE `ach_achievement` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ach_achievement_attachment`
--

DROP TABLE IF EXISTS `ach_achievement_attachment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ach_achievement_attachment` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `achievement_id` bigint DEFAULT NULL,
  `file_name` varchar(255) NOT NULL,
  `file_size` bigint DEFAULT NULL,
  `storage_path` varchar(500) NOT NULL,
  `uploader` varchar(64) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_ach_achievement_attachment_achievement` (`achievement_id`),
  CONSTRAINT `fk_ach_achievement_attachment_achievement` FOREIGN KEY (`achievement_id`) REFERENCES `ach_achievement` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Achievement attachments';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ach_achievement_attachment`
--

LOCK TABLES `ach_achievement_attachment` WRITE;
/*!40000 ALTER TABLE `ach_achievement_attachment` DISABLE KEYS */;
/*!40000 ALTER TABLE `ach_achievement_attachment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ach_achievement_project`
--

DROP TABLE IF EXISTS `ach_achievement_project`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ach_achievement_project` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `achievement_id` bigint NOT NULL,
  `project_id` bigint NOT NULL,
  `project_code` varchar(64) DEFAULT NULL,
  `project_name` varchar(200) DEFAULT NULL,
  `department` varchar(64) DEFAULT NULL,
  `relation_type` varchar(16) DEFAULT 'related',
  `created_by` varchar(64) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ach_achievement_project` (`achievement_id`,`project_id`),
  KEY `idx_ach_achievement_project_achievement` (`achievement_id`),
  KEY `idx_ach_achievement_project_project` (`project_id`),
  CONSTRAINT `fk_ach_achievement_project_achievement` FOREIGN KEY (`achievement_id`) REFERENCES `ach_achievement` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_ach_achievement_project_project` FOREIGN KEY (`project_id`) REFERENCES `proj_project` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Achievement-project relation';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ach_achievement_project`
--

LOCK TABLES `ach_achievement_project` WRITE;
/*!40000 ALTER TABLE `ach_achievement_project` DISABLE KEYS */;
/*!40000 ALTER TABLE `ach_achievement_project` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ach_achievement_review`
--

DROP TABLE IF EXISTS `ach_achievement_review`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ach_achievement_review` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `achievement_id` bigint NOT NULL,
  `review_stage` varchar(32) DEFAULT NULL,
  `reviewer` varchar(64) DEFAULT NULL,
  `reviewer_role` varchar(32) DEFAULT NULL,
  `result` varchar(32) NOT NULL,
  `comment` text,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_ach_achievement_review_achievement` (`achievement_id`),
  KEY `idx_ach_achievement_review_created` (`created_at`),
  CONSTRAINT `fk_ach_achievement_review_achievement` FOREIGN KEY (`achievement_id`) REFERENCES `ach_achievement` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Achievement review history';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ach_achievement_review`
--

LOCK TABLES `ach_achievement_review` WRITE;
/*!40000 ALTER TABLE `ach_achievement_review` DISABLE KEYS */;
/*!40000 ALTER TABLE `ach_achievement_review` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `eth_application`
--

DROP TABLE IF EXISTS `eth_application`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `eth_application` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `application_no` varchar(64) NOT NULL,
  `project_id` bigint DEFAULT NULL,
  `project_no` varchar(64) DEFAULT NULL,
  `project_name` varchar(200) NOT NULL,
  `applicant` varchar(64) DEFAULT NULL,
  `leader` varchar(64) DEFAULT NULL,
  `department` varchar(64) DEFAULT NULL,
  `review_type` varchar(32) DEFAULT NULL,
  `research_type` varchar(32) DEFAULT NULL,
  `status` varchar(32) NOT NULL DEFAULT 'draft',
  `assign_status` varchar(32) NOT NULL DEFAULT 'pending',
  `review_method` varchar(32) DEFAULT NULL,
  `risk_level` varchar(16) DEFAULT NULL,
  `need_decision` tinyint(1) DEFAULT '1',
  `is_urgent` tinyint(1) DEFAULT '0',
  `urgent_reason` text,
  `phone` varchar(20) DEFAULT NULL,
  `email` varchar(128) DEFAULT NULL,
  `start_date` date DEFAULT NULL,
  `end_date` date DEFAULT NULL,
  `purpose` text,
  `background` text,
  `method` text,
  `subjects` text,
  `sample_size` varchar(64) DEFAULT NULL,
  `duration` varchar(64) DEFAULT NULL,
  `primary_endpoint` text,
  `secondary_endpoint` text,
  `risks` text,
  `risk_measures` text,
  `benefits` text,
  `consent_process` text,
  `privacy_measures` text,
  `compensation` text,
  `has_conflict` tinyint(1) DEFAULT '0',
  `conflict_detail` text,
  `files_json` longtext,
  `assigned_reviewer_ids_json` longtext,
  `assigned_reviewer_names_json` longtext,
  `apply_date` date DEFAULT NULL,
  `precheck_date` date DEFAULT NULL,
  `review_date` date DEFAULT NULL,
  `approved_date` date DEFAULT NULL,
  `rejected_date` date DEFAULT NULL,
  `revision_date` date DEFAULT NULL,
  `remark` text,
  `created_by` varchar(64) DEFAULT NULL,
  `updated_by` varchar(64) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_eth_application_no` (`application_no`),
  KEY `idx_eth_application_project_id` (`project_id`),
  KEY `idx_eth_application_status` (`status`),
  KEY `idx_eth_application_assign_status` (`assign_status`),
  KEY `idx_eth_application_apply_date` (`apply_date`),
  KEY `idx_eth_application_department` (`department`),
  CONSTRAINT `fk_eth_application_project` FOREIGN KEY (`project_id`) REFERENCES `proj_project` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=38 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Ethics application';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `eth_application`
--

LOCK TABLES `eth_application` WRITE;
/*!40000 ALTER TABLE `eth_application` DISABLE KEYS */;
INSERT INTO `eth_application` VALUES (17,'ETH202603240001',42,'TMP1777307112928','112','科研人员','科研人员','心内科','initial','clinical','approved','assigned','expedited','low',1,0,NULL,'13800000000','researcher@example.com',NULL,NULL,'运行走查','运行走查','接口测试','无创数据',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,'[]','[8]','[\"伦理委员\"]','2026-03-24','2026-03-24','2026-03-24','2026-03-24',NULL,NULL,NULL,'researcher','ethicschair','2026-03-24 03:14:17','2026-05-09 11:27:46');
/*!40000 ALTER TABLE `eth_application` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `eth_application_file`
--

DROP TABLE IF EXISTS `eth_application_file`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `eth_application_file` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `application_id` bigint DEFAULT NULL,
  `file_type` varchar(64) DEFAULT NULL,
  `file_name` varchar(255) NOT NULL,
  `file_url` varchar(500) NOT NULL,
  `file_size` bigint DEFAULT NULL,
  `uploader` varchar(64) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_eth_application_file_application_id` (`application_id`),
  CONSTRAINT `fk_eth_application_file_application` FOREIGN KEY (`application_id`) REFERENCES `eth_application` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Ethics application attachments';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `eth_application_file`
--

LOCK TABLES `eth_application_file` WRITE;
/*!40000 ALTER TABLE `eth_application_file` DISABLE KEYS */;
/*!40000 ALTER TABLE `eth_application_file` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `eth_archive`
--

DROP TABLE IF EXISTS `eth_archive`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `eth_archive` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `application_id` bigint NOT NULL,
  `archive_no` varchar(64) NOT NULL,
  `status` varchar(16) NOT NULL DEFAULT 'ongoing',
  `archive_type` varchar(32) DEFAULT NULL,
  `archive_date` date DEFAULT NULL,
  `archive_remark` text,
  `documents_json` longtext,
  `timeline_json` longtext,
  `created_by` varchar(64) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_eth_archive_no` (`archive_no`),
  UNIQUE KEY `uk_eth_archive_application_id` (`application_id`),
  KEY `idx_eth_archive_status` (`status`),
  CONSTRAINT `fk_eth_archive_application` FOREIGN KEY (`application_id`) REFERENCES `eth_application` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=44 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Ethics archive';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `eth_archive`
--

LOCK TABLES `eth_archive` WRITE;
/*!40000 ALTER TABLE `eth_archive` DISABLE KEYS */;
INSERT INTO `eth_archive` VALUES (27,17,'ARC202603240001','completed','ongoing',NULL,NULL,'[{\"name\":\"伦理审查决议_ETH202603240001.txt\",\"type\":\"decision\",\"category\":\"decision\",\"url\":\"\",\"uploadTime\":\"2026-03-24 03:14:18\",\"uploader\":\"伦理主任\"},{\"name\":\"伦理批件_CERT202603240001.txt\",\"type\":\"certificate\",\"category\":\"certificate\",\"url\":\"\",\"uploadTime\":\"2026-03-24\",\"uploader\":\"伦理主任\"}]','[{\"time\":\"2026-03-24\",\"type\":\"primary\",\"title\":\"提交伦理申请\",\"content\":\"申请编号：ETH202603240001\",\"operator\":\"科研人员\"},{\"time\":\"2026-03-24\",\"type\":\"info\",\"title\":\"形式预审\",\"content\":\"完成形式预审\",\"operator\":\"伦理秘书\"},{\"time\":\"2026-03-24\",\"type\":\"warning\",\"title\":\"伦理评审\",\"content\":\"委员完成评审\",\"operator\":\"伦理委员\"},{\"time\":\"2026-03-24 03:14:18\",\"type\":\"success\",\"title\":\"审查决议\",\"content\":\"决议结果：approved\",\"operator\":\"伦理主任\"},{\"time\":\"2026-03-24\",\"type\":\"success\",\"title\":\"生成伦理批件\",\"content\":\"批件编号：CERT202603240001\",\"operator\":\"伦理主任\"}]','researcher','2026-03-24 03:14:17','2026-03-24 03:14:18');
/*!40000 ALTER TABLE `eth_archive` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `eth_certificate`
--

DROP TABLE IF EXISTS `eth_certificate`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `eth_certificate` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `application_id` bigint NOT NULL,
  `decision_id` bigint DEFAULT NULL,
  `certificate_no` varchar(64) NOT NULL,
  `status` varchar(16) NOT NULL DEFAULT 'valid',
  `valid_until` date DEFAULT NULL,
  `approval_date` date DEFAULT NULL,
  `remark` text,
  `revoke_reason` varchar(64) DEFAULT NULL,
  `revoke_description` text,
  `revoke_time` datetime DEFAULT NULL,
  `chairman` varchar(64) DEFAULT NULL,
  `created_by` varchar(64) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_eth_certificate_no` (`certificate_no`),
  UNIQUE KEY `uk_eth_certificate_application_id` (`application_id`),
  KEY `idx_eth_certificate_decision_id` (`decision_id`),
  KEY `idx_eth_certificate_status` (`status`),
  CONSTRAINT `fk_eth_certificate_application` FOREIGN KEY (`application_id`) REFERENCES `eth_application` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_eth_certificate_decision` FOREIGN KEY (`decision_id`) REFERENCES `eth_decision` (`id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Ethics certificate';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `eth_certificate`
--

LOCK TABLES `eth_certificate` WRITE;
/*!40000 ALTER TABLE `eth_certificate` DISABLE KEYS */;
INSERT INTO `eth_certificate` VALUES (3,17,14,'CERT202603240001','valid','2027-03-24','2026-03-24','独立伦理申请批件',NULL,NULL,NULL,'伦理主任','ethicschair','2026-03-24 03:14:18','2026-03-24 03:14:18');
/*!40000 ALTER TABLE `eth_certificate` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `eth_decision`
--

DROP TABLE IF EXISTS `eth_decision`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `eth_decision` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `application_id` bigint NOT NULL,
  `status` varchar(32) NOT NULL DEFAULT 'pending',
  `comment` text,
  `conditions` text,
  `reject_reason` text,
  `valid_until` date DEFAULT NULL,
  `decision_by` varchar(64) DEFAULT NULL,
  `decision_time` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_eth_decision_application_id` (`application_id`),
  KEY `idx_eth_decision_status` (`status`),
  CONSTRAINT `fk_eth_decision_application` FOREIGN KEY (`application_id`) REFERENCES `eth_application` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Ethics final decision';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `eth_decision`
--

LOCK TABLES `eth_decision` WRITE;
/*!40000 ALTER TABLE `eth_decision` DISABLE KEYS */;
INSERT INTO `eth_decision` VALUES (14,17,'approved','主任批准',NULL,NULL,'2027-03-24','伦理主任','2026-03-24 03:14:18','2026-03-24 03:14:17','2026-03-24 03:14:18');
/*!40000 ALTER TABLE `eth_decision` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `eth_precheck_record`
--

DROP TABLE IF EXISTS `eth_precheck_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `eth_precheck_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `application_id` bigint NOT NULL,
  `result` varchar(32) NOT NULL,
  `comment` text,
  `supplement_list` text,
  `check_items_json` longtext,
  `risk_level` varchar(16) DEFAULT NULL,
  `review_method` varchar(32) DEFAULT NULL,
  `method_reason` text,
  `need_decision` tinyint(1) DEFAULT NULL,
  `is_first_review` tinyint(1) DEFAULT NULL,
  `operator` varchar(64) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_eth_precheck_record_application_id` (`application_id`),
  CONSTRAINT `fk_eth_precheck_record_application` FOREIGN KEY (`application_id`) REFERENCES `eth_application` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Ethics precheck history';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `eth_precheck_record`
--

LOCK TABLES `eth_precheck_record` WRITE;
/*!40000 ALTER TABLE `eth_precheck_record` DISABLE KEYS */;
INSERT INTO `eth_precheck_record` VALUES (20,17,'passed','独立伦理申请预审通过',NULL,NULL,'low','expedited',NULL,1,NULL,'伦理秘书','2026-03-24 03:14:17');
/*!40000 ALTER TABLE `eth_precheck_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `eth_review_task`
--

DROP TABLE IF EXISTS `eth_review_task`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `eth_review_task` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `application_id` bigint NOT NULL,
  `reviewer_id` bigint DEFAULT NULL,
  `reviewer_name` varchar(64) DEFAULT NULL,
  `reviewer_role` varchar(32) DEFAULT NULL,
  `review_method` varchar(32) DEFAULT NULL,
  `status` varchar(32) NOT NULL DEFAULT 'pending',
  `meeting_id` bigint DEFAULT NULL,
  `deadline` date DEFAULT NULL,
  `remark` text,
  `draft_suggestion` varchar(32) DEFAULT NULL,
  `draft_main_issues` text,
  `draft_modification_suggestions` text,
  `draft_opinion` text,
  `draft_review_points_json` longtext,
  `suggestion` varchar(32) DEFAULT NULL,
  `main_issues` text,
  `modification_suggestions` text,
  `opinion` text,
  `review_points_json` longtext,
  `submit_time` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_eth_review_task_application_id` (`application_id`),
  KEY `idx_eth_review_task_reviewer_id` (`reviewer_id`),
  KEY `idx_eth_review_task_status` (`status`),
  CONSTRAINT `fk_eth_review_task_application` FOREIGN KEY (`application_id`) REFERENCES `eth_application` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Ethics review task';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `eth_review_task`
--

LOCK TABLES `eth_review_task` WRITE;
/*!40000 ALTER TABLE `eth_review_task` DISABLE KEYS */;
INSERT INTO `eth_review_task` VALUES (13,17,8,'伦理委员','expedited','expedited','submitted',NULL,NULL,'独立伦理申请分配',NULL,NULL,NULL,NULL,NULL,'approve','无','无','委员同意',NULL,'2026-03-24 03:14:18','2026-03-24 03:14:17','2026-03-24 03:14:18');
/*!40000 ALTER TABLE `eth_review_task` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `fund_arrival`
--

DROP TABLE IF EXISTS `fund_arrival`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `fund_arrival` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `arrival_code` varchar(64) NOT NULL,
  `project_id` bigint NOT NULL,
  `project_name` varchar(200) NOT NULL,
  `department` varchar(64) DEFAULT NULL,
  `fund_source` varchar(32) DEFAULT NULL,
  `amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `confirmed_amount` decimal(12,2) DEFAULT NULL,
  `arrival_date` date DEFAULT NULL,
  `voucher_no` varchar(64) DEFAULT NULL,
  `batch` varchar(64) DEFAULT NULL,
  `payer_unit` varchar(128) DEFAULT NULL,
  `status` varchar(32) NOT NULL DEFAULT 'pending',
  `confirm_remark` text,
  `confirm_time` datetime DEFAULT NULL,
  `created_by` varchar(64) DEFAULT NULL,
  `updated_by` varchar(64) DEFAULT NULL,
  `remark` text,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_fund_arrival_code` (`arrival_code`),
  KEY `idx_fund_arrival_project` (`project_id`),
  KEY `idx_fund_arrival_status` (`status`),
  KEY `idx_fund_arrival_date` (`arrival_date`),
  CONSTRAINT `fk_fund_arrival_project` FOREIGN KEY (`project_id`) REFERENCES `proj_project` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Fund arrival records';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `fund_arrival`
--

LOCK TABLES `fund_arrival` WRITE;
/*!40000 ALTER TABLE `fund_arrival` DISABLE KEYS */;
INSERT INTO `fund_arrival` VALUES (1,'DZ20260428042',42,'112','心内科','hospital',3.00,3.00,'2026-04-28','PZ20260428042','1','项目财务部','confirmed','Synced from project.received','2026-04-28 09:00:00','manager','manager','Synced from project module','2026-05-09 12:06:41','2026-05-11 17:31:54');
/*!40000 ALTER TABLE `fund_arrival` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `fund_budget`
--

DROP TABLE IF EXISTS `fund_budget`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `fund_budget` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `project_id` bigint NOT NULL,
  `project_code` varchar(64) DEFAULT NULL,
  `project_name` varchar(200) NOT NULL,
  `department` varchar(64) DEFAULT NULL,
  `leader` varchar(64) DEFAULT NULL,
  `year` int NOT NULL,
  `total_budget` decimal(12,2) NOT NULL DEFAULT '0.00',
  `used_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `status` varchar(32) NOT NULL DEFAULT 'draft',
  `remark` text,
  `submit_time` datetime DEFAULT NULL,
  `reviewer` varchar(64) DEFAULT NULL,
  `review_time` datetime DEFAULT NULL,
  `review_comment` text,
  `created_by` varchar(64) DEFAULT NULL,
  `updated_by` varchar(64) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_fund_budget_project` (`project_id`),
  KEY `idx_fund_budget_status` (`status`),
  KEY `idx_fund_budget_year` (`year`),
  CONSTRAINT `fk_fund_budget_project` FOREIGN KEY (`project_id`) REFERENCES `proj_project` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=35 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Fund budget main table';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `fund_budget`
--

LOCK TABLES `fund_budget` WRITE;
/*!40000 ALTER TABLE `fund_budget` DISABLE KEYS */;
INSERT INTO `fund_budget` VALUES (1,42,'TMP1777307112928','112','心内科','科研人员',2026,3.00,0.00,'approved','系统自动从项目生成',NULL,'财务人员','2026-04-28 14:52:29','1','system','finance','2026-04-28 00:36:58','2026-05-11 17:32:21');
/*!40000 ALTER TABLE `fund_budget` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `fund_budget_adjustment`
--

DROP TABLE IF EXISTS `fund_budget_adjustment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `fund_budget_adjustment` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `budget_id` bigint NOT NULL,
  `adjust_type` varchar(32) NOT NULL,
  `amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `category` varchar(32) DEFAULT NULL,
  `target_category` varchar(32) DEFAULT NULL,
  `reason` text,
  `status` varchar(32) NOT NULL DEFAULT 'pending',
  `applicant` varchar(64) DEFAULT NULL,
  `reviewer` varchar(64) DEFAULT NULL,
  `review_time` datetime DEFAULT NULL,
  `review_comment` text,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_fund_budget_adjustment_budget` (`budget_id`),
  KEY `idx_fund_budget_adjustment_status` (`status`),
  CONSTRAINT `fk_fund_budget_adjustment_budget` FOREIGN KEY (`budget_id`) REFERENCES `fund_budget` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Budget adjustment records';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `fund_budget_adjustment`
--

LOCK TABLES `fund_budget_adjustment` WRITE;
/*!40000 ALTER TABLE `fund_budget_adjustment` DISABLE KEYS */;
INSERT INTO `fund_budget_adjustment` VALUES (21,1,'increase',1.00,'other',NULL,'1','approved','财务人员','财务人员','2026-05-04 00:52:02','1','2026-04-29 05:59:00');
/*!40000 ALTER TABLE `fund_budget_adjustment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `fund_budget_item`
--

DROP TABLE IF EXISTS `fund_budget_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `fund_budget_item` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `budget_id` bigint NOT NULL,
  `category` varchar(32) NOT NULL,
  `budget_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `description` text,
  `sort_order` int NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_fund_budget_item_budget` (`budget_id`),
  CONSTRAINT `fk_fund_budget_item_budget` FOREIGN KEY (`budget_id`) REFERENCES `fund_budget` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=69 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Fund budget category items';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `fund_budget_item`
--

LOCK TABLES `fund_budget_item` WRITE;
/*!40000 ALTER TABLE `fund_budget_item` DISABLE KEYS */;
INSERT INTO `fund_budget_item` VALUES (62,1,'other',3.00,'系统自动生成',1,'2026-04-28 00:36:58');
/*!40000 ALTER TABLE `fund_budget_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `fund_reimbursement`
--

DROP TABLE IF EXISTS `fund_reimbursement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `fund_reimbursement` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `code` varchar(64) NOT NULL,
  `project_id` bigint NOT NULL,
  `project_name` varchar(200) NOT NULL,
  `department` varchar(64) DEFAULT NULL,
  `applicant` varchar(64) DEFAULT NULL,
  `category` varchar(32) DEFAULT NULL,
  `amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `expense_date` date DEFAULT NULL,
  `reason` text,
  `bank_account` varchar(64) DEFAULT NULL,
  `bank_name` varchar(128) DEFAULT NULL,
  `status` varchar(32) NOT NULL DEFAULT 'draft',
  `apply_time` datetime DEFAULT NULL,
  `approver` varchar(64) DEFAULT NULL,
  `approve_time` datetime DEFAULT NULL,
  `approve_remark` text,
  `remark` text,
  `created_by` varchar(64) DEFAULT NULL,
  `updated_by` varchar(64) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_fund_reimbursement_code` (`code`),
  KEY `idx_fund_reimbursement_project` (`project_id`),
  KEY `idx_fund_reimbursement_status` (`status`),
  KEY `idx_fund_reimbursement_apply_time` (`apply_time`),
  CONSTRAINT `fk_fund_reimbursement_project` FOREIGN KEY (`project_id`) REFERENCES `proj_project` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Fund reimbursement applications';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `fund_reimbursement`
--

LOCK TABLES `fund_reimbursement` WRITE;
/*!40000 ALTER TABLE `fund_reimbursement` DISABLE KEYS */;
/*!40000 ALTER TABLE `fund_reimbursement` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `fund_reimbursement_attachment`
--

DROP TABLE IF EXISTS `fund_reimbursement_attachment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `fund_reimbursement_attachment` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `reimbursement_id` bigint DEFAULT NULL,
  `file_name` varchar(255) NOT NULL,
  `file_size` bigint DEFAULT NULL,
  `storage_path` varchar(500) NOT NULL,
  `uploader` varchar(64) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_fund_reimbursement_attachment_reimbursement` (`reimbursement_id`),
  CONSTRAINT `fk_fund_reimbursement_attachment_reimbursement` FOREIGN KEY (`reimbursement_id`) REFERENCES `fund_reimbursement` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Reimbursement attachment metadata';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `fund_reimbursement_attachment`
--

LOCK TABLES `fund_reimbursement_attachment` WRITE;
/*!40000 ALTER TABLE `fund_reimbursement_attachment` DISABLE KEYS */;
INSERT INTO `fund_reimbursement_attachment` VALUES (8,NULL,'coverage-sample.pdf',135,'E:\\qd\\project\\uploads\\fund\\reimbursement\\202603\\9c5196d73d8c4e95be4229f419025635.pdf','科研人员','2026-03-24 20:36:45');
/*!40000 ALTER TABLE `fund_reimbursement_attachment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `fund_reimbursement_item`
--

DROP TABLE IF EXISTS `fund_reimbursement_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `fund_reimbursement_item` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `reimbursement_id` bigint NOT NULL,
  `description` varchar(255) NOT NULL,
  `amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `invoice_no` varchar(64) DEFAULT NULL,
  `invoice_date` date DEFAULT NULL,
  `sort_order` int NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_fund_reimbursement_item_reimbursement` (`reimbursement_id`),
  CONSTRAINT `fk_fund_reimbursement_item_reimbursement` FOREIGN KEY (`reimbursement_id`) REFERENCES `fund_reimbursement` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=34 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Reimbursement detail items';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `fund_reimbursement_item`
--

LOCK TABLES `fund_reimbursement_item` WRITE;
/*!40000 ALTER TABLE `fund_reimbursement_item` DISABLE KEYS */;
/*!40000 ALTER TABLE `fund_reimbursement_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `fund_warning`
--

DROP TABLE IF EXISTS `fund_warning`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `fund_warning` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `warning_type` varchar(32) NOT NULL,
  `level` varchar(16) NOT NULL,
  `title` varchar(200) NOT NULL,
  `description` text,
  `project_id` bigint DEFAULT NULL,
  `project_name` varchar(200) DEFAULT NULL,
  `department` varchar(64) DEFAULT NULL,
  `leader` varchar(64) DEFAULT NULL,
  `budget` decimal(12,2) DEFAULT NULL,
  `expense` decimal(12,2) DEFAULT NULL,
  `usage_rate` decimal(6,2) DEFAULT NULL,
  `status` varchar(16) NOT NULL DEFAULT 'pending',
  `handle_note` text,
  `handled_by` varchar(64) DEFAULT NULL,
  `handled_time` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_fund_warning_type` (`warning_type`),
  KEY `idx_fund_warning_status` (`status`),
  KEY `idx_fund_warning_project` (`project_id`),
  KEY `idx_fund_warning_created` (`created_at`),
  CONSTRAINT `fk_fund_warning_project` FOREIGN KEY (`project_id`) REFERENCES `proj_project` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=23 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Fund warning records';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `fund_warning`
--

LOCK TABLES `fund_warning` WRITE;
/*!40000 ALTER TABLE `fund_warning` DISABLE KEYS */;
INSERT INTO `fund_warning` VALUES (22,'budget_warning','info','Funding monitor','Funding monitor has no anomaly currently',42,'112','心内科','科研人员',3.00,0.00,0.00,'pending',NULL,NULL,NULL,'2026-05-11 17:35:05','2026-05-11 17:35:05');
/*!40000 ALTER TABLE `fund_warning` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `fund_warning_rule`
--

DROP TABLE IF EXISTS `fund_warning_rule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `fund_warning_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `rule_type` varchar(32) NOT NULL,
  `rule_name` varchar(64) NOT NULL,
  `threshold` decimal(10,2) NOT NULL DEFAULT '0.00',
  `enabled` tinyint(1) NOT NULL DEFAULT '1',
  `remark` text,
  `updated_by` varchar(64) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_fund_warning_rule_type` (`rule_type`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Fund warning rule config';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `fund_warning_rule`
--

LOCK TABLES `fund_warning_rule` WRITE;
/*!40000 ALTER TABLE `fund_warning_rule` DISABLE KEYS */;
INSERT INTO `fund_warning_rule` VALUES (1,'budget_warning','Budget warning threshold',80.00,1,'Auto seed','system','2026-02-28 20:24:15','2026-02-28 20:24:15'),(2,'budget_exceed','Budget exceed threshold',100.00,1,'Auto seed','system','2026-02-28 20:24:15','2026-02-28 20:24:15'),(3,'low_usage','Low usage threshold',30.00,1,'Auto seed','system','2026-02-28 20:24:15','2026-02-28 20:24:15'),(4,'not_arrived','No-arrival days threshold',90.00,1,'Auto seed','system','2026-02-28 20:24:15','2026-02-28 20:24:15');
/*!40000 ALTER TABLE `fund_warning_rule` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `proj_project`
--

DROP TABLE IF EXISTS `proj_project`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `proj_project` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `code` varchar(64) DEFAULT NULL,
  `name` varchar(200) NOT NULL,
  `type` varchar(32) DEFAULT NULL,
  `level` varchar(32) DEFAULT NULL,
  `source` varchar(128) DEFAULT NULL,
  `department` varchar(64) DEFAULT NULL,
  `leader` varchar(64) DEFAULT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `email` varchar(128) DEFAULT NULL,
  `apply_date` date DEFAULT NULL,
  `approval_date` date DEFAULT NULL,
  `start_date` date DEFAULT NULL,
  `end_date` date DEFAULT NULL,
  `budget` decimal(12,2) DEFAULT '0.00',
  `approved_budget` decimal(12,2) DEFAULT '0.00',
  `received` decimal(12,2) DEFAULT '0.00',
  `spent` decimal(12,2) DEFAULT '0.00',
  `progress` int NOT NULL DEFAULT '0',
  `progress_status` varchar(16) DEFAULT 'ontrack',
  `status` varchar(32) NOT NULL DEFAULT 'draft',
  `needs_ethics` tinyint(1) NOT NULL DEFAULT '0' COMMENT 'Whether ethics review is required',
  `ethics_gate_status` varchar(32) NOT NULL DEFAULT 'none' COMMENT 'Ethics gate status: none/pending/passed/blocked',
  `ethics_gate_reason` varchar(64) DEFAULT NULL COMMENT 'Ethics gate reason code',
  `ethics_passed_at` datetime DEFAULT NULL COMMENT 'Ethics gate passed timestamp',
  `background` text,
  `objectives` text,
  `content` text,
  `innovation` text,
  `expected_results` text,
  `members_json` longtext,
  `budget_details_json` longtext,
  `attachments_json` longtext,
  `archive_date` date DEFAULT NULL,
  `archive_note` text,
  `remark` text,
  `created_by` varchar(64) DEFAULT NULL,
  `updated_by` varchar(64) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_proj_project_code` (`code`),
  KEY `idx_proj_project_status` (`status`),
  KEY `idx_proj_project_department` (`department`),
  KEY `idx_proj_project_needs_ethics` (`needs_ethics`),
  KEY `idx_proj_project_ethics_gate_status` (`ethics_gate_status`)
) ENGINE=InnoDB AUTO_INCREMENT=44 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Project main table';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `proj_project`
--

LOCK TABLES `proj_project` WRITE;
/*!40000 ALTER TABLE `proj_project` DISABLE KEYS */;
INSERT INTO `proj_project` VALUES (42,'TMP1777307112928','112','key','national','1221','心内科','科研人员','13800000004','researcher@yyky.local','2026-04-28','2026-04-28','2026-04-28','2026-05-25',3.00,3.00,3.00,3.00,0,'ontrack','finishing',0,'none',NULL,NULL,'234','234','243','234','234','[{\"name\":\"\",\"title\":\"\",\"role\":\"\",\"id\":1,\"status\":\"active\",\"joinDate\":\"2026-04-28\"}]','[{\"category\":\"\",\"amount\":0,\"description\":\"\"}]',NULL,NULL,NULL,'','researcher','researcher','2026-04-28 00:25:13','2026-05-12 00:35:11');
/*!40000 ALTER TABLE `proj_project` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `proj_project_change`
--

DROP TABLE IF EXISTS `proj_project_change`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `proj_project_change` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `project_id` bigint NOT NULL,
  `change_type` varchar(32) NOT NULL,
  `applicant` varchar(64) DEFAULT NULL,
  `apply_date` date DEFAULT NULL,
  `reason` text,
  `impact` text,
  `detail_json` longtext,
  `status` varchar(32) NOT NULL DEFAULT 'pending',
  `review_comment` text,
  `reviewer` varchar(64) DEFAULT NULL,
  `review_time` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_proj_project_change_project` (`project_id`),
  KEY `idx_proj_project_change_status` (`status`),
  CONSTRAINT `fk_proj_project_change_project` FOREIGN KEY (`project_id`) REFERENCES `proj_project` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Project change requests';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `proj_project_change`
--

LOCK TABLES `proj_project_change` WRITE;
/*!40000 ALTER TABLE `proj_project_change` DISABLE KEYS */;
/*!40000 ALTER TABLE `proj_project_change` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `proj_project_document`
--

DROP TABLE IF EXISTS `proj_project_document`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `proj_project_document` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `project_id` bigint NOT NULL,
  `name` varchar(200) NOT NULL,
  `type` varchar(64) DEFAULT NULL,
  `file_size` bigint DEFAULT NULL,
  `storage_path` varchar(500) NOT NULL,
  `uploader` varchar(64) DEFAULT NULL,
  `upload_date` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_proj_project_document_project` (`project_id`),
  CONSTRAINT `fk_proj_project_document_project` FOREIGN KEY (`project_id`) REFERENCES `proj_project` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Project documents';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `proj_project_document`
--

LOCK TABLES `proj_project_document` WRITE;
/*!40000 ALTER TABLE `proj_project_document` DISABLE KEYS */;
/*!40000 ALTER TABLE `proj_project_document` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `proj_project_finish`
--

DROP TABLE IF EXISTS `proj_project_finish`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `proj_project_finish` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `project_id` bigint NOT NULL,
  `submit_date` date DEFAULT NULL,
  `actual_end_date` date DEFAULT NULL,
  `objective_completion` text,
  `achievements` text,
  `budget` decimal(12,2) DEFAULT NULL,
  `spent` decimal(12,2) DEFAULT NULL,
  `payload_json` longtext,
  `status` varchar(32) NOT NULL DEFAULT 'pending',
  `score` int DEFAULT NULL,
  `review_comment` text,
  `achievement_eval` text,
  `reviewer` varchar(64) DEFAULT NULL,
  `review_time` datetime DEFAULT NULL,
  `created_by` varchar(64) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_proj_project_finish_project` (`project_id`),
  KEY `idx_proj_project_finish_status` (`status`),
  CONSTRAINT `fk_proj_project_finish_project` FOREIGN KEY (`project_id`) REFERENCES `proj_project` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Project finish applications';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `proj_project_finish`
--

LOCK TABLES `proj_project_finish` WRITE;
/*!40000 ALTER TABLE `proj_project_finish` DISABLE KEYS */;
INSERT INTO `proj_project_finish` VALUES (10,42,'2026-05-12','2026-05-13','12','12',3.00,3.00,'{\"projectId\":42,\"actualEndDate\":\"2026-05-13\",\"objectiveCompletion\":\"12\",\"contentCompletion\":\"1212\",\"researchMethods\":\"122\",\"conclusions\":\"1212\",\"papers\":[],\"patents\":[],\"awards\":[],\"otherAchievements\":\"\",\"achievements\":\"12\",\"totalReceived\":3,\"totalSpent\":3,\"fundSummary\":[{\"category\":\"equipment\",\"budgetAmount\":3,\"actualAmount\":3,\"description\":\"\"}],\"fundUsageNote\":\"12\",\"innovationEvaluation\":\"12\",\"applicationValue\":\"12\",\"limitations\":\"\",\"finalReport\":[],\"achievementFiles\":[],\"financialFiles\":[],\"otherFiles\":[],\"remark\":\"\"}','pending',NULL,NULL,NULL,NULL,NULL,'科研人员','2026-05-12 00:35:11','2026-05-12 00:35:11');
/*!40000 ALTER TABLE `proj_project_finish` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `proj_project_midterm`
--

DROP TABLE IF EXISTS `proj_project_midterm`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `proj_project_midterm` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `project_id` bigint NOT NULL,
  `check_date` date DEFAULT NULL,
  `progress` int DEFAULT NULL,
  `progress_status` varchar(16) DEFAULT NULL,
  `work_summary` text,
  `achievements` text,
  `problems` text,
  `solutions` text,
  `received_funds` decimal(12,2) DEFAULT NULL,
  `spent_funds` decimal(12,2) DEFAULT NULL,
  `fund_details_json` longtext,
  `fund_usage_note` text,
  `future_plan` text,
  `expected_completion_date` date DEFAULT NULL,
  `need_extension` tinyint(1) DEFAULT NULL,
  `extension_reason` text,
  `report_file_json` longtext,
  `attachments_json` longtext,
  `remark` text,
  `payload_json` longtext,
  `status` varchar(32) NOT NULL DEFAULT 'pending',
  `progress_eval` varchar(16) DEFAULT NULL,
  `review_comment` text,
  `reviewer` varchar(64) DEFAULT NULL,
  `review_time` datetime DEFAULT NULL,
  `created_by` varchar(64) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_proj_project_midterm_project` (`project_id`),
  KEY `idx_proj_project_midterm_status` (`status`),
  CONSTRAINT `fk_proj_project_midterm_project` FOREIGN KEY (`project_id`) REFERENCES `proj_project` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Project midterm checks';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `proj_project_midterm`
--

LOCK TABLES `proj_project_midterm` WRITE;
/*!40000 ALTER TABLE `proj_project_midterm` DISABLE KEYS */;
/*!40000 ALTER TABLE `proj_project_midterm` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `proj_project_report`
--

DROP TABLE IF EXISTS `proj_project_report`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `proj_project_report` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `project_id` bigint NOT NULL,
  `title` varchar(200) NOT NULL,
  `report_date` date DEFAULT NULL,
  `submitter` varchar(64) DEFAULT NULL,
  `status` varchar(32) NOT NULL DEFAULT 'draft',
  `content` text,
  `payload_json` longtext,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_proj_project_report_project` (`project_id`),
  CONSTRAINT `fk_proj_project_report_project` FOREIGN KEY (`project_id`) REFERENCES `proj_project` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Project progress reports';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `proj_project_report`
--

LOCK TABLES `proj_project_report` WRITE;
/*!40000 ALTER TABLE `proj_project_report` DISABLE KEYS */;
/*!40000 ALTER TABLE `proj_project_report` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `proj_project_review`
--

DROP TABLE IF EXISTS `proj_project_review`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `proj_project_review` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `project_id` bigint NOT NULL,
  `review_stage` varchar(32) DEFAULT NULL,
  `reviewer` varchar(64) DEFAULT NULL,
  `reviewer_role` varchar(32) DEFAULT NULL,
  `result` varchar(32) NOT NULL,
  `comment` text,
  `project_code` varchar(64) DEFAULT NULL,
  `approved_budget` decimal(12,2) DEFAULT NULL,
  `revise_requirement` text,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_proj_project_review_project` (`project_id`),
  CONSTRAINT `fk_proj_project_review_project` FOREIGN KEY (`project_id`) REFERENCES `proj_project` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=45 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Project review history';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `proj_project_review`
--

LOCK TABLES `proj_project_review` WRITE;
/*!40000 ALTER TABLE `proj_project_review` DISABLE KEYS */;
INSERT INTO `proj_project_review` VALUES (43,42,'applying','科室主任','department_head','approved','12','TMP1777307112928',0.00,'','2026-04-28 01:22:07'),(44,42,'pending','科研管理员','research_manager','approved','12','TMP1777307112928',2.00,'','2026-04-28 14:41:22');
/*!40000 ALTER TABLE `proj_project_review` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_dept`
--

DROP TABLE IF EXISTS `sys_dept`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_dept` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `parent_id` bigint NOT NULL DEFAULT '0',
  `name` varchar(64) NOT NULL,
  `code` varchar(64) NOT NULL,
  `type` varchar(32) NOT NULL,
  `leader` varchar(64) DEFAULT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `sort_order` int NOT NULL DEFAULT '0',
  `status` tinyint NOT NULL DEFAULT '1',
  `remark` text,
  `deleted` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_dept_code` (`code`),
  KEY `idx_sys_dept_parent` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Department table';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_dept`
--

LOCK TABLES `sys_dept` WRITE;
/*!40000 ALTER TABLE `sys_dept` DISABLE KEYS */;
INSERT INTO `sys_dept` VALUES (1,0,'xxx','HOSPITAL','hospital','院长','010-00000001',1,1,'系统根节点',0,'2026-03-06 19:50:24','2026-03-08 17:11:10'),(2,1,'科研管理部','RESEARCH_OFFICE','office','科研主任','010-00000002',2,1,NULL,0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(3,1,'心内科','CARDIOLOGY','department','科室主任','010-00000003',3,1,NULL,0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(4,1,'伦理委员会','ETHICS_COMMITTEE','office','伦理主任','010-00000004',4,1,NULL,0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(5,1,'财务部','FINANCE_OFFICE','office','财务主任','010-00000005',5,1,NULL,0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(6,0,'1','123','hospital','','',0,1,'',1,'2026-05-15 03:16:21','2026-05-15 03:16:26');
/*!40000 ALTER TABLE `sys_dept` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_dict_data`
--

DROP TABLE IF EXISTS `sys_dict_data`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_dict_data` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `dict_type_id` bigint NOT NULL,
  `label` varchar(64) NOT NULL,
  `value` varchar(64) NOT NULL,
  `sort_order` int NOT NULL DEFAULT '0',
  `status` tinyint NOT NULL DEFAULT '1',
  `remark` text,
  `deleted` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_sys_dict_data_type` (`dict_type_id`),
  CONSTRAINT `fk_sys_dict_data_type` FOREIGN KEY (`dict_type_id`) REFERENCES `sys_dict_type` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Dictionary data';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_dict_data`
--

LOCK TABLES `sys_dict_data` WRITE;
/*!40000 ALTER TABLE `sys_dict_data` DISABLE KEYS */;
INSERT INTO `sys_dict_data` VALUES (1,1,'重点项目','key',1,1,NULL,0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(2,1,'一般项目','normal',2,1,NULL,0,'2026-03-06 19:50:24','2026-04-01 16:48:59'),(3,2,'国家级','national',1,1,NULL,0,'2026-03-06 19:50:24','2026-04-01 05:33:09'),(4,2,'省级','provincial',2,1,NULL,0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(5,2,'市级','municipal',3,1,NULL,0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(6,2,'院级','hospital',4,1,NULL,0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(7,3,'设备费','equipment',1,1,NULL,0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(8,3,'材料费','material',2,1,NULL,0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(9,3,'差旅费','travel',3,1,NULL,0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(10,4,'待审核','pending',1,1,NULL,0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(11,4,'已通过','approved',2,1,NULL,0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(12,4,'已驳回','rejected',3,1,NULL,0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(13,4,'需修改','revise',4,1,NULL,0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(14,2,'县级','xianji',5,1,'',1,'2026-04-01 16:01:16','2026-04-01 16:48:42');
/*!40000 ALTER TABLE `sys_dict_data` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_dict_type`
--

DROP TABLE IF EXISTS `sys_dict_type`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_dict_type` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(64) NOT NULL,
  `code` varchar(64) NOT NULL,
  `status` tinyint NOT NULL DEFAULT '1',
  `remark` text,
  `deleted` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_dict_type_code` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Dictionary type';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_dict_type`
--

LOCK TABLES `sys_dict_type` WRITE;
/*!40000 ALTER TABLE `sys_dict_type` DISABLE KEYS */;
INSERT INTO `sys_dict_type` VALUES (1,'项目类型','project_type',1,'科研项目分类',0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(2,'项目级别','project_level',1,'项目级别字典',0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(3,'经费科目','fund_subject',1,'预算科目分类',0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(4,'审核状态','audit_status',1,'通用审核状态',0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(5,'12','121',1,'12',1,'2026-05-15 03:01:13','2026-05-15 03:14:14');
/*!40000 ALTER TABLE `sys_dict_type` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_login_log`
--

DROP TABLE IF EXISTS `sys_login_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_login_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(64) DEFAULT NULL,
  `name` varchar(64) DEFAULT NULL,
  `ip` varchar(64) DEFAULT NULL,
  `location` varchar(128) DEFAULT NULL,
  `browser` varchar(128) DEFAULT NULL,
  `os` varchar(128) DEFAULT NULL,
  `status` tinyint NOT NULL DEFAULT '1',
  `message` varchar(255) DEFAULT NULL,
  `token_id` varchar(64) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_sys_login_log_username` (`username`),
  KEY `idx_sys_login_log_created` (`created_at`)
) ENGINE=InnoDB AUTO_INCREMENT=459 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Login logs';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_login_log`
--

LOCK TABLES `sys_login_log` WRITE;
/*!40000 ALTER TABLE `sys_login_log` DISABLE KEYS */;
INSERT INTO `sys_login_log` VALUES (1,'admin','系统管理员','127.0.0.1','本机','Chrome','Windows',1,'初始化登录成功',NULL,'2026-03-06 19:50:24'),(2,'admin',NULL,'127.0.0.1','内网','Edge','Windows',0,'用户名或密码错误',NULL,'2026-03-06 19:51:24'),(3,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','f4669c4faa674262a80b463d17f414fe','2026-03-06 19:51:47'),(4,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','ddbd3b54e92042919cda68fd4fb731e4','2026-03-06 20:07:55'),(5,'admin',NULL,'127.0.0.1','内网','Edge','Windows',0,'用户名或密码错误',NULL,'2026-03-07 00:43:55'),(6,'admin',NULL,'127.0.0.1','内网','Edge','Windows',0,'用户名或密码错误',NULL,'2026-03-07 00:44:06'),(7,'admin',NULL,'127.0.0.1','内网','Edge','Windows',0,'验证码已过期',NULL,'2026-03-07 01:21:55'),(8,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','70b8fd17fb5a4c8084436c9242f22cbe','2026-03-07 01:22:06'),(9,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','1e785286b952490091868b19ccd818c5','2026-03-07 01:22:43'),(10,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','ee175eae1eb746f4a50579c59873c77c','2026-03-07 15:59:53'),(11,'admin',NULL,'127.0.0.1','内网','Edge','Windows',0,'用户名或密码错误',NULL,'2026-03-07 16:05:14'),(12,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','fc39c6e35189499c8605e2de9dd976db','2026-03-07 16:08:36'),(13,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','75529dbc5f9c441d9eb1fef28f87a522','2026-03-07 16:09:13'),(14,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','39881e967c6048bd83d31d9deed25bfe','2026-03-07 16:47:54'),(15,'ethicsmem',NULL,'127.0.0.1','内网','Edge','Windows',0,'用户名或密码错误',NULL,'2026-03-07 16:49:02'),(16,'ethicsmem','伦理委员','127.0.0.1','内网','Edge','Windows',1,'登录成功','f0c2c437aa0b4be7947dc2bd81ab97ab','2026-03-07 16:49:19'),(17,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','ac07b9487e024feea6cba95df2084764','2026-03-07 19:24:32'),(18,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','729c8b6167f84d59abb1bbd2fe30b4f1','2026-03-07 19:24:52'),(19,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','e43a3b1cc84649b6a4766aa9df9c8d66','2026-03-07 19:47:29'),(20,'finance','财务人员','127.0.0.1','内网','Other','Windows',1,'登录成功','c357cb841362423eadd11b14e9d7297c','2026-03-07 19:53:57'),(21,'finance','财务人员','127.0.0.1','内网','Other','Windows',1,'登录成功','aa85695b5c374eb39c53b1446ba2676c','2026-03-07 19:54:11'),(22,'manager',NULL,'127.0.0.1','内网','Other','Windows',0,'用户名或密码错误',NULL,'2026-03-07 19:54:33'),(23,'admin','系统管理员','127.0.0.1','内网','Other','Windows',1,'登录成功','70c54b6876ea4730b74e01c0dbd6fd0d','2026-03-07 19:54:51'),(24,'finance','财务人员','127.0.0.1','内网','Other','Windows',1,'登录成功','98f9a521396d4b26802776f24471d856','2026-03-07 19:57:33'),(25,'finance','财务人员','127.0.0.1','内网','Other','Windows',1,'登录成功','67a9bf537eb34310972c522ada112249','2026-03-07 20:14:36'),(26,'finance','财务人员','127.0.0.1','内网','Other','Windows',1,'登录成功','a3825ae6a8cf4da28b077c5304e9c769','2026-03-07 20:20:52'),(27,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','43c639e5274e4001bdfecad4abd48ab0','2026-03-07 20:32:36'),(28,'manager',NULL,'127.0.0.1','内网','Other','Windows',0,'用户名或密码错误',NULL,'2026-03-07 20:35:21'),(29,'admin','系统管理员','127.0.0.1','内网','Other','Windows',1,'登录成功','10a83382031042bb8706879d8a5d4de5','2026-03-07 20:35:21'),(30,'ethicssec',NULL,'127.0.0.1','内网','Other','Windows',0,'用户名或密码错误',NULL,'2026-03-07 20:35:21'),(31,'admin','系统管理员','127.0.0.1','内网','Other','Windows',1,'登录成功','80108dabf12446498d3b1fa6ec3bb004','2026-03-07 20:36:15'),(32,'researcher',NULL,'127.0.0.1','内网','Edge','Windows',0,'用户名或密码错误',NULL,'2026-03-07 20:47:46'),(33,'depthead',NULL,'127.0.0.1','内网','Edge','Windows',0,'验证码错误',NULL,'2026-03-07 20:48:37'),(34,'depthead',NULL,'127.0.0.1','内网','Edge','Windows',0,'用户名或密码错误',NULL,'2026-03-07 20:48:42'),(35,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','b04cbd3a0f914f63a2f359252b762ba8','2026-03-07 20:48:55'),(36,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','1a7635a3100e40b99ec20d64aecc1590','2026-03-07 20:49:28'),(37,'researcher',NULL,'127.0.0.1','内网','Edge','Windows',0,'用户名或密码错误',NULL,'2026-03-07 20:57:38'),(38,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','79cf7da7cdb14be5b3a4a57c3bfd3708','2026-03-07 20:57:58'),(39,'admin',NULL,'127.0.0.1','内网','Edge','Windows',0,'用户名或密码错误',NULL,'2026-03-07 21:06:08'),(40,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','42264e094512429a96e89a2afab2cecf','2026-03-07 21:06:24'),(41,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','82b83a24b7384346b95ae1566aa72fcc','2026-03-07 21:25:01'),(42,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','6985d3e2954c46c883bf34dc1ceb58d0','2026-03-08 17:10:36'),(43,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','29e948a32e5748b7aab5933cc90025d4','2026-03-08 17:13:36'),(44,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','592e3c20edad48d09386c832b3d86f1d','2026-03-10 18:37:03'),(45,'finance',NULL,'127.0.0.1','内网','Edge','Windows',0,'验证码已过期',NULL,'2026-03-10 20:54:33'),(46,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','0698dc1a786c4a6c86ef4cfc919dcd7c','2026-03-10 20:54:37'),(47,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','e95f5a95d01a4e9f95b167a4df333c3d','2026-03-10 21:08:54'),(48,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','6aa670fce8194fec87f9b4fd8316cc0a','2026-03-10 21:23:04'),(49,'finance',NULL,'127.0.0.1','内网','Edge','Windows',0,'验证码已过期',NULL,'2026-03-10 21:35:15'),(50,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','7ca684f8b6614566a818e78e645b0cc2','2026-03-10 21:35:16'),(51,'depthead','科室主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','8a64621c6a3d41278453c483c9ef3f4f','2026-03-10 22:30:43'),(52,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','aa07c9425e4d4a798172654a3f16b8ba','2026-03-10 22:31:19'),(53,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','397b1d67ca384dc3bf7285429984ea82','2026-03-10 22:31:44'),(54,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','8b55489dd019427ebe0df30a1cc11fad','2026-03-11 00:14:11'),(55,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','25a5d4f12e354b2996d2f0a34c8a9404','2026-03-15 14:48:53'),(56,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','2d7943d7c4d04e278ba34e198003de41','2026-03-15 14:49:16'),(57,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','391cc6204a3043caad31eb562bb0abc4','2026-03-15 16:10:17'),(58,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','a2548fa4c12040c7a5442e1b18be3cf1','2026-03-15 16:11:36'),(59,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','ce3527b80e9a404cbe16384fdf4bd9c6','2026-03-15 16:11:42'),(60,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','c6991b5c2d2f47dd8cfe2dc2b2a4e40b','2026-03-15 16:14:17'),(61,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','ab28e459d21e489f8503f5a73be256f7','2026-03-15 16:14:38'),(62,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','bf3c34e2dccc47c6a3ba3f97a710568e','2026-03-15 16:21:29'),(63,'depthead','科室主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','962283a983f24ecabdb77e4cb6aa5e82','2026-03-15 16:24:30'),(64,'depthead','科室主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','6d89697dc0ca4da39dbaa9d9cf8bf211','2026-03-15 22:31:47'),(65,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','89ae64602db34a33bab150b58164f534','2026-03-16 21:29:35'),(66,'depthead','科室主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','957fb100fd22448d8ba744332fd6c31a','2026-03-16 21:30:21'),(67,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','e61bbf5a71084a7996d49cd00816bd7a','2026-03-16 21:31:01'),(68,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','9e658de98f0a4752ba6996c0ace945e7','2026-03-16 21:31:36'),(69,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','7adede44a8c64e6d9f29b7efb249cee2','2026-03-16 21:33:15'),(70,'depthead','科室主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','7cf806177b5f4ce383f676c031fbe1e5','2026-03-18 18:26:32'),(71,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','926c5cb44d2548e184292590b5c3f3c5','2026-03-18 18:29:59'),(72,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','719dad11eac44c66b54a3b79e11a7927','2026-03-18 18:46:09'),(73,'depthead','科室主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','943996e318e74c9b9a746cbdee24f808','2026-03-18 19:02:20'),(74,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','3622034058ad44dda7df9961e3549f59','2026-03-18 19:02:56'),(75,'depthead','科室主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','624a9c68cb864c7a837c0b0bfbabf5a4','2026-03-18 19:23:14'),(76,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','21e879af90ea4c6dbefecfce4c84ccd8','2026-03-18 19:23:47'),(77,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','507669f9ffee4d9cbc7d54c84a29d227','2026-03-18 20:06:43'),(78,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','d60db18a311e496b9ea55634dc83fffe','2026-03-18 20:08:48'),(79,'depthead','科室主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','bb44ab41debf495e9fb115c1e5c9ed61','2026-03-18 22:09:18'),(80,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','d8bf8110eb534174ab8dc38189783f87','2026-03-18 23:56:24'),(81,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','33e4f1680fed4552bc9bddf9f306b539','2026-03-18 23:56:49'),(82,'depthead','科室主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','0807701e421943b792af73ce58ec35f8','2026-03-18 23:58:27'),(83,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','91e1f61df6ad4951887da41594abcf10','2026-03-19 01:12:07'),(84,'depthead','科室主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','6dbc4a555ad347639df75e781a464a71','2026-03-19 01:12:24'),(85,'admin',NULL,'127.0.0.1','内网','Other','Windows',0,'用户名或密码错误',NULL,'2026-03-24 02:51:46'),(86,'manager',NULL,'127.0.0.1','内网','Other','Windows',0,'用户名或密码错误',NULL,'2026-03-24 02:51:46'),(87,'finance',NULL,'127.0.0.1','内网','Other','Windows',0,'用户名或密码错误',NULL,'2026-03-24 02:51:46'),(88,'depthead',NULL,'127.0.0.1','内网','Other','Windows',0,'用户名或密码错误',NULL,'2026-03-24 02:51:46'),(89,'researcher',NULL,'127.0.0.1','内网','Other','Windows',0,'用户名或密码错误',NULL,'2026-03-24 02:51:46'),(90,'ethicssec',NULL,'127.0.0.1','内网','Other','Windows',0,'用户名或密码错误',NULL,'2026-03-24 02:51:46'),(91,'ethicschair',NULL,'127.0.0.1','内网','Other','Windows',0,'用户名或密码错误',NULL,'2026-03-24 02:51:46'),(92,'ethicsmem',NULL,'127.0.0.1','内网','Other','Windows',0,'用户名或密码错误',NULL,'2026-03-24 02:51:46'),(93,'admin',NULL,'127.0.0.1','内网','Other','Windows',0,'用户名或密码错误',NULL,'2026-03-24 02:52:06'),(94,'admin','系统管理员','127.0.0.1','内网','Other','Windows',1,'登录成功','329ae26ee3f747e094918c4f9f865743','2026-03-24 02:54:55'),(95,'manager','科研管理员','127.0.0.1','内网','Other','Windows',1,'登录成功','acf8308b10d34698ac31413e68ba8b7d','2026-03-24 02:54:55'),(96,'finance','财务人员','127.0.0.1','内网','Other','Windows',1,'登录成功','fb33e4fe3b6a4fcca4b65d5e35ab413a','2026-03-24 02:54:55'),(97,'depthead','科室主任','127.0.0.1','内网','Other','Windows',1,'登录成功','5b24916e01384eada71852e6611fa99c','2026-03-24 02:54:55'),(98,'researcher','科研人员','127.0.0.1','内网','Other','Windows',1,'登录成功','db12fe772d6f480fab70b548486f3b74','2026-03-24 02:54:55'),(99,'ethicssec','伦理秘书','127.0.0.1','内网','Other','Windows',1,'登录成功','faad1476343b4383810ce5c8d0506868','2026-03-24 02:54:55'),(100,'ethicschair','伦理主任','127.0.0.1','内网','Other','Windows',1,'登录成功','04d3a46de30f483f8b5aae3d3ee3631b','2026-03-24 02:54:55'),(101,'ethicsmem','伦理委员','127.0.0.1','内网','Other','Windows',1,'登录成功','b471f37c465e468b901db700ef1de82d','2026-03-24 02:54:56'),(102,'admin','系统管理员','127.0.0.1','内网','Other','Windows',1,'登录成功','099dfe18126b44e3852bb9cbc8231eca','2026-03-24 03:05:24'),(103,'researcher','科研人员','127.0.0.1','内网','Other','Windows',1,'登录成功','51b8c23d62ab4415ba43435284ca00fe','2026-03-24 03:10:59'),(104,'depthead','科室主任','127.0.0.1','内网','Other','Windows',1,'登录成功','082fd29b0f8740eea76e5ed6a817a723','2026-03-24 03:11:00'),(105,'finance','财务人员','127.0.0.1','内网','Other','Windows',1,'登录成功','5700292d3aab4fd39c6dc0107017b8b9','2026-03-24 03:11:00'),(106,'manager','科研管理员','127.0.0.1','内网','Other','Windows',1,'登录成功','5fec1aff01f14ad78c8aa57fc46d9250','2026-03-24 03:11:00'),(107,'ethicssec','伦理秘书','127.0.0.1','内网','Other','Windows',1,'登录成功','a325461bbdf346df89b40820a75e2e1e','2026-03-24 03:11:01'),(108,'ethicsmem','伦理委员','127.0.0.1','内网','Other','Windows',1,'登录成功','9fedf19e840049c1bc6abe473a706061','2026-03-24 03:11:01'),(109,'ethicschair','伦理主任','127.0.0.1','内网','Other','Windows',1,'登录成功','3ab9f3a259c74717b4d52ff553e0ad80','2026-03-24 03:11:01'),(110,'admin','系统管理员','127.0.0.1','内网','Other','Windows',1,'登录成功','5c67eb3829f54b21a767c5a4fd54777f','2026-03-24 03:11:01'),(111,'ethicssec','伦理秘书','127.0.0.1','内网','Other','Windows',1,'登录成功','d25cc0fcb3404ee993371abf9b1f7e86','2026-03-24 03:12:25'),(112,'ethicssec','伦理秘书','127.0.0.1','内网','Other','Windows',1,'登录成功','bf17eb1cf05843ecb03f58057883ea6a','2026-03-24 03:12:45'),(113,'researcher','科研人员','127.0.0.1','内网','Other','Windows',1,'登录成功','4de50da07b5b4630bb714c3e18941ef8','2026-03-24 03:14:17'),(114,'ethicssec','伦理秘书','127.0.0.1','内网','Other','Windows',1,'登录成功','71cab75b50b94a9b97496cce37c5f34c','2026-03-24 03:14:17'),(115,'ethicsmem','伦理委员','127.0.0.1','内网','Other','Windows',1,'登录成功','83ac6bd2cb9b444ebeba745ccb6341f4','2026-03-24 03:14:18'),(116,'ethicschair','伦理主任','127.0.0.1','内网','Other','Windows',1,'登录成功','c0232a08206c49ddb06dd6c7b8a1b884','2026-03-24 03:14:18'),(117,'researcher',NULL,'127.0.0.1','内网','Other','Windows',0,'用户名或密码错误',NULL,'2026-03-24 03:15:41'),(118,'researcher','科研人员','127.0.0.1','内网','Other','Windows',1,'登录成功','2d31decefe82489995e053409dcfbee2','2026-03-24 03:39:05'),(119,'ethicssec','伦理秘书','127.0.0.1','内网','Other','Windows',1,'登录成功','374d2a02f8e349c5822e7a6eeee45096','2026-03-24 03:39:06'),(120,'ethicsmem','伦理委员','127.0.0.1','内网','Other','Windows',1,'登录成功','45ff479dccbb4d28918b36b2898b739a','2026-03-24 03:39:07'),(121,'ethicschair','伦理主任','127.0.0.1','内网','Other','Windows',1,'登录成功','305e6debdb704b6bac8ecc92e5283ff4','2026-03-24 03:39:07'),(122,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','4e76d84ece8c47a7aba4dd3d7aff1bba','2026-03-24 04:34:05'),(123,'depthead','科室主任','127.0.0.1','内网','Other','Other',1,'登录成功','27db8608cde64573a30aa61cba0f2a57','2026-03-24 04:34:05'),(124,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','8523fe52248d4493b8c61c008e7fdd72','2026-03-24 04:34:05'),(125,'manager','科研管理员','127.0.0.1','内网','Other','Other',1,'登录成功','d164c1d2ab30438582e49793bee46aa2','2026-03-24 04:34:05'),(126,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','8f864697d0c24885a052c8803c995456','2026-03-24 04:34:05'),(127,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','6e23c39495e140fa819c259d30470a57','2026-03-24 04:35:46'),(128,'depthead','科室主任','127.0.0.1','内网','Other','Other',1,'登录成功','b6eaadd3b89d4e92b56b300627f42060','2026-03-24 04:35:46'),(129,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','c5fe34c9f6904d7b90d5818c15fe3e24','2026-03-24 04:35:46'),(130,'manager','科研管理员','127.0.0.1','内网','Other','Other',1,'登录成功','b6740bccb87d487f87bdd4a3efda5984','2026-03-24 04:35:46'),(131,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','1e9b45fca9224f8e8109ad7b7885bd6a','2026-03-24 04:35:46'),(132,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','2099299f06db445cbb98b3ed5e101a6f','2026-03-24 04:36:23'),(133,'depthead','科室主任','127.0.0.1','内网','Other','Other',1,'登录成功','d77c6f6d05d6468fa9c1df15b52225ac','2026-03-24 04:36:23'),(134,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','644e0b30216d4f0db3394ab2008eb7dd','2026-03-24 04:36:23'),(135,'manager','科研管理员','127.0.0.1','内网','Other','Other',1,'登录成功','7cfc1166ddda4f6bbae90354aa765566','2026-03-24 04:36:23'),(136,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','cb62d90fda4742a7bb7e9ab8442a0d53','2026-03-24 04:36:23'),(137,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','8c0ca2848f5e4e128d159af0fd9a057e','2026-03-24 04:40:11'),(138,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','b9c1f6372c3b4d3793d343065e6c123c','2026-03-24 04:40:11'),(139,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','842188c5f9424fb293e1239dee2f1c5c','2026-03-24 04:40:11'),(140,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','0071bc707bf3441f8617b0fa3c845df9','2026-03-24 04:40:12'),(141,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','67188c2fd29244eead932b6da7b7d74d','2026-03-24 04:40:51'),(142,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','0b4ec2018a254e10b6d9287a461381f8','2026-03-24 04:40:51'),(143,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','df6b80ddeb6c4a93aa6d47b8306b20ed','2026-03-24 04:40:51'),(144,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','2a559e541c3049049b54d4ae4099fcac','2026-03-24 04:40:51'),(145,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','332baa5d872247a5a3de3cceac359828','2026-03-24 04:41:41'),(146,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','bc6f2c2fc1dc4af3b6717817b356fe2d','2026-03-24 04:41:42'),(147,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','06012e52212746ee80827c5ca6484d8d','2026-03-24 04:41:42'),(148,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','906ad68f4f644f7bb89aba222889b3df','2026-03-24 04:41:42'),(149,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','dd150214312a4ca2bfefeee95c923b70','2026-03-24 04:42:47'),(150,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','bc717dac103c4e77bc67f68fa8c5bf73','2026-03-24 04:42:47'),(151,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','0970dbf2fe3642e0be93e5bf82b23176','2026-03-24 04:42:49'),(152,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','25e8058a3c7a466c8eb07579e47affad','2026-03-24 04:43:52'),(153,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','a83f687b3a1440d1acb99e787bf7ea5e','2026-03-24 04:43:52'),(154,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','48277483608e48cfa4ae2c6686b4d2a8','2026-03-24 04:43:52'),(155,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','9ae98cd4b02f4a9cb8d2a602c3188197','2026-03-24 04:43:53'),(156,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','8bfac55a3a4649b5b3b20a706c2998af','2026-03-24 04:45:58'),(157,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','4fc585a69e8a4fd7a2d9a40cea1c4173','2026-03-24 04:45:58'),(158,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','e65ad974004247d780ca43198bc1b8a1','2026-03-24 04:45:58'),(159,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','e288579b8f1c4436ad96bd61fb15f5bf','2026-03-24 04:45:58'),(160,'researcher',NULL,'127.0.0.1','内网','Other','Other',0,'用户名或密码错误',NULL,'2026-03-24 17:40:27'),(161,'researcher',NULL,'127.0.0.1','内网','Other','Other',0,'用户名或密码错误',NULL,'2026-03-24 17:41:27'),(162,'researcher',NULL,'127.0.0.1','内网','Other','Other',0,'用户名或密码错误',NULL,'2026-03-24 17:41:51'),(163,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','23eac749800944419c44e56a8f6ae8dc','2026-03-24 17:42:33'),(164,'depthead','科室主任','127.0.0.1','内网','Other','Other',1,'登录成功','028887ca763143c3988c17078d581075','2026-03-24 17:42:33'),(165,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','4edf6bda29264299a30c21c9bc17b803','2026-03-24 17:42:33'),(166,'manager','科研管理员','127.0.0.1','内网','Other','Other',1,'登录成功','678f4a1e75ac4e36b2d255fa0cd95505','2026-03-24 17:42:33'),(167,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','1673d26985514bca9cce854b8c09447a','2026-03-24 17:42:33'),(168,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','083d25249094428187272d82a739fafc','2026-03-24 17:42:48'),(169,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','58f083cf31ae497eb33aab87bb8c3215','2026-03-24 17:42:48'),(170,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','5c6b6a20c8b6439cae427cada306ae7b','2026-03-24 17:42:48'),(171,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','bb644c00da6e4f44bc6a09d1a364a7b5','2026-03-24 17:42:49'),(172,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','8d8d07cebe84485c87f901c650753679','2026-03-24 17:44:33'),(173,'depthead','科室主任','127.0.0.1','内网','Other','Other',1,'登录成功','13d09b861b934551acdcf2f4ce01f864','2026-03-24 17:44:33'),(174,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','0a47c886018946e591647bbf718a4931','2026-03-24 17:44:33'),(175,'manager','科研管理员','127.0.0.1','内网','Other','Other',1,'登录成功','08428625be58420a8175cf59e98391b4','2026-03-24 17:44:33'),(176,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','fc526d9e9e0f400eb3ad0b5bc54812e7','2026-03-24 17:44:33'),(177,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','fa25422d33a749caa6dbccbd2d91de33','2026-03-24 17:44:47'),(178,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','e8e326c5e9cd492a95d7338bf423d3d0','2026-03-24 17:44:47'),(179,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','8e197aba27f94b29b8763c5d4299806d','2026-03-24 17:44:48'),(180,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','3b87bcb5500b4007bbf417f5e93a14a0','2026-03-24 17:44:49'),(181,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','c680025a38ac45318b13f670eeeacada','2026-03-24 17:49:09'),(182,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','052b04e784c1411780d6884597769d7a','2026-03-24 17:49:09'),(183,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','5fb289cc6e114918b66a54546a0df347','2026-03-24 17:49:09'),(184,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','01787fb564b44175994f97f42d2b167e','2026-03-24 17:49:10'),(185,'depthead',NULL,'127.0.0.1','内网','Edge','Windows',0,'验证码错误',NULL,'2026-03-24 20:02:00'),(186,'depthead','科室主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','562440aff3cd4cf2ad79cabfb3e9f2cf','2026-03-24 20:02:06'),(187,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','7245a6c230a4401fa911ce0123fb98c8','2026-03-24 20:03:13'),(188,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','0b8b72ddff2d4b17835e4429804c54a0','2026-03-24 20:03:43'),(189,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','36542d9814894a91915e8d74a0d0e8fd','2026-03-24 20:05:33'),(190,'财务人员',NULL,'127.0.0.1','内网','Edge','Windows',0,'用户名或密码错误',NULL,'2026-03-24 20:05:57'),(191,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','c007868c23514d049b07592a1c5b027c','2026-03-24 20:06:07'),(192,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','ba38d030805346548786376bac26b7dd','2026-03-24 20:06:24'),(193,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','eea2f8c95e644fd8ad472eaad5491abd','2026-03-24 20:07:47'),(194,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','f00767d362e04f979f9be4a7a401f126','2026-03-24 20:09:33'),(195,'depthead','科室主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','3f60f644310e484ba472e78f8dedc4dd','2026-03-24 20:11:54'),(196,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','9fd305b62a204a38ac4b1fd8b2f4af24','2026-03-24 20:12:56'),(197,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','4841b07f26ff49c5b1a8049e7f2e086b','2026-03-24 20:14:21'),(198,'depthead','科室主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','6fcebeda97654fb28a1db8fd2fa00eab','2026-03-24 20:18:03'),(199,'researcher',NULL,'127.0.0.1','内网','Other','Other',0,'用户名或密码错误',NULL,'2026-03-24 20:30:48'),(200,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','fbcdd6d7284648a0bc9af90ee005c13e','2026-03-24 20:36:45'),(201,'depthead','科室主任','127.0.0.1','内网','Other','Other',1,'登录成功','17e28ab7b20343bfaeeb3980900c3bb2','2026-03-24 20:36:45'),(202,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','73533423f35f442a92d39010b639bf5b','2026-03-24 20:36:45'),(203,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','403ca819762b4c818e1eb63de8e728b1','2026-03-24 20:38:19'),(204,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','2ce8bac1bf9449db874dd310f48c7ef3','2026-03-24 20:39:34'),(205,'depthead','科室主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','38a4ed03f4164f61932f450e6e00e1d3','2026-03-24 21:41:42'),(206,'depthead','科室主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','272f3cb92f974fe0abc47dd1580159b3','2026-03-24 21:42:05'),(207,'manager',NULL,'127.0.0.1','内网','Other','Other',0,'用户名或密码错误',NULL,'2026-03-24 22:01:46'),(208,'researcher',NULL,'127.0.0.1','内网','Other','Other',0,'用户名或密码错误',NULL,'2026-03-24 22:01:46'),(209,'depthead',NULL,'127.0.0.1','内网','Other','Other',0,'用户名或密码错误',NULL,'2026-03-24 22:01:46'),(210,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','284c9c55a420446989536208a4a7e79a','2026-03-24 22:04:28'),(211,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','fca7326700f54fc7ab6be286545b226e','2026-03-24 22:07:24'),(212,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','613bbfc7c7d74cc5876664f28a472c83','2026-03-24 22:08:11'),(213,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','9c2d5fff4b724e01a6ac301d46afb669','2026-03-24 22:09:43'),(214,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','8d71aa1697da4421b9f598652a72e91a','2026-03-24 22:38:46'),(215,'depthead','科室主任','127.0.0.1','内网','Other','Other',1,'登录成功','079aea2570a24394a59a669faf79ea86','2026-03-24 22:38:46'),(216,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','8aab74a0e9424038a82e7452b1825f49','2026-03-24 22:38:46'),(217,'manager','科研管理员','127.0.0.1','内网','Other','Other',1,'登录成功','db08e3e4233340a18692f6864da22b22','2026-03-24 22:38:46'),(218,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','ea679a989a0349428d02b8e9345822f2','2026-03-24 22:38:46'),(219,'admin','系统管理员','127.0.0.1','内网','Other','Other',1,'登录成功','7f4e415cb0a94f4ca863a212fa5da1a5','2026-03-24 22:39:55'),(220,'manager','科研管理员','127.0.0.1','内网','Other','Other',1,'登录成功','47f808befc7c4dd9bb9a03e066fb1f1c','2026-03-24 22:39:55'),(221,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','19e095caf9fe40ee99fae51b9b59579a','2026-03-24 22:39:55'),(222,'depthead','科室主任','127.0.0.1','内网','Other','Other',1,'登录成功','4eea87a4a3b8474889b0ff80d97a019a','2026-03-24 22:39:55'),(223,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','19105b00f69744e2843e17410400f5fe','2026-03-24 22:39:55'),(224,'ethicssec','伦理秘书','127.0.0.1','内网','Other','Other',1,'登录成功','3d44b5d4974842bf9fe13a24ce511e12','2026-03-24 22:39:55'),(225,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','4cc17c8fc4104959b2e6ecc0bcd65a4e','2026-03-24 22:39:55'),(226,'ethicsmem','伦理委员','127.0.0.1','内网','Other','Other',1,'登录成功','d85c7a05c4aa4ca3a869533b73e72174','2026-03-24 22:39:55'),(227,'admin','系统管理员','127.0.0.1','内网','Other','Other',1,'登录成功','7040c1d4fe1c4300ad631406a5640607','2026-03-24 22:52:59'),(228,'manager','科研管理员','127.0.0.1','内网','Other','Other',1,'登录成功','2e0d19e6599c47d3b64112a4020e2a37','2026-03-24 22:52:59'),(229,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','bfe8473c3a8d41c190e30b2ebb41e317','2026-03-24 22:52:59'),(230,'depthead','科室主任','127.0.0.1','内网','Other','Other',1,'登录成功','b1b187b0f0f64448ab722f38d5554939','2026-03-24 22:52:59'),(231,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','d00c1c659e2a4ecd8d46be813a32031e','2026-03-24 22:52:59'),(232,'ethicssec','伦理秘书','127.0.0.1','内网','Other','Other',1,'登录成功','c51c064be0fd48c0bc1b461981fabece','2026-03-24 22:52:59'),(233,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','f0bfa0c4acc84878b73045cbe4c56b77','2026-03-24 22:52:59'),(234,'ethicsmem','伦理委员','127.0.0.1','内网','Other','Other',1,'登录成功','0f77068afe484fd7aa6660a1ff4462b9','2026-03-24 22:53:00'),(235,'admin','系统管理员','127.0.0.1','内网','Other','Other',1,'登录成功','1e2c70dc644f45e29b706845425565c6','2026-03-24 22:53:47'),(236,'manager','科研管理员','127.0.0.1','内网','Other','Other',1,'登录成功','ec3eb66a382342cbb35190f578468cce','2026-03-24 22:53:47'),(237,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','778841fc3fca4bfd91501357db180ef6','2026-03-24 22:53:48'),(238,'depthead','科室主任','127.0.0.1','内网','Other','Other',1,'登录成功','177a690bb5d2470cbd31333761c4eacf','2026-03-24 22:53:48'),(239,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','e8192559de2f4ee0a524488a6d3e68f6','2026-03-24 22:53:48'),(240,'ethicssec','伦理秘书','127.0.0.1','内网','Other','Other',1,'登录成功','5b33fbfa608b4906b28bfaa82c4a41b4','2026-03-24 22:53:48'),(241,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','50c59115e5ca4e949eea7359134d67c6','2026-03-24 22:53:49'),(242,'ethicsmem','伦理委员','127.0.0.1','内网','Other','Other',1,'登录成功','5b1e837491d6499b9dbb63274abd7b48','2026-03-24 22:53:49'),(243,'admin','系统管理员','127.0.0.1','内网','Other','Other',1,'登录成功','0addce1b137348cfb8d4135a8cd02c2f','2026-03-24 22:54:21'),(244,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','e2c468e64b22443487abc61598967a81','2026-03-24 22:54:22'),(245,'manager','科研管理员','127.0.0.1','内网','Other','Other',1,'登录成功','d26bf3aad9c447dd8e36630c75742463','2026-03-24 22:56:07'),(246,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','fa05c9275501429a9d9499d06c8cc3f5','2026-03-24 22:56:08'),(247,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','bc00bcf5a32d42b5a76b5b08fe512653','2026-03-24 22:57:25'),(248,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','0b137387f0a842f9b13d6c8c85c2351d','2026-03-24 22:57:25'),(249,'depthead','科室主任','127.0.0.1','内网','Other','Other',1,'登录成功','53f8052256cb4ed0b8877b814c874a4e','2026-03-24 22:57:44'),(250,'depthead','科室主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','7439fc969b554fb4a6abb4ea969099b4','2026-03-24 22:57:45'),(251,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','eb89e1476e5746cfa39ed92a401621a4','2026-03-24 22:58:35'),(252,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','92096e5431f44ae0b3496d6d6e4e0fc1','2026-03-24 22:58:36'),(253,'ethicssec','伦理秘书','127.0.0.1','内网','Other','Other',1,'登录成功','10a9861c31a84154b1675e6f1313af63','2026-03-24 22:59:18'),(254,'ethicssec','伦理秘书','127.0.0.1','内网','Edge','Windows',1,'登录成功','cd9a55e83a624f18b2dc1384564ae703','2026-03-24 22:59:19'),(255,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','c3b5438c9e6a431abad2e33f314945b6','2026-03-24 22:59:36'),(256,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','5fae8a4657f6448ea38ac484b32f19e8','2026-03-24 22:59:37'),(257,'ethicsmem','伦理委员','127.0.0.1','内网','Other','Other',1,'登录成功','2a53324344714374b77a3ed99f11dba7','2026-03-24 22:59:54'),(258,'ethicsmem','伦理委员','127.0.0.1','内网','Edge','Windows',1,'登录成功','56d06d11e4514c86803af3da0c331d3a','2026-03-24 22:59:54'),(259,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','1e58d60739554224b716d61e4a1f5363','2026-03-24 23:00:57'),(260,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','97f8abd6f7f44536857a5d18b50962e7','2026-03-24 23:00:57'),(261,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','90ed2d7ce5dd406a9e93200b50a51acd','2026-03-24 23:00:57'),(262,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','87816d4a07054ffd8faa6121214358a5','2026-03-24 23:00:57'),(263,'admin','系统管理员','127.0.0.1','内网','Other','Other',1,'登录成功','21a0cc3ca3694396b95045a250bfc37b','2026-03-24 23:03:14'),(264,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','2ff1e850b83e43caae8933858b2d6d5a','2026-03-24 23:03:14'),(265,'manager','科研管理员','127.0.0.1','内网','Other','Other',1,'登录成功','333781a914024aa78eb475d26e026fd0','2026-03-24 23:04:50'),(266,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','502a67d7fb7b414faecae4ee3d3ee8ac','2026-03-24 23:04:50'),(267,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','478049b838404356bf03e750adcd52ca','2026-03-24 23:06:06'),(268,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','db29cc8001e240d6b710d7ed9ff1f4cf','2026-03-24 23:06:07'),(269,'depthead','科室主任','127.0.0.1','内网','Other','Other',1,'登录成功','d4675bafe3794196b1d9fb89963fcd18','2026-03-24 23:06:26'),(270,'depthead','科室主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','57a3a5b8c3854289a05f0ce5cfc4b657','2026-03-24 23:06:26'),(271,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','1b0c4a6b44c44533aac65a2bb049241f','2026-03-24 23:07:14'),(272,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','b024ea12b35c439c87b16881fe791724','2026-03-24 23:07:14'),(273,'ethicssec','伦理秘书','127.0.0.1','内网','Other','Other',1,'登录成功','88827d784d1e477aabc159265f118611','2026-03-24 23:08:05'),(274,'ethicssec','伦理秘书','127.0.0.1','内网','Edge','Windows',1,'登录成功','77644d1ee5584e6f938f818004210c96','2026-03-24 23:08:06'),(275,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','e354238fa37249599a022da6acb8a700','2026-03-24 23:08:23'),(276,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','4e8c2df0c19343059ebe6c69b617465b','2026-03-24 23:08:23'),(277,'ethicsmem','伦理委员','127.0.0.1','内网','Other','Other',1,'登录成功','266d1218d7a242779a40d81b529852cf','2026-03-24 23:08:40'),(278,'ethicsmem','伦理委员','127.0.0.1','内网','Edge','Windows',1,'登录成功','cc314e14a0b7495287caea79d0a5a429','2026-03-24 23:08:41'),(279,'admin',NULL,'127.0.0.1','内网','Other','Other',0,'用户名或密码错误',NULL,'2026-03-25 00:56:47'),(280,'admin',NULL,'127.0.0.1','内网','Other','Other',0,'用户名或密码错误',NULL,'2026-03-25 00:57:05'),(281,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','95114766aa9d4723a1dc594c49950daf','2026-03-25 01:23:37'),(282,'depthead','科室主任','127.0.0.1','内网','Other','Other',1,'登录成功','f9797701852846e082e807c4f443b146','2026-03-25 01:23:37'),(283,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','ce9179b251cc48a2a4ed3db1f7758c70','2026-03-25 01:23:37'),(284,'manager','科研管理员','127.0.0.1','内网','Other','Other',1,'登录成功','324e6a49569f49879146a47013b019e2','2026-03-25 01:23:37'),(285,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','72406d5bb67e4121b3b057e502ae3a59','2026-03-25 01:23:37'),(286,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','aea3f516208948c89ce31cc88d73e6de','2026-03-25 01:23:52'),(287,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','f2097bf109e74c99830de6af3d462065','2026-03-25 01:23:52'),(288,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','27405c37bc9b473f993f475c805bc7ed','2026-03-25 01:23:52'),(289,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','596a6ab1320848a2b5c453104a42f051','2026-03-25 01:23:53'),(290,'admin','系统管理员','127.0.0.1','内网','Other','Other',1,'登录成功','1105b5254b31420fb52f3db1acd7e662','2026-03-25 01:25:01'),(291,'manager','科研管理员','127.0.0.1','内网','Other','Other',1,'登录成功','85aa83e49f7f49fab2ac1263cb36102e','2026-03-25 01:25:01'),(292,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','1433eba1530a4848af772318ba7221a9','2026-03-25 01:25:01'),(293,'depthead','科室主任','127.0.0.1','内网','Other','Other',1,'登录成功','7e4e52d8f7e147fe9b3575abc6e7ff2d','2026-03-25 01:25:01'),(294,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','3bac522c2d404520befd1f4c2b4eab2d','2026-03-25 01:25:01'),(295,'ethicssec','伦理秘书','127.0.0.1','内网','Other','Other',1,'登录成功','3ab536a52c264055a2a308951fac72cd','2026-03-25 01:25:01'),(296,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','0c3f102e48be4d64b3260b145c01b195','2026-03-25 01:25:01'),(297,'ethicsmem','伦理委员','127.0.0.1','内网','Other','Other',1,'登录成功','1b5113e8ae9949c3a9d98d819c39ee00','2026-03-25 01:25:02'),(298,'admin','系统管理员','127.0.0.1','内网','Other','Other',1,'登录成功','2c7c0478ef0e46f09701ce9289faf5d4','2026-03-25 01:25:20'),(299,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','700abee05e854c688324e44f60a938ac','2026-03-25 01:25:20'),(300,'manager','科研管理员','127.0.0.1','内网','Other','Other',1,'登录成功','bb68430a151c42578244ae34181bdb22','2026-03-25 01:26:47'),(301,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','15ef78fd19c44407a210215caa06c09c','2026-03-25 01:26:48'),(302,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','fb83d718cb514ae78ed6822395ae2604','2026-03-25 01:27:58'),(303,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','30dbb42f817e4a9192062a4032f17323','2026-03-25 01:27:58'),(304,'depthead','科室主任','127.0.0.1','内网','Other','Other',1,'登录成功','2e65840f1b8f47ce9398c0d43cf9b024','2026-03-25 01:28:18'),(305,'depthead','科室主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','e3fdf47535734c4f9976d0ab6bb5f902','2026-03-25 01:28:18'),(306,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','f4c031118a424d489fb7210633f41625','2026-03-25 01:29:04'),(307,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','07effdefad944943b7c4ab592b0a7547','2026-03-25 01:29:05'),(308,'ethicssec','伦理秘书','127.0.0.1','内网','Other','Other',1,'登录成功','7032e24859e447efb8bd0711d75787fc','2026-03-25 01:29:45'),(309,'ethicssec','伦理秘书','127.0.0.1','内网','Edge','Windows',1,'登录成功','8e2dc73513764cbf9d522e5301437cbe','2026-03-25 01:29:46'),(310,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','278bfcf0f4b94e1c8fdac5b4e2e7c554','2026-03-25 01:30:03'),(311,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','e60d1d804dd840b2a8ecef8cd8bb545f','2026-03-25 01:30:04'),(312,'ethicsmem','伦理委员','127.0.0.1','内网','Other','Other',1,'登录成功','4aad66b7370a41bba821748b307d7faf','2026-03-25 01:30:21'),(313,'ethicsmem','伦理委员','127.0.0.1','内网','Edge','Windows',1,'登录成功','a763939102c9456da4f7360464e336be','2026-03-25 01:30:22'),(314,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','7ca406e0f02b4d5ba233668eb24c0408','2026-03-30 21:28:08'),(315,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','49e56433c18f4eaea89e5c205295f09e','2026-03-30 21:28:35'),(316,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','7d3526394b4d4300a8fcedafa7135df8','2026-03-30 21:30:08'),(317,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','190dc5f8fecd4245a3615945ef80815c','2026-03-30 21:31:03'),(318,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','855af9c7107844849c013bdb3a16d4f3','2026-03-30 21:32:03'),(319,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','c3dce4c26c2d4e17bfe4c524b5f17e6c','2026-03-30 21:43:01'),(320,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','15d78f8373c340948427c64e9a7a234e','2026-03-30 21:44:53'),(321,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','200d9e75412140618df332206e980067','2026-03-30 21:59:03'),(322,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','5b1fc7c4fc714baca7816f2da70120ff','2026-03-31 00:59:27'),(323,'ethicschair',NULL,'127.0.0.1','内网','Edge','Windows',0,'验证码已过期',NULL,'2026-03-31 02:36:44'),(324,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','b401cf28bf1d45ba9165352bbd8e95ad','2026-03-31 02:36:49'),(325,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','4b3e0d719aec4a638a84e1c283b41856','2026-03-31 02:42:47'),(326,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','d8fc453f1949410f9b8f022cc422cdeb','2026-03-31 02:44:22'),(327,'researcher','科研人员','127.0.0.1','内网','Other','Windows',1,'登录成功','b960a6e65ab74ef2a9d4487e9036a416','2026-03-31 04:13:28'),(328,'finance','财务人员','127.0.0.1','内网','Other','Windows',1,'登录成功','4f944ab54bb04260b8a2cf58b0aa469b','2026-03-31 04:13:42'),(329,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','c003bce7b39e432ba6c7101bd686f3ea','2026-03-31 04:54:33'),(330,'researcher','科研人员','127.0.0.1','内网','Other','Windows',1,'登录成功','faa3c3531e0e4718a53a00f92bb62675','2026-03-31 05:14:38'),(331,'finance','财务人员','127.0.0.1','内网','Other','Windows',1,'登录成功','593242981d5d44febb58808be9ac46c4','2026-03-31 05:14:38'),(332,'researcher','科研人员','127.0.0.1','内网','Other','Windows',1,'登录成功','0901d002f81846dbb80330b3dd3d1b5f','2026-03-31 05:15:22'),(333,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','591d071a8cfb4b61b07eacc50219a0d4','2026-03-31 05:35:22'),(334,'researcher','科研人员','127.0.0.1','内网','Other','Windows',1,'登录成功','c6ec338902ae4746853067be43aa304a','2026-03-31 06:09:35'),(335,'finance','财务人员','127.0.0.1','内网','Other','Windows',1,'登录成功','c0750223610e4d33bfd4b93b36cfc953','2026-03-31 06:09:35'),(336,'finance',NULL,'127.0.0.1','内网','Edge','Windows',0,'验证码已过期',NULL,'2026-03-31 06:13:18'),(337,'finance',NULL,'127.0.0.1','内网','Edge','Windows',0,'验证码错误',NULL,'2026-03-31 06:13:25'),(338,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','5e13ed3082364b139b6fb83f9d0d046c','2026-03-31 06:13:32'),(339,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','5c5bb548c2944bde8e46c8be4c116304','2026-03-31 06:20:49'),(340,'finance',NULL,'127.0.0.1','内网','Edge','Windows',0,'验证码错误',NULL,'2026-03-31 06:21:10'),(341,'finance',NULL,'127.0.0.1','内网','Edge','Windows',0,'验证码错误',NULL,'2026-03-31 06:21:15'),(342,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','a12ab78f4003481ab26dcd7454454687','2026-03-31 06:21:22'),(343,'researcher','科研人员','127.0.0.1','内网','Other','Windows',1,'登录成功','a8fdd41d43524a84a5fa01e1eb0178d9','2026-03-31 06:29:35'),(344,'finance','财务人员','127.0.0.1','内网','Other','Windows',1,'登录成功','e19b22af7e444e1ea9b23a83e391fec7','2026-03-31 06:29:35'),(345,'admin',NULL,'127.0.0.1','内网','Edge','Windows',0,'用户名或密码错误',NULL,'2026-03-31 06:34:04'),(346,'admin',NULL,'127.0.0.1','内网','Edge','Windows',0,'用户名或密码错误',NULL,'2026-03-31 06:34:11'),(347,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','d0d3c9a3cafa4037ae5cd8cd5a705caf','2026-03-31 06:34:20'),(348,'researcher',NULL,'127.0.0.1','内网','Edge','Windows',0,'用户名或密码错误',NULL,'2026-03-31 06:34:40'),(349,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','3817dba91f4a4220ac06cd4c806ef0c9','2026-03-31 06:35:00'),(350,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','92c875e22179469cab9934aff5dcd56f','2026-03-31 19:12:12'),(351,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','a10dd6a52499447d9360373bd54ae7c3','2026-03-31 19:12:55'),(352,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','f8aa9f5cc94d4d30999744d3870edc3a','2026-03-31 19:13:48'),(353,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','dad628bd6a4a4ae18a0888d6cacfe5ab','2026-03-31 19:17:44'),(354,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','b3f68ccf06934a28943dfbd7fd32c9d1','2026-03-31 23:01:13'),(355,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','20e7e21f8111440fb6c0a41566920112','2026-04-01 04:34:07'),(356,'finance',NULL,'127.0.0.1','内网','Edge','Windows',0,'验证码错误',NULL,'2026-04-01 04:34:48'),(357,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','095564172c65493a89071978d5dd0b02','2026-04-01 04:34:54'),(358,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','c7bcd0275c9d496d8f7c599e436e8005','2026-04-01 04:36:31'),(359,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','3af86e54f9be4be5b72c93d31ca35910','2026-04-01 04:37:15'),(360,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','d11165c15c2e49f7bb88f5c49c7ed78c','2026-04-01 04:37:52'),(361,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','23fe6385e33b4c359306253f3bbb8359','2026-04-01 04:40:35'),(362,'admin',NULL,'127.0.0.1','内网','Other','Windows',0,'用户名或密码错误',NULL,'2026-04-01 04:44:55'),(363,'admin',NULL,'127.0.0.1','内网','Other','Windows',0,'用户名或密码错误',NULL,'2026-04-01 04:44:55'),(364,'admin',NULL,'127.0.0.1','内网','Other','Windows',0,'用户名或密码错误',NULL,'2026-04-01 04:45:51'),(365,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','e0b089d6173b4139a259dd0b62e8db5b','2026-04-01 05:27:24'),(366,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','a2c25e0b85fc4e8cb4e8954bb303196f','2026-04-01 05:27:52'),(367,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','d0508f5a8a2948cb8e268faf0ad670e9','2026-04-01 05:28:07'),(368,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','8d42ee514c6546848dc5c72086c07db6','2026-04-01 05:32:45'),(369,'admin',NULL,'127.0.0.1','内网','Other','Other',0,'用户名或密码错误',NULL,'2026-04-01 05:55:11'),(370,'admin','系统管理员','127.0.0.1','内网','Other','Other',1,'登录成功','b395fc6524aa408eb7eda5a516d57d48','2026-04-01 05:57:25'),(371,'manager','科研管理员','127.0.0.1','内网','Other','Other',1,'登录成功','04f923672a0b47f884fb21da96935cca','2026-04-01 05:57:25'),(372,'finance','财务人员','127.0.0.1','内网','Other','Other',1,'登录成功','29bf9fc2d4ee4032a2e2e8e7cd337c7a','2026-04-01 05:57:25'),(373,'depthead','科室主任','127.0.0.1','内网','Other','Other',1,'登录成功','5b90cc7c5ed947e084e6dc82460c5ec2','2026-04-01 05:57:25'),(374,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','d328ad64669645d4b8ccdbb38e5e96aa','2026-04-01 05:57:26'),(375,'ethicssec','伦理秘书','127.0.0.1','内网','Other','Other',1,'登录成功','445e1c4075dc446cb6f2f5f49d34dfca','2026-04-01 05:57:26'),(376,'ethicschair','伦理主任','127.0.0.1','内网','Other','Other',1,'登录成功','34c9c62f9e034a4a80515b09169610e1','2026-04-01 05:57:26'),(377,'ethicsmem','伦理委员','127.0.0.1','内网','Other','Other',1,'登录成功','6a7f9eef8ec046bab9e348cf194fc9bb','2026-04-01 05:57:26'),(378,'admin','系统管理员','127.0.0.1','内网','Other','Other',1,'登录成功','2cb7c348494345699d6458c46831b839','2026-04-01 05:59:03'),(379,'admin','系统管理员','127.0.0.1','内网','Other','Other',1,'登录成功','2dcebbda302a477b91f62c352cd3aa9e','2026-04-01 05:59:27'),(380,'researcher','科研人员','127.0.0.1','内网','Other','Other',1,'登录成功','93d89057e9e8402396b0048feb227e41','2026-04-01 05:59:27'),(381,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','93470cf85c964bb784dac60e9c197cbb','2026-04-01 16:00:37'),(382,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','a8c6065f2e55424fbc87da8ada9b6c41','2026-04-01 16:01:41'),(383,'admin','系统管理员','127.0.0.1','内网','Other','Other',1,'登录成功','237bb16fee884d58bcdad64651b9aaee','2026-04-01 16:07:50'),(384,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','63be2edaa3dd469688953178bbab9c72','2026-04-09 01:41:47'),(385,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','f8763baf905b4aa4ab2bbe0e36e8bed8','2026-04-10 20:20:59'),(386,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','e33f3b2870d44eb39bab793de2adc87c','2026-04-10 20:21:17'),(387,'admin',NULL,'127.0.0.1','内网','Edge','Windows',0,'验证码已过期',NULL,'2026-04-10 20:21:17'),(388,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','e27852d4d2964c90950208dcd4f31d06','2026-04-10 20:21:42'),(389,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','9a05751d6139435dbb213a5026faa01c','2026-04-10 20:22:08'),(390,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','40f1033e7f844e7788107f3693f4c788','2026-04-10 20:51:14'),(391,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','bbb1e795ee3a4c42a0692173f264c4be','2026-04-10 21:21:16'),(392,'finance',NULL,'127.0.0.1','内网','Edge','Windows',0,'验证码错误',NULL,'2026-04-27 20:20:25'),(393,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','44249f664546410892dba78de44f2a49','2026-04-27 20:20:31'),(394,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','d3b9ccfb8351402db3c99c6cf4461b8d','2026-04-28 00:24:29'),(395,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','48af0452d4ce4326a153dfe1deb9a801','2026-04-28 00:25:40'),(396,'depthead','科室主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','8cac9232cfe14d4d896dc58e3e389678','2026-04-28 00:25:59'),(397,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','9fbd71d3c34442338c6ca29cfbe751d7','2026-04-28 01:22:58'),(398,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','d65877164219431fafab17b7fc4cea6a','2026-04-28 01:23:25'),(399,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','143e4273f9ae4489841056b5759e9ea6','2026-04-28 14:40:42'),(400,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','d57b551674fd4fbda674a05e49aef089','2026-04-28 14:41:44'),(401,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','1cf207f6207145e997bf91decc16e559','2026-04-28 14:51:42'),(402,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','6692fdc048b9401a96af184c4a7e9824','2026-04-28 14:51:59'),(403,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','114020e1fa9e4c9491e7fc9e58ef7c2f','2026-04-28 14:52:54'),(404,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','3da7d370129a420fb92cfc4df0ac4ebf','2026-04-28 14:53:35'),(405,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','593ce1829fc14ed482154fd79c3e8e7b','2026-04-28 14:59:05'),(406,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','4e50c74236ce4deebbe077a407d59006','2026-04-28 14:59:58'),(407,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','d2453e31e7914bfd9d62bfbcd2eb038c','2026-04-28 15:30:04'),(408,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','8f50cdcdd7a4495a93da22d25b87eab3','2026-04-28 15:30:19'),(409,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','444d5182aaea4c94ad3f0ef08459bb3c','2026-04-28 15:35:20'),(410,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','7e6800ef48ec441d8d840bbbcc8f0416','2026-04-28 15:48:18'),(411,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','b962a46926164ca5a502d0ff8611e794','2026-04-28 15:48:54'),(412,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','f8eed4090ba34c6d8a42005c4f5a805f','2026-04-28 16:28:22'),(413,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','59b3f97696eb415eab76060bd8f5ac91','2026-04-28 22:54:10'),(414,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','4f22b37166e8421b97937f41fc66b093','2026-04-28 23:03:57'),(415,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','b2edd4ad72c74c178a348a1798b0414c','2026-04-28 23:11:51'),(416,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','655a4cd567d94a08b4f16101153f6666','2026-04-28 23:38:33'),(417,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','aa00bd87264341f9acfd83c97db85742','2026-04-28 23:38:54'),(418,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','30d85ecb0f52482992e26df99a575077','2026-04-28 23:39:13'),(419,'manager',NULL,'127.0.0.1','内网','Edge','Windows',0,'验证码错误',NULL,'2026-04-28 23:39:32'),(420,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','940ab87e89f04d9f953364275c947667','2026-04-28 23:39:38'),(421,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','9983b0140feb4adb893930f5adcab72d','2026-04-28 23:40:54'),(422,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','9ba7107cc8874478b57257ad9e06fc9f','2026-04-29 01:02:15'),(423,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','45c122f91bf6472f8b2c822fc72acf28','2026-04-29 01:37:16'),(424,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','3a292c50d08346adb6b836032058af28','2026-05-04 00:51:47'),(425,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','646017c77df54b448e670baeb41f58c0','2026-05-04 00:52:26'),(426,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','d47c2d7e72d34b35a70928da77b33347','2026-05-04 00:59:36'),(427,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','0f071ddc25754d2b810e7ed0122b064f','2026-05-04 01:00:56'),(428,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','b44bfed12e294cec89d206dd803cfcf2','2026-05-04 01:01:43'),(429,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','3ba991fca06b48f0941459d6e36d5d0c','2026-05-04 03:39:42'),(430,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','4f993436294b49f1a95727ec6074939f','2026-05-04 23:43:25'),(431,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','968ac1ce75e048c2a1f72e116da6b160','2026-05-04 23:43:52'),(432,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','da904650b71e4b01b84dc28287581489','2026-05-04 23:47:39'),(433,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','e05016c21b7f4e0a85e103bd3a504341','2026-05-04 23:54:14'),(434,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','05274c9a7e0a4a7fb97a1ea1417b4f81','2026-05-04 23:56:10'),(435,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','73a413ecef944619aeaae8ba17682eac','2026-05-09 00:09:06'),(436,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','62c059d4688d48c5a052b864ff0b5bef','2026-05-11 17:10:53'),(437,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','273f10e689c847b581bc27b70f5285fa','2026-05-11 17:11:14'),(438,'manager','科研管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','db1ebe38623e4668b1d2d73cd88be428','2026-05-11 17:12:04'),(439,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','1a90577cb97a4220a966efa77a59838b','2026-05-11 17:37:07'),(440,'finance',NULL,'127.0.0.1','内网','Edge','Windows',0,'验证码错误',NULL,'2026-05-11 17:58:11'),(441,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','e57495bd60834c62ba6eb982d99876b3','2026-05-11 17:58:17'),(442,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','6a27414e3c854016a213fb15966c9952','2026-05-11 17:58:44'),(443,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','4cf7e56869104a0fab56b30c36652743','2026-05-11 18:00:18'),(444,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','d40a37d4287d463abae6fee44d855070','2026-05-11 18:00:50'),(445,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','1d3fb2d85c744095aeb5ecca9c1a69d9','2026-05-11 18:01:03'),(446,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','1b829f6e6d5348ac90e3139ad6debb72','2026-05-11 18:01:16'),(447,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','ab80378598544b9ea5b1e76c099eedd3','2026-05-11 18:01:31'),(448,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','6ef7a619c34a47e9a7fe44a99cf9ef87','2026-05-11 18:01:53'),(449,'ethicschair','伦理主任','127.0.0.1','内网','Edge','Windows',1,'登录成功','e9f16507c595443ab48c3ade647a560d','2026-05-11 18:02:29'),(450,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','87ae7d40e7234f40b84ae774443859db','2026-05-11 18:02:54'),(451,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','8749eac487e1427db51837b042461f57','2026-05-11 18:03:30'),(452,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','8f380e33eb124cf28af43c5cce5f750a','2026-05-11 18:04:24'),(453,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','1a9e6a1075e442ae9cf3eb2983d4ee1b','2026-05-15 01:52:37'),(454,'admin',NULL,'127.0.0.1','内网','Edge','Windows',0,'验证码错误',NULL,'2026-05-15 03:17:35'),(455,'admin','系统管理员','127.0.0.1','内网','Edge','Windows',1,'登录成功','c9878446b4e242e79971fdf8733e9727','2026-05-15 03:28:18'),(456,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','d27d96669a3f4b1fb58b94e8bdc8ab6c','2026-05-15 04:15:04'),(457,'researcher','科研人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','c5f89286c8d14098bebe186dd032e135','2026-05-15 04:19:59'),(458,'finance','财务人员','127.0.0.1','内网','Edge','Windows',1,'登录成功','13d025ce34e549e1acc3bca2865769bd','2026-05-15 05:32:12');
/*!40000 ALTER TABLE `sys_login_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_menu`
--

DROP TABLE IF EXISTS `sys_menu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_menu` (
  `id` bigint NOT NULL,
  `parent_id` bigint NOT NULL DEFAULT '0',
  `name` varchar(64) NOT NULL,
  `path` varchar(128) NOT NULL,
  `icon` varchar(64) DEFAULT NULL,
  `permission` varchar(128) DEFAULT NULL,
  `sort_order` int NOT NULL DEFAULT '0',
  `enabled` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_sys_menu_parent` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Menu table';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_menu`
--

LOCK TABLES `sys_menu` WRITE;
/*!40000 ALTER TABLE `sys_menu` DISABLE KEYS */;
INSERT INTO `sys_menu` VALUES (1,0,'工作台','/dashboard','HomeFilled',NULL,1,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(2,0,'项目管理','/project','Folder',NULL,2,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(3,0,'经费管理','/fund','Money',NULL,3,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(4,0,'成果管理','/achievement','Trophy',NULL,4,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(5,0,'伦理审查','/ethics','Document',NULL,5,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(6,0,'系统管理','/system','Setting',NULL,6,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(11,1,'总览','/overview','DataAnalysis','dashboard:overview:view',1,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(21,2,'项目列表','/list','List','project:list:view',1,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(22,2,'项目申报','/apply','Plus','project:apply:submit',2,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(23,2,'项目审核','/review','Checked','project:review:audit',3,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(24,2,'进度监控','/progress-monitor','Monitor','project:monitor:view',4,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(25,2,'中期检查','/midterm-list','Calendar','project:midterm:view',6,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(26,2,'变更审批','/change-approval','Edit','project:change:audit',7,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(27,2,'结题验收','/finish-acceptance','Finished','project:finish:audit',8,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(28,2,'项目归档','/archive','Files','project:archive:view',9,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(30,2,'项目流程引擎','/process-engine','Setting','project:process-engine:view',3,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(31,3,'经费概览','/overview','Wallet','fund:overview:view',1,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(32,3,'预算管理','/budget','Money','fund:budget:manage',2,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(33,3,'到账登记','/arrival','Download','fund:arrival:manage',3,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(34,3,'报销管理（申请/审批/支付/冲销）','/reimbursement','Edit','fund:reimbursement:manage',4,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(35,3,'报销管理入口','/reimbursement-apply','Edit','fund:reimbursement:apply',5,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(36,3,'报销审批','/reimbursement-approval','Checked','fund:reimbursement:audit',6,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(37,3,'预算预警','/warning','Warning','fund:warning:view',7,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(38,3,'经费统计','/statistics','DataLine','fund:statistics:view',8,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(41,4,'成果列表','/list','List','achievement:list:view',1,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(42,4,'成果登记','/register','Plus','achievement:register:submit',2,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(43,4,'成果归档','/archive','Files','achievement:archive:view',3,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(44,4,'成果统计','/stats','DataLine','achievement:stats:view',4,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(51,5,'审查申请','/list','List','ethics:list:view',1,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(52,5,'审查申请（待审筛选）','/pending','Clock','ethics:pending:view',2,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(53,5,'任务分配','/assign','UserFilled','ethics:assign:dispatch',3,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(54,5,'伦理评审','/review','Checked','ethics:review:handle',4,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(55,5,'审查决议','/decision','Stamp','ethics:decision:handle',5,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(56,5,'审查档案','/archive','Files','ethics:archive:view',6,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(57,5,'审查统计','/stats','DataLine','ethics:stats:view',7,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(58,5,'委员管理','/committee','OfficeBuilding','ethics:committee:manage',8,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(61,6,'组织机构','/org','OfficeBuilding','system:org:manage',1,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(62,6,'用户管理','/user','User','system:user:manage',2,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(63,6,'角色权限','/role','Key','system:role:manage',3,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(64,6,'数据字典','/dict','Document','system:dict:manage',4,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(65,6,'系统日志','/log','List','system:log:view',5,1,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(66,6,'系统监控','/monitor','Monitor','system:monitor:view',6,1,'2026-03-06 19:50:24','2026-03-06 19:50:24');
/*!40000 ALTER TABLE `sys_menu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_oper_log`
--

DROP TABLE IF EXISTS `sys_oper_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_oper_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `module` varchar(32) DEFAULT NULL,
  `type` varchar(32) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `operator` varchar(64) DEFAULT NULL,
  `ip` varchar(64) DEFAULT NULL,
  `status` tinyint NOT NULL DEFAULT '1',
  `params_json` text,
  `result_json` text,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_sys_oper_log_module` (`module`),
  KEY `idx_sys_oper_log_created` (`created_at`)
) ENGINE=InnoDB AUTO_INCREMENT=470 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Operation logs';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_oper_log`
--

LOCK TABLES `sys_oper_log` WRITE;
/*!40000 ALTER TABLE `sys_oper_log` DISABLE KEYS */;
INSERT INTO `sys_oper_log` VALUES (464,'system','create','新增字典类型','admin','127.0.0.1',1,'{id=null, name=12, code=121, status=1, remark=12}','{\"id\":5}','2026-05-15 03:01:13'),(465,'system','delete','删除字典类型','admin','127.0.0.1',1,'{\"id\":5}','{}','2026-05-15 03:14:14'),(466,'system','create','新增组织机构','admin','127.0.0.1',1,'{id=null, name=1, code=123, type=hospital, parentId=null, leader=, phone=, sort=0, status=1, remark=}','{\"id\":6}','2026-05-15 03:16:21'),(467,'system','delete','删除组织机构','admin','127.0.0.1',1,'{\"id\":6}','{}','2026-05-15 03:16:26'),(468,'project','draft','保存项目草稿','researcher','127.0.0.1',1,'{name=123, type=key, level=provincial, source=123, department=心内科, leader=科研人员, phone=13800000004, email=researcher@yyky.local, duration=[2026-05-15, 2026-06-17], members=[{name=, title=, role=}], background=1231, objectives=123123, content=131231, innovation=312313, expectedResults=3, needsEthics=false, totalBudget=2, budgetDetails=[{category=, amount=0, description=}], budgetNote=, applicationFile=[], attachments=[], remark=, departmentId=3, departmentCode=CARDIOLOGY}','{\"id\":43}','2026-05-15 05:01:02'),(469,'project','draft','删除项目草稿','researcher','127.0.0.1',1,'{\"id\":43}','{}','2026-05-15 05:32:51');
/*!40000 ALTER TABLE `sys_oper_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role`
--

DROP TABLE IF EXISTS `sys_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(64) NOT NULL,
  `code` varchar(32) NOT NULL,
  `color` varchar(20) DEFAULT '#409eff',
  `sort_order` int NOT NULL DEFAULT '0',
  `status` tinyint NOT NULL DEFAULT '1',
  `is_system` tinyint(1) NOT NULL DEFAULT '0',
  `data_scope` tinyint NOT NULL DEFAULT '1',
  `dept_ids` varchar(1000) DEFAULT NULL,
  `remark` text,
  `deleted` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_role_code` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Role table';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role`
--

LOCK TABLES `sys_role` WRITE;
/*!40000 ALTER TABLE `sys_role` DISABLE KEYS */;
INSERT INTO `sys_role` VALUES (1,'系统管理员','admin','#f56c6c',1,1,1,1,NULL,'内置角色',0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(2,'科研管理人员','research_manager','#e6a23c',2,1,1,1,NULL,'内置角色',0,'2026-03-06 19:50:24','2026-04-28 14:59:42'),(3,'科室主任','department_head','#409eff',3,1,1,2,'3','内置角色',0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(4,'科研人员','researcher','#67c23a',4,1,1,4,NULL,'内置角色',0,'2026-03-06 19:50:24','2026-05-11 18:04:43'),(5,'伦理委员会','ethics_committee','#909399',5,1,1,5,'4','内置角色',0,'2026-03-06 19:50:24','2026-03-06 19:50:24'),(6,'财务人员','finance_staff','#2f54eb',6,1,1,1,'5','内置角色',0,'2026-03-06 19:50:24','2026-03-10 21:33:08');
/*!40000 ALTER TABLE `sys_role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role_menu`
--

DROP TABLE IF EXISTS `sys_role_menu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_code` varchar(32) NOT NULL,
  `menu_id` bigint NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_role_menu` (`role_code`,`menu_id`),
  KEY `fk_sys_role_menu_menu` (`menu_id`),
  CONSTRAINT `fk_sys_role_menu_menu` FOREIGN KEY (`menu_id`) REFERENCES `sys_menu` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=926 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Role-menu relation';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role_menu`
--

LOCK TABLES `sys_role_menu` WRITE;
/*!40000 ALTER TABLE `sys_role_menu` DISABLE KEYS */;
INSERT INTO `sys_role_menu` VALUES (234,'admin',6,'2026-03-10 21:32:51'),(235,'admin',61,'2026-03-10 21:32:51'),(236,'admin',62,'2026-03-10 21:32:51'),(237,'admin',63,'2026-03-10 21:32:51'),(238,'admin',64,'2026-03-10 21:32:51'),(239,'admin',65,'2026-03-10 21:32:51'),(240,'admin',66,'2026-03-10 21:32:51'),(256,'department_head',1,'2026-03-10 21:32:51'),(257,'department_head',2,'2026-03-10 21:32:51'),(258,'department_head',11,'2026-03-10 21:32:51'),(259,'department_head',21,'2026-03-10 21:32:51'),(260,'department_head',23,'2026-03-10 21:32:51'),(261,'department_head',24,'2026-03-10 21:32:51'),(262,'department_head',25,'2026-03-10 21:32:51'),(263,'department_head',26,'2026-03-10 21:32:51'),(264,'department_head',27,'2026-03-10 21:32:51'),(265,'department_head',30,'2026-03-10 21:32:51'),(286,'ethics_committee',1,'2026-03-10 21:32:51'),(287,'ethics_committee',5,'2026-03-10 21:32:51'),(288,'ethics_committee',11,'2026-03-10 21:32:51'),(289,'ethics_committee',51,'2026-03-10 21:32:51'),(290,'ethics_committee',52,'2026-03-10 21:32:51'),(291,'ethics_committee',53,'2026-03-10 21:32:51'),(292,'ethics_committee',54,'2026-03-10 21:32:51'),(293,'ethics_committee',55,'2026-03-10 21:32:51'),(294,'ethics_committee',56,'2026-03-10 21:32:51'),(295,'ethics_committee',57,'2026-03-10 21:32:51'),(296,'ethics_committee',58,'2026-03-10 21:32:51'),(301,'finance_staff',1,'2026-03-10 21:32:51'),(302,'finance_staff',3,'2026-03-10 21:32:51'),(303,'finance_staff',11,'2026-03-10 21:32:51'),(304,'finance_staff',31,'2026-03-10 21:32:51'),(305,'finance_staff',32,'2026-03-10 21:32:51'),(306,'finance_staff',33,'2026-03-10 21:32:51'),(307,'finance_staff',34,'2026-03-10 21:32:51'),(309,'finance_staff',36,'2026-03-10 21:32:51'),(310,'finance_staff',37,'2026-03-10 21:32:51'),(311,'finance_staff',38,'2026-03-10 21:32:51'),(760,'research_manager',1,'2026-04-28 15:48:37'),(761,'research_manager',2,'2026-04-28 15:48:37'),(762,'research_manager',3,'2026-04-28 15:48:37'),(763,'research_manager',4,'2026-04-28 15:48:37'),(764,'research_manager',11,'2026-04-28 15:48:37'),(765,'research_manager',21,'2026-04-28 15:48:37'),(766,'research_manager',23,'2026-04-28 15:48:37'),(767,'research_manager',24,'2026-04-28 15:48:37'),(768,'research_manager',25,'2026-04-28 15:48:37'),(769,'research_manager',26,'2026-04-28 15:48:37'),(770,'research_manager',27,'2026-04-28 15:48:37'),(771,'research_manager',28,'2026-04-28 15:48:37'),(772,'research_manager',30,'2026-04-28 15:48:37'),(773,'research_manager',31,'2026-04-28 15:48:37'),(774,'research_manager',38,'2026-04-28 15:48:37'),(775,'research_manager',41,'2026-04-28 15:48:37'),(776,'research_manager',43,'2026-04-28 15:48:37'),(777,'research_manager',44,'2026-04-28 15:48:37'),(913,'researcher',1,'2026-05-11 18:04:43'),(914,'researcher',2,'2026-05-11 18:04:43'),(915,'researcher',3,'2026-05-11 18:04:43'),(916,'researcher',4,'2026-05-11 18:04:43'),(917,'researcher',11,'2026-05-11 18:04:43'),(918,'researcher',21,'2026-05-11 18:04:43'),(919,'researcher',22,'2026-05-11 18:04:43'),(920,'researcher',24,'2026-05-11 18:04:43'),(921,'researcher',32,'2026-05-11 18:04:43'),(922,'researcher',34,'2026-05-11 18:04:43'),(923,'researcher',35,'2026-05-11 18:04:43'),(924,'researcher',36,'2026-05-11 18:04:43'),(925,'researcher',41,'2026-05-11 18:04:43');
/*!40000 ALTER TABLE `sys_role_menu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user`
--

DROP TABLE IF EXISTS `sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(64) NOT NULL,
  `password` varchar(255) NOT NULL,
  `name` varchar(64) NOT NULL,
  `role` varchar(32) NOT NULL,
  `dept_id` bigint DEFAULT NULL,
  `department` varchar(64) DEFAULT NULL,
  `ethics_sub_role` varchar(32) DEFAULT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `email` varchar(128) DEFAULT NULL,
  `status` tinyint NOT NULL DEFAULT '1',
  `remark` text,
  `last_login` datetime DEFAULT NULL,
  `deleted` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_user_username` (`username`),
  KEY `idx_sys_user_role` (`role`),
  KEY `idx_sys_user_dept` (`dept_id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='User table';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user`
--

LOCK TABLES `sys_user` WRITE;
/*!40000 ALTER TABLE `sys_user` DISABLE KEYS */;
INSERT INTO `sys_user` VALUES (1,'admin','{bcrypt}$2a$10$MwN05IjI87UW9prkMfKP9uoDWBOUfntdR/g9ijv920SGZgir/iB72','系统管理员','admin',2,'科研管理部',NULL,'13800000001','admin@yyky.local',1,'系统内置账号','2026-05-15 03:28:18',0,'2026-03-06 19:50:24','2026-05-15 03:28:18'),(2,'manager','{bcrypt}$2a$10$f3.1tzpr1lp0FCt6C.a/4O1sBIZuqSql8df87NEoGS5ILKAJFbx.e','科研管理员','research_manager',2,'科研管理部',NULL,'13800000002','manager@yyky.local',1,NULL,'2026-05-11 17:12:04',0,'2026-03-06 19:50:24','2026-05-11 17:12:04'),(3,'finance','{bcrypt}$2a$10$Xk9TGuGe0iKe/C2lWVJMDeCIIP2n0oel7M/zi5/SKN2h3nqoPEP8e','财务人员','finance_staff',5,'财务部',NULL,'13800000008','finance@yyky.local',1,NULL,'2026-05-15 05:32:12',0,'2026-03-06 19:50:24','2026-05-15 05:32:12'),(4,'depthead','{bcrypt}$2a$10$OZCrs/M0LIhcVXGapmE4Z.d49yEgRS0QYvcYWK5393dijf0Dp9.C2','科室主任','department_head',3,'心内科',NULL,'13800000003','dept@yyky.local',1,NULL,'2026-04-28 00:25:59',0,'2026-03-06 19:50:24','2026-04-28 00:25:59'),(5,'researcher','{bcrypt}$2a$10$8mrrcf1XJljuJBO2WRvzHuP.LcM9LXiLx9oHuXE.k8ivEiiVQqZIi','科研人员','researcher',3,'心内科',NULL,'13800000004','researcher@yyky.local',1,NULL,'2026-05-15 04:19:59',0,'2026-03-06 19:50:24','2026-05-15 04:19:59'),(6,'ethicssec','{bcrypt}$2a$10$MXJb3abbv1Abp2pECacGSetEFdUmJDZ/X0sTwur3pfpP/3/pHNjoG','伦理秘书','ethics_committee',4,'伦理委员会','ethics_secretary','13800000005','ethicssec@yyky.local',1,NULL,'2026-04-01 05:57:26',0,'2026-03-06 19:50:24','2026-04-01 05:57:26'),(7,'ethicschair','{bcrypt}$2a$10$i8W/wweGYuOhMsmxyZVTyuF3KxZvmtqMa1680j0ttmCByMci9tfa2','伦理主任','ethics_committee',4,'伦理委员会','ethics_chairman','13800000006','ethicschair@yyky.local',1,NULL,'2026-05-11 18:02:29',0,'2026-03-06 19:50:24','2026-05-11 18:02:29'),(8,'ethicsmem','{bcrypt}$2a$10$Ec5VGkcR3ocJ5/rNodLwxO661maXLkhvkRqsJtdvSGy69RuiOqLte','伦理委员','ethics_committee',4,'伦理委员会','ethics_member','13800000007','ethicsmem@yyky.local',1,NULL,'2026-04-01 05:57:26',0,'2026-03-06 19:50:24','2026-04-01 05:57:26');
/*!40000 ALTER TABLE `sys_user` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-05-15 21:11:49
