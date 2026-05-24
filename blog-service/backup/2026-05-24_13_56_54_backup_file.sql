-- MySQL dump 10.13  Distrib 8.2.0, for macos13 (arm64)
--
-- Host: localhost    Database: personal_blog
-- ------------------------------------------------------
-- Server version	8.2.0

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
-- Table structure for table `bill_categories`
--

DROP TABLE IF EXISTS `bill_categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bill_categories` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `category_name` varchar(255) COLLATE utf8mb4_bin NOT NULL COMMENT '类别名称',
  `parent_id` int DEFAULT NULL COMMENT '父类别ID',
  `bill_type` varchar(255) COLLATE utf8mb4_bin NOT NULL COMMENT '账单类型',
  `icon` varchar(255) COLLATE utf8mb4_bin NOT NULL COMMENT '图标',
  `user_id` int NOT NULL COMMENT '用户ID',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=55 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='收入类别表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bill_categories`
--

LOCK TABLES `bill_categories` WRITE;
/*!40000 ALTER TABLE `bill_categories` DISABLE KEYS */;
INSERT INTO `bill_categories` VALUES (23,'工资',NULL,'INCOME','#icon-i020',1,'2024-05-02 07:23:48','2024-05-02 07:23:48'),(25,'日常',NULL,'EXPEND','#icon-i026',1,'2024-05-02 07:55:55','2024-05-02 08:26:08'),(29,'下馆子',19,'EXPEND','#icon-i007',1,'2024-05-02 08:28:48','2024-05-02 08:28:48'),(30,'超市购物',25,'EXPEND','#icon-i004',1,'2024-05-02 08:29:19','2024-05-02 08:29:19'),(31,'工资',23,'INCOME','#icon-i020',1,'2024-05-02 08:37:35','2024-05-02 08:37:35'),(32,'橙子',NULL,'EXPEND','#icon-i002',1,'2024-05-02 16:23:09','2024-05-02 16:23:09'),(33,'奶粉',32,'EXPEND','#icon-i003',1,'2024-05-02 16:23:30','2024-05-02 16:23:30'),(34,'衣服',32,'EXPEND','#icon-i012',1,'2024-05-02 16:23:43','2024-05-02 16:23:43'),(37,'3',25,'EXPEND','#icon-i009',1,'2024-05-02 16:29:51','2024-05-02 16:29:51'),(38,'5',25,'EXPEND','#icon-i015',1,'2024-05-02 16:29:57','2024-05-02 16:29:57'),(39,'21',25,'EXPEND','#icon-i010',1,'2024-05-02 16:30:01','2024-05-02 16:30:01'),(40,'22',25,'EXPEND','#icon-i014',1,'2024-05-02 16:30:06','2024-05-02 16:30:06'),(41,'21',25,'EXPEND','#icon-i016',1,'2024-05-02 16:30:10','2024-05-02 16:30:10'),(42,'搜索',25,'EXPEND','#icon-i003',1,'2024-05-02 16:31:59','2024-05-02 16:31:59'),(43,'11',25,'EXPEND','#icon-i010',1,'2024-05-02 16:32:03','2024-05-02 16:32:03'),(44,'3',25,'EXPEND','#icon-i010',1,'2024-05-02 16:32:08','2024-05-02 16:32:08'),(45,'22',25,'EXPEND','#icon-i009',1,'2024-05-02 16:32:12','2024-05-02 16:32:12'),(46,'1',25,'EXPEND','#icon-i004',1,'2024-05-02 16:32:16','2024-05-02 16:32:16'),(47,'22',25,'EXPEND','#icon-i004',1,'2024-05-02 16:32:20','2024-05-02 16:32:20');
/*!40000 ALTER TABLE `bill_categories` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bill_records`
--

DROP TABLE IF EXISTS `bill_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bill_records` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `category_id` int DEFAULT NULL COMMENT '类别ID',
  `user_id` int DEFAULT NULL COMMENT '用户ID',
  `bill_type` varchar(255) COLLATE utf8mb4_bin NOT NULL COMMENT '账单类型',
  `record_time` varchar(255) COLLATE utf8mb4_bin NOT NULL COMMENT '记录时间',
  `record_amount` decimal(10,2) DEFAULT NULL COMMENT '记录金额',
  `note` text COLLATE utf8mb4_bin COMMENT '备注',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=64 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='收入类别表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bill_records`
--

LOCK TABLES `bill_records` WRITE;
/*!40000 ALTER TABLE `bill_records` DISABLE KEYS */;
INSERT INTO `bill_records` VALUES (46,30,1,'EXPEND','2024/5/2 16:36:58',269.00,'','2024-05-02 08:37:04','2024-05-02 08:37:04'),(47,42,1,'EXPEND','2024/5/2 16:37:39',100.00,'','2024-05-02 08:37:47','2024-05-10 15:12:18'),(48,33,1,'EXPEND','2024/5/3 01:10:20',586.00,'','2024-05-02 17:13:39','2024-05-02 17:13:39'),(49,42,1,'EXPEND','2024/5/3 17:40:15',12.00,'','2024-05-03 09:41:14','2024-05-03 09:41:14'),(50,34,1,'EXPEND','2024/5/3 17:41:21',200.00,'','2024-05-03 09:41:32','2024-05-03 09:41:32'),(57,30,1,'EXPEND','2024/5/3 18:00:37',22.00,'','2024-05-03 10:00:42','2024-05-03 10:00:42'),(61,30,1,'EXPEND','2024/5/10 00:00:00',22.00,'我编辑了啊','2024-05-10 12:49:05','2024-05-10 15:11:34'),(62,33,1,'EXPEND','2024/5/12 00:00:00',550.00,'','2024-05-10 12:49:17','2024-05-10 15:15:39'),(63,34,1,'EXPEND','2024/5/7 00:00:00',22.00,'','2024-05-10 12:49:32','2024-05-10 12:49:32');
/*!40000 ALTER TABLE `bill_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `person_album`
--

DROP TABLE IF EXISTS `person_album`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `person_album` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `album_name` varchar(255) COLLATE utf8mb4_bin NOT NULL COMMENT '相册名称',
  `album_photo_path` varchar(255) COLLATE utf8mb4_bin NOT NULL COMMENT '封面照片路径',
  `description` text COLLATE utf8mb4_bin COMMENT '相册描述',
  `creator_id` int NOT NULL COMMENT '创建者ID',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '删除标志',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='相册表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `person_album`
--

LOCK TABLES `person_album` WRITE;
/*!40000 ALTER TABLE `person_album` DISABLE KEYS */;
INSERT INTO `person_album` VALUES (3,'我和橙子','',NULL,1,0,'2024-03-24 23:24:31','2024-04-01 00:29:18'),(4,'美丽风景','http://localhost:8080/blog/blog/uploadFile/articles/1/THUMBNAIL/ea50ac8bf68372ac255a3b3c50312ef8.jpg',NULL,1,0,'2024-03-26 00:14:48','2024-03-29 23:33:44');
/*!40000 ALTER TABLE `person_album` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `person_article`
--

DROP TABLE IF EXISTS `person_article`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `person_article` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `author` varchar(128) COLLATE utf8mb4_bin NOT NULL COMMENT '作者',
  `title` varchar(255) COLLATE utf8mb4_bin NOT NULL COMMENT '文章标题',
  `user_id` int NOT NULL COMMENT '用户id',
  `category_id` int NOT NULL COMMENT '分类id',
  `content` longtext COLLATE utf8mb4_bin COMMENT '文章内容',
  `views` bigint NOT NULL DEFAULT '0' COMMENT '文章浏览量',
  `total_words` bigint NOT NULL DEFAULT '0' COMMENT '文章总字数',
  `commentable_id` int DEFAULT NULL COMMENT '评论id',
  `art_status` varchar(128) COLLATE utf8mb4_bin NOT NULL COMMENT 'PUBLISH-全部可见, ONLYME-仅我可见, 草稿-DRAFT',
  `description` varchar(255) COLLATE utf8mb4_bin NOT NULL COMMENT '描述',
  `image_url` varchar(255) COLLATE utf8mb4_bin NOT NULL COMMENT '文章logo',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='文章管理表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `person_article`
--

LOCK TABLES `person_article` WRITE;
/*!40000 ALTER TABLE `person_article` DISABLE KEYS */;
INSERT INTO `person_article` VALUES (4,'testuser','请问恶趣味俄区',3,1,'[{\"type\":\"paragraph\",\"children\":[{\"text\":\"呵呵\"}]}]',0,49,0,'PUBLISH','111','http://localhost:8080/blog/blog/uploadFile/articles/dad639efe968f5da71d73f57a6cac6fd.jpg','2026-05-23 20:10:45','2026-05-24 10:09:53');
/*!40000 ALTER TABLE `person_article` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `person_article_tag`
--

DROP TABLE IF EXISTS `person_article_tag`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `person_article_tag` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `tag_id` int NOT NULL COMMENT '标签id',
  `article_id` int NOT NULL COMMENT '文章id',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='文章和标签关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `person_article_tag`
--

LOCK TABLES `person_article_tag` WRITE;
/*!40000 ALTER TABLE `person_article_tag` DISABLE KEYS */;
INSERT INTO `person_article_tag` VALUES (2,2,2,'2026-05-23 19:42:18','2026-05-23 19:42:18');
/*!40000 ALTER TABLE `person_article_tag` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `person_category`
--

DROP TABLE IF EXISTS `person_category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `person_category` (
  `category_id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `category_name` varchar(128) COLLATE utf8mb4_bin NOT NULL COMMENT '分类名称',
  `parent_category_id` int DEFAULT '0' COMMENT '父分类ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`category_id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='文章分类管理表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `person_category`
--

LOCK TABLES `person_category` WRITE;
/*!40000 ALTER TABLE `person_category` DISABLE KEYS */;
INSERT INTO `person_category` VALUES (1,'未分类',0,'2026-05-23 19:37:59','2026-05-23 19:37:59'),(3,'生活随笔',0,'2026-05-23 20:30:14','2026-05-23 20:30:14'),(6,'前端1',2,'2026-05-23 20:30:14','2026-05-23 20:33:11'),(8,'学习',0,'2026-05-23 20:39:30','2026-05-23 20:39:30'),(9,'Java',8,'2026-05-23 20:39:35','2026-05-23 20:39:35'),(10,'root2',-1,'2026-05-23 20:40:01','2026-05-23 20:40:01'),(11,'root',-1,'2026-05-23 20:40:06','2026-05-23 20:40:06'),(12,'root111',-1,'2026-05-23 20:40:14','2026-05-23 20:40:14');
/*!40000 ALTER TABLE `person_category` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `person_comments`
--

DROP TABLE IF EXISTS `person_comments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `person_comments` (
  `comment_id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `content` varchar(255) COLLATE utf8mb4_bin NOT NULL COMMENT '评论内容',
  `author_id` int NOT NULL COMMENT '评论作者的用户ID',
  `nickname` varchar(64) COLLATE utf8mb4_bin NOT NULL COMMENT '昵称',
  `article_id` int NOT NULL COMMENT '评论所属文章的ID',
  `parent_comment_id` int DEFAULT NULL COMMENT '父评论的ID，用于表示回复关系，可为NULL表示顶级评论',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`comment_id`)
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='文章评论管理表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `person_comments`
--

LOCK TABLES `person_comments` WRITE;
/*!40000 ALTER TABLE `person_comments` DISABLE KEYS */;
INSERT INTO `person_comments` VALUES (1,'666',-1,'老王',73,NULL,'2024-04-05 01:55:34','2024-04-05 01:55:34'),(2,'222',-1,'11',73,NULL,'2024-04-05 01:58:49','2024-04-05 01:58:49'),(3,'231',-1,'113',73,NULL,'2024-04-05 01:59:00','2024-04-05 01:59:00'),(4,'1231',-1,'321',73,NULL,'2024-04-05 01:59:33','2024-04-05 01:59:33'),(5,'asds',-1,'asd',73,NULL,'2024-04-05 16:05:12','2024-04-05 16:05:12'),(6,'222',-1,'222',73,NULL,'2024-04-05 16:28:47','2024-04-05 16:28:47'),(7,'111',-1,'11',73,NULL,'2024-04-05 16:56:07','2024-04-05 16:56:07'),(8,'ss',-1,'aa',73,NULL,'2024-04-05 16:56:12','2024-04-05 16:56:12'),(9,'ss',-1,'aa',73,NULL,'2024-04-05 16:58:18','2024-04-05 16:58:18'),(10,'232',-1,'123',73,NULL,'2024-04-05 16:58:29','2024-04-05 16:58:29'),(11,'232',-1,'123',73,NULL,'2024-04-05 16:59:36','2024-04-05 16:59:36'),(20,'写的真好，赞👍🏻',-1,'小黄鱼',73,NULL,'2024-04-07 21:10:12','2024-04-07 21:10:12'),(21,'哈哈哈，我来了☺️',-1,'美滋滋',73,NULL,'2024-04-07 21:10:35','2024-04-07 21:10:35'),(25,'2',-1,'2',74,NULL,'2024-04-09 23:04:45','2024-04-09 23:04:45'),(26,'中华人民共和国文化部申报的清明节经国务院批准列入第一批国家级非物质文化遗产名录',-1,'中华人民共和国文化部申报的清明节经国务院批准列入第一批国家级非物质文化遗产名录',74,NULL,'2024-04-09 23:11:42','2024-04-09 23:11:42');
/*!40000 ALTER TABLE `person_comments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `person_database_backup`
--

DROP TABLE IF EXISTS `person_database_backup`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `person_database_backup` (
  `sql_file_name` varchar(255) COLLATE utf8mb4_bin NOT NULL COMMENT '数据库备份文件名称',
  `save_addr` varchar(255) COLLATE utf8mb4_bin DEFAULT '' COMMENT '保存地址',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`sql_file_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='数据库备份表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `person_database_backup`
--

LOCK TABLES `person_database_backup` WRITE;
/*!40000 ALTER TABLE `person_database_backup` DISABLE KEYS */;
INSERT INTO `person_database_backup` VALUES ('2026-05-23_22_41_53_backup_file.sql','./backup/2026-05-23_22_41_53_backup_file.sql','2026-05-23 22:41:54','2026-05-23 22:41:54'),('2026-05-23_22_48_32_backup_file.sql','./backup/2026-05-23_22_48_32_backup_file.sql','2026-05-23 22:48:33','2026-05-23 22:48:33');
/*!40000 ALTER TABLE `person_database_backup` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `person_event`
--

DROP TABLE IF EXISTS `person_event`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `person_event` (
  `event_id` int NOT NULL AUTO_INCREMENT,
  `create_time` datetime(6) DEFAULT NULL,
  `update_time` datetime(6) NOT NULL,
  `all_day` bit(1) DEFAULT NULL,
  `category` varchar(255) DEFAULT NULL,
  `complete_time` datetime(6) DEFAULT NULL,
  `create_by` varchar(255) DEFAULT NULL,
  `end_time` datetime(6) DEFAULT NULL,
  `event_color` varchar(255) DEFAULT NULL,
  `reminder_email` varchar(500) DEFAULT NULL COMMENT '邮件提醒地址，多个用逗号分隔',
  `event_notes` varchar(255) DEFAULT NULL,
  `event_title` varchar(255) DEFAULT NULL,
  `is_deleted` bit(1) DEFAULT NULL,
  `last_reminder_time` datetime(6) DEFAULT NULL,
  `location` varchar(255) DEFAULT NULL,
  `priority` varchar(255) DEFAULT NULL,
  `recurrence_interval` int DEFAULT NULL,
  `recurrence_type` varchar(255) DEFAULT NULL,
  `reminder_minutes_before` int DEFAULT NULL,
  `is_reminder_sent` bit(1) DEFAULT NULL,
  `reminder_type` varchar(255) DEFAULT NULL,
  `start_time` datetime(6) DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  `user_id` int DEFAULT NULL,
  PRIMARY KEY (`event_id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `person_event`
--

LOCK TABLES `person_event` WRITE;
/*!40000 ALTER TABLE `person_event` DISABLE KEYS */;
INSERT INTO `person_event` VALUES (1,'2026-05-23 23:34:27.072000','2026-05-23 23:34:27.072000',_binary '\0','WORK',NULL,'testuser',NULL,'#E6A23C',NULL,'包括功能设计和技术方案','完成项目需求文档',_binary '',NULL,'公司会议室A','URGENT',NULL,NULL,60,_binary '\0','SMS',NULL,'PENDING',3),(2,'2026-05-23 23:34:43.461000','2026-05-23 23:34:43.461000',_binary '\0','HEALTH',NULL,'testuser',NULL,'#67C23A',NULL,'每周三健身日','健身训练',_binary '',NULL,'健身房','MEDIUM',1,'WEEKLY',30,_binary '\0','APP_PUSH',NULL,'PENDING',3),(3,'2026-05-23 23:37:20.514000','2026-05-23 23:37:20.514000',_binary '\0','WORK',NULL,'testuser',NULL,'#E6A23C',NULL,'包括功能设计和技术方案','完成项目需求文档',_binary '',NULL,'公司会议室A','URGENT',NULL,NULL,60,_binary '\0','SMS',NULL,'PENDING',3),(4,'2026-05-23 23:42:26.783000','2026-05-23 23:42:26.783000',_binary '\0','WORK','2026-05-23 23:43:04.047000','testuser','2026-05-25 18:00:00.000000','#E6A23C',NULL,'功能设计技术方案','完成项目需求文档',_binary '\0',NULL,'公司会议室A','URGENT',NULL,NULL,60,_binary '','SMS','2026-05-25 09:00:00.000000','COMPLETED',3),(5,'2026-05-23 23:42:38.391000','2026-05-23 23:42:38.391000',_binary '\0','HEALTH','2026-05-24 10:08:33.248000',NULL,'2026-05-26 22:00:00.000000','#E6A23C',NULL,'每周三五健身日','健身训练(已更新)',_binary '\0',NULL,'健身房2楼','HIGH',2,'WEEKLY',15,_binary '','APP_PUSH','2026-05-26 19:00:00.000000','COMPLETED',3),(6,'2026-05-24 10:09:28.732000','2026-05-24 10:09:28.732000',_binary '\0','HEALTH',NULL,'testuser','2026-05-25 20:08:58.000000','#409EFF',NULL,'','明天去健身',_binary '',NULL,'西安','HIGH',1,NULL,30,_binary '\0','SMS','2026-05-24 10:08:56.000000','PENDING',3),(7,'2026-05-24 12:48:13.857290','2026-05-24 12:48:13.857328',_binary '\0','PERSONAL',NULL,'testuser','2026-05-24 12:50:33.000000','#409EFF',NULL,'哈哈哈哈哈','测试邮件发送',_binary '\0',NULL,'','HIGH',1,NULL,0,_binary '\0','EMAIL','2026-05-24 12:50:33.000000','PENDING',3),(8,'2026-05-24 13:18:55.461446','2026-05-24 13:18:55.461472',_binary '\0','PERSONAL',NULL,'testuser','2026-05-24 13:18:44.000000','#409EFF',NULL,'','测试事务状态',_binary '\0',NULL,'','HIGH',1,NULL,0,_binary '\0','EMAIL','2026-05-24 13:18:43.000000','PENDING',3),(9,'2026-05-24 13:22:19.174057','2026-05-24 13:22:19.174070',_binary '\0','HEALTH',NULL,'testuser','2026-05-24 13:22:15.000000','#409EFF',NULL,'','收拾收拾',_binary '\0',NULL,'','URGENT',1,NULL,30,_binary '\0','EMAIL','2026-05-24 13:22:13.000000','PENDING',3),(10,'2026-05-24 13:33:44.101781','2026-05-24 13:33:44.101802',_binary '\0','PERSONAL',NULL,'testuser','2026-05-25 14:33:39.000000','#409EFF','838812905@qq.com','111111','111',_binary '\0',NULL,'','HIGH',1,NULL,0,_binary '\0','EMAIL','2026-05-24 13:58:38.000000','PENDING',3);
/*!40000 ALTER TABLE `person_event` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `person_login_log`
--

DROP TABLE IF EXISTS `person_login_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `person_login_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '登录访问id',
  `login_name` varchar(50) COLLATE utf8mb4_bin DEFAULT '' COMMENT '登录账号',
  `ip_address` varchar(128) COLLATE utf8mb4_bin DEFAULT '' COMMENT '登录IP地址',
  `login_location` varchar(255) COLLATE utf8mb4_bin DEFAULT '' COMMENT '登录地点',
  `browser_type` varchar(50) COLLATE utf8mb4_bin DEFAULT '' COMMENT '浏览器类型',
  `os` varchar(50) COLLATE utf8mb4_bin DEFAULT '' COMMENT '操作系统',
  `login_status` tinyint DEFAULT '0' COMMENT '登录状态，默认0, 0-成功, 1-失败',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='登录日志表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `person_login_log`
--

LOCK TABLES `person_login_log` WRITE;
/*!40000 ALTER TABLE `person_login_log` DISABLE KEYS */;
INSERT INTO `person_login_log` VALUES (1,'testuser','0:0:0:0:0:0:0:1','','Downloading Tool','Unknown',0,'2026-05-23 19:17:49','2026-05-23 19:17:49'),(2,'testuser','0:0:0:0:0:0:0:1','','Downloading Tool','Unknown',0,'2026-05-23 19:17:56','2026-05-23 19:17:56'),(3,'autotest_1779535075','0:0:0:0:0:0:0:1','','Downloading Tool','Unknown',0,'2026-05-23 19:17:56','2026-05-23 19:17:56'),(4,'testuser','0:0:0:0:0:0:0:1','','Chrome 14','Mac OS X',0,'2026-05-23 19:18:15','2026-05-23 19:18:15'),(5,'testuser','0:0:0:0:0:0:0:1','','Chrome 14','Mac OS X',0,'2026-05-23 22:41:18','2026-05-23 22:41:18'),(6,'testuser','0:0:0:0:0:0:0:1','','Downloading Tool','Unknown',0,'2026-05-23 23:33:44','2026-05-23 23:33:44'),(7,'testuser','0:0:0:0:0:0:0:1','','Downloading Tool','Unknown',0,'2026-05-23 23:37:09','2026-05-23 23:37:09'),(8,'testuser','0:0:0:0:0:0:0:1','','Downloading Tool','Unknown',0,'2026-05-23 23:38:42','2026-05-23 23:38:42'),(9,'testuser','0:0:0:0:0:0:0:1','','Downloading Tool','Unknown',0,'2026-05-23 23:41:52','2026-05-23 23:41:52'),(10,'testuser','0:0:0:0:0:0:0:1','','Chrome 14','Mac OS X',0,'2026-05-23 23:47:41','2026-05-23 23:47:41'),(11,'testuser','0:0:0:0:0:0:0:1','','Chrome 14','Mac OS X',0,'2026-05-24 10:08:16','2026-05-24 10:08:16'),(12,'testuser','0:0:0:0:0:0:0:1','','Chrome 14','Mac OS X',0,'2026-05-24 10:30:12','2026-05-24 10:30:12'),(13,'testuser','0:0:0:0:0:0:0:1','','Chrome 14','Mac OS X',0,'2026-05-24 12:14:30','2026-05-24 12:14:30'),(14,'testuser','0:0:0:0:0:0:0:1','','Chrome 14','Mac OS X',0,'2026-05-24 13:21:40','2026-05-24 13:21:40');
/*!40000 ALTER TABLE `person_login_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `person_notice`
--

DROP TABLE IF EXISTS `person_notice`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `person_notice` (
  `notice_id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `notice_title` varchar(255) COLLATE utf8mb4_bin NOT NULL COMMENT '公告标题',
  `notice_type` varchar(255) COLLATE utf8mb4_bin NOT NULL COMMENT '公告类型，默认0, 0-公告, 1-通知, 2-提醒',
  `notice_status` tinyint NOT NULL DEFAULT '0' COMMENT '状态，默认0, 0-正常, 1-关闭',
  `notice_content` text COLLATE utf8mb4_bin COMMENT '公告内容',
  `create_by` varchar(128) COLLATE utf8mb4_bin NOT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`notice_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='通知公告表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `person_notice`
--

LOCK TABLES `person_notice` WRITE;
/*!40000 ALTER TABLE `person_notice` DISABLE KEYS */;
INSERT INTO `person_notice` VALUES (1,'11','2',0,'[{\"type\":\"paragraph\",\"children\":[{\"text\":\"11\"}]}]','testuser','2026-05-23 21:17:42','2026-05-23 21:19:47');
/*!40000 ALTER TABLE `person_notice` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `person_operation_log`
--

DROP TABLE IF EXISTS `person_operation_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `person_operation_log` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `operation_ip` varchar(128) COLLATE utf8mb4_bin DEFAULT '0' COMMENT '主机地址',
  `opera_location` varchar(255) COLLATE utf8mb4_bin DEFAULT '' COMMENT '操作地点',
  `methods` text COLLATE utf8mb4_bin COMMENT '方法名',
  `args` text COLLATE utf8mb4_bin COMMENT '参数',
  `operation_name` varchar(50) COLLATE utf8mb4_bin NOT NULL DEFAULT '' COMMENT '操作人',
  `operation_type` varchar(50) COLLATE utf8mb4_bin NOT NULL DEFAULT '' COMMENT '操作类型',
  `return_value` text COLLATE utf8mb4_bin COMMENT '返回参数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=106 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='操作日志表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `person_operation_log`
--

LOCK TABLES `person_operation_log` WRITE;
/*!40000 ALTER TABLE `person_operation_log` DISABLE KEYS */;
INSERT INTO `person_operation_log` VALUES (1,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[],\"msg\":\"操作成功\"}','2026-05-23 19:18:16','2026-05-23 19:18:16'),(2,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[],\"msg\":\"操作成功\"}','2026-05-23 19:18:30','2026-05-23 19:18:30'),(3,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[],\"msg\":\"操作成功\"}','2026-05-23 19:18:31','2026-05-23 19:18:31'),(4,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[],\"msg\":\"操作成功\"}','2026-05-23 19:19:25','2026-05-23 19:19:25'),(5,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[],\"msg\":\"操作成功\"}','2026-05-23 19:19:42','2026-05-23 19:19:42'),(6,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[],\"msg\":\"操作成功\"}','2026-05-23 19:19:51','2026-05-23 19:19:51'),(7,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[],\"msg\":\"操作成功\"}','2026-05-23 19:19:53','2026-05-23 19:19:53'),(8,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[],\"msg\":\"操作成功\"}','2026-05-23 19:29:30','2026-05-23 19:29:30'),(9,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[],\"msg\":\"操作成功\"}','2026-05-23 19:29:31','2026-05-23 19:29:31'),(10,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[],\"msg\":\"操作成功\"}','2026-05-23 19:29:45','2026-05-23 19:29:45'),(11,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"测试\"}]','testuser','SELECT','{\"code\":200,\"data\":[],\"msg\":\"操作成功\"}','2026-05-23 19:29:46','2026-05-23 19:29:46'),(12,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"测试\"}]','testuser','SELECT','{\"code\":200,\"data\":[],\"msg\":\"操作成功\"}','2026-05-23 19:29:55','2026-05-23 19:29:55'),(13,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[],\"msg\":\"操作成功\"}','2026-05-23 19:29:55','2026-05-23 19:29:55'),(14,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"测试\"}]','testuser','SELECT','{\"code\":200,\"data\":[],\"msg\":\"操作成功\"}','2026-05-23 19:29:59','2026-05-23 19:29:59'),(15,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[],\"msg\":\"操作成功\"}','2026-05-23 19:30:13','2026-05-23 19:30:13'),(16,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[],\"msg\":\"操作成功\"}','2026-05-23 19:35:14','2026-05-23 19:35:14'),(17,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 19:39:17','2026-05-23 19:39:17'),(18,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 19:39:20','2026-05-23 19:39:20'),(19,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 19:39:28','2026-05-23 19:39:28'),(20,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 19:39:42','2026-05-23 19:39:42'),(21,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 19:40:50','2026-05-23 19:40:50'),(22,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 19:40:57','2026-05-23 19:40:57'),(23,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 19:41:12','2026-05-23 19:41:12'),(24,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 19:42:12','2026-05-23 19:42:12'),(25,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 19:42:15','2026-05-23 19:42:15'),(26,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 19:42:22','2026-05-23 19:42:22'),(27,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 19:42:24','2026-05-23 19:42:24'),(28,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 19:42:28','2026-05-23 19:42:28'),(29,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 19:42:34','2026-05-23 19:42:34'),(30,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 19:42:37','2026-05-23 19:42:37'),(31,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 19:42:46','2026-05-23 19:42:46'),(32,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 19:42:54','2026-05-23 19:42:54'),(33,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 19:43:29','2026-05-23 19:43:29'),(34,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 19:43:38','2026-05-23 19:43:38'),(35,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 19:48:07','2026-05-23 19:48:07'),(36,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 19:49:03','2026-05-23 19:49:03'),(37,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 19:49:11','2026-05-23 19:49:11'),(38,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[{\"bgColor\":\"rgb(97, 102, 194, 0.12)\",\"color\":\"#6166C2\",\"tagName\":\"测试\",\"value\":\"5\"},{\"bgColor\":\"rgb(206, 211, 99, 0.12)\",\"color\":\"#CED363\",\"tagName\":\"111\",\"value\":\"53\"}],\"msg\":\"操作成功\"}','2026-05-23 20:10:00','2026-05-23 20:10:00'),(39,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 20:10:36','2026-05-23 20:10:36'),(40,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 20:10:42','2026-05-23 20:10:42'),(41,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 20:10:45','2026-05-23 20:10:45'),(42,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryTree','[]','testuser','SELECT','{\"code\":200,\"data\":{\"children\":[{\"children\":[],\"id\":1,\"isLock\":false,\"label\":\"未分类\"},{\"children\":[{\"children\":[],\"id\":4,\"isLock\":false,\"label\":\"Java\"},{\"children\":[],\"id\":5,\"isLock\":false,\"label\":\"Python\"},{\"children\":[],\"id\":6,\"isLock\":false,\"label\":\"前端\"}],\"id\":2,\"isLock\":false,\"label\":\"技术博客\"},{\"children\":[{\"children\":[],\"id\":7,\"isLock\":false,\"label\":\"旅行\"}],\"id\":3,\"isLock\":false,\"label\":\"生活随笔\"}],\"id\":0,\"isLock\":false,\"label\":\"root\"},\"msg\":\"操作成功\"}','2026-05-23 20:30:39','2026-05-23 20:30:39'),(43,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.categoryUpdate','[{\"categoryId\":4,\"categoryName\":\"Java1\"}]','testuser','UPDATE','{\"code\":200,\"data\":{\"categoryId\":4,\"categoryName\":\"Java1\",\"updateTime\":\"2026-05-23T20:30:45.593462000\"},\"msg\":\"操作成功\"}','2026-05-23 20:30:46','2026-05-23 20:30:46'),(44,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryTree','[]','testuser','SELECT','{\"code\":200,\"data\":{\"children\":[{\"children\":[],\"id\":1,\"isLock\":false,\"label\":\"未分类\"},{\"children\":[{\"children\":[],\"id\":5,\"isLock\":false,\"label\":\"Python\"},{\"children\":[],\"id\":6,\"isLock\":false,\"label\":\"前端\"}],\"id\":2,\"isLock\":false,\"label\":\"技术博客\"},{\"children\":[{\"children\":[],\"id\":7,\"isLock\":false,\"label\":\"旅行\"}],\"id\":3,\"isLock\":false,\"label\":\"生活随笔\"},{\"children\":[],\"id\":4,\"isLock\":false,\"label\":\"Java1\"}],\"id\":0,\"isLock\":false,\"label\":\"root\"},\"msg\":\"操作成功\"}','2026-05-23 20:30:46','2026-05-23 20:30:46'),(45,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.categoryUpdate','[{\"categoryId\":5,\"categoryName\":\"Python1\"}]','testuser','UPDATE','{\"code\":200,\"data\":{\"categoryId\":5,\"categoryName\":\"Python1\",\"updateTime\":\"2026-05-23T20:30:56.351513000\"},\"msg\":\"操作成功\"}','2026-05-23 20:30:56','2026-05-23 20:30:56'),(46,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryTree','[]','testuser','SELECT','{\"code\":200,\"data\":{\"children\":[{\"children\":[],\"id\":1,\"isLock\":false,\"label\":\"未分类\"},{\"children\":[{\"children\":[],\"id\":6,\"isLock\":false,\"label\":\"前端\"}],\"id\":2,\"isLock\":false,\"label\":\"技术博客\"},{\"children\":[{\"children\":[],\"id\":7,\"isLock\":false,\"label\":\"旅行\"}],\"id\":3,\"isLock\":false,\"label\":\"生活随笔\"},{\"children\":[],\"id\":4,\"isLock\":false,\"label\":\"Java1\"},{\"children\":[],\"id\":5,\"isLock\":false,\"label\":\"Python1\"}],\"id\":0,\"isLock\":false,\"label\":\"root\"},\"msg\":\"操作成功\"}','2026-05-23 20:30:57','2026-05-23 20:30:57'),(47,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryTree','[]','testuser','SELECT','{\"code\":200,\"data\":{\"children\":[{\"children\":[],\"id\":1,\"isLock\":false,\"label\":\"未分类\",\"parentId\":0},{\"children\":[{\"children\":[],\"id\":6,\"isLock\":false,\"label\":\"前端\",\"parentId\":2}],\"id\":2,\"isLock\":false,\"label\":\"技术博客\",\"parentId\":0},{\"children\":[{\"children\":[],\"id\":7,\"isLock\":false,\"label\":\"旅行\",\"parentId\":3}],\"id\":3,\"isLock\":false,\"label\":\"生活随笔\",\"parentId\":0},{\"children\":[],\"id\":4,\"isLock\":false,\"label\":\"Java1\",\"parentId\":0},{\"children\":[],\"id\":5,\"isLock\":false,\"label\":\"Python1\",\"parentId\":0}],\"id\":0,\"isLock\":false,\"label\":\"root\",\"parentId\":-1},\"msg\":\"操作成功\"}','2026-05-23 20:33:08','2026-05-23 20:33:08'),(48,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.categoryUpdate','[{\"categoryId\":6,\"categoryName\":\"前端1\",\"parentCategoryId\":2}]','testuser','UPDATE','{\"code\":200,\"data\":{\"categoryId\":6,\"categoryName\":\"前端1\",\"parentCategoryId\":2,\"updateTime\":\"2026-05-23T20:33:11.226122000\"},\"msg\":\"操作成功\"}','2026-05-23 20:33:11','2026-05-23 20:33:11'),(49,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryTree','[]','testuser','SELECT','{\"code\":200,\"data\":{\"children\":[{\"children\":[],\"id\":1,\"isLock\":false,\"label\":\"未分类\",\"parentId\":0},{\"children\":[{\"children\":[],\"id\":6,\"isLock\":false,\"label\":\"前端1\",\"parentId\":2}],\"id\":2,\"isLock\":false,\"label\":\"技术博客\",\"parentId\":0},{\"children\":[{\"children\":[],\"id\":7,\"isLock\":false,\"label\":\"旅行\",\"parentId\":3}],\"id\":3,\"isLock\":false,\"label\":\"生活随笔\",\"parentId\":0},{\"children\":[],\"id\":4,\"isLock\":false,\"label\":\"Java1\",\"parentId\":0},{\"children\":[],\"id\":5,\"isLock\":false,\"label\":\"Python1\",\"parentId\":0}],\"id\":0,\"isLock\":false,\"label\":\"root\",\"parentId\":-1},\"msg\":\"操作成功\"}','2026-05-23 20:33:11','2026-05-23 20:33:11'),(50,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.categoryDelete','[4]','testuser','DELETE','{\"code\":200,\"msg\":\"操作成功\"}','2026-05-23 20:33:34','2026-05-23 20:33:34'),(51,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.categoryDelete','[5]','testuser','DELETE','{\"code\":200,\"msg\":\"操作成功\"}','2026-05-23 20:33:35','2026-05-23 20:33:35'),(52,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryTree','[]','testuser','SELECT','{\"code\":200,\"data\":{\"children\":[{\"children\":[],\"id\":1,\"isLock\":false,\"label\":\"未分类\",\"parentId\":0},{\"children\":[{\"children\":[],\"id\":6,\"isLock\":false,\"label\":\"前端1\",\"parentId\":2}],\"id\":2,\"isLock\":false,\"label\":\"技术博客\",\"parentId\":0},{\"children\":[{\"children\":[],\"id\":7,\"isLock\":false,\"label\":\"旅行\",\"parentId\":3}],\"id\":3,\"isLock\":false,\"label\":\"生活随笔\",\"parentId\":0}],\"id\":0,\"isLock\":false,\"label\":\"root\",\"parentId\":-1},\"msg\":\"操作成功\"}','2026-05-23 20:34:41','2026-05-23 20:34:41'),(53,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.categoryDelete','[7]','testuser','DELETE','{\"code\":200,\"msg\":\"操作成功\"}','2026-05-23 20:39:14','2026-05-23 20:39:14'),(54,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.categoryDelete','[2]','testuser','DELETE','{\"code\":200,\"msg\":\"操作成功\"}','2026-05-23 20:39:17','2026-05-23 20:39:17'),(55,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.categoryCreate','[{\"categoryName\":\"学习\",\"parentCategoryId\":0}]','testuser','INSERT','{\"code\":200,\"data\":{\"categoryId\":8,\"categoryName\":\"学习\",\"createTime\":\"2026-05-23T20:39:29.554959000\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:39:29.554974000\"},\"msg\":\"操作成功\"}','2026-05-23 20:39:30','2026-05-23 20:39:30'),(56,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.categoryCreate','[{\"categoryName\":\"Java\",\"parentCategoryId\":8}]','testuser','INSERT','{\"code\":200,\"data\":{\"categoryId\":9,\"categoryName\":\"Java\",\"createTime\":\"2026-05-23T20:39:35.268527000\",\"parentCategoryId\":8,\"updateTime\":\"2026-05-23T20:39:35.268563000\"},\"msg\":\"操作成功\"}','2026-05-23 20:39:35','2026-05-23 20:39:35'),(57,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.categoryUpdate','[{\"categoryId\":0,\"categoryName\":\"root2\",\"parentCategoryId\":-1}]','testuser','UPDATE','{\"code\":200,\"data\":{\"categoryId\":10,\"categoryName\":\"root2\",\"createTime\":\"2026-05-23T20:40:00.734893000\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:00.734928000\"},\"msg\":\"操作成功\"}','2026-05-23 20:40:01','2026-05-23 20:40:01'),(58,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryTree','[]','testuser','SELECT','{\"code\":200,\"data\":{\"children\":[{\"children\":[],\"id\":1,\"isLock\":false,\"label\":\"未分类\",\"parentId\":0},{\"children\":[],\"id\":3,\"isLock\":false,\"label\":\"生活随笔\",\"parentId\":0},{\"children\":[{\"children\":[],\"id\":9,\"isLock\":false,\"label\":\"Java\",\"parentId\":8}],\"id\":8,\"isLock\":false,\"label\":\"学习\",\"parentId\":0}],\"id\":0,\"isLock\":false,\"label\":\"root\",\"parentId\":-1},\"msg\":\"操作成功\"}','2026-05-23 20:40:01','2026-05-23 20:40:01'),(59,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryTree','[]','testuser','SELECT','{\"code\":200,\"data\":{\"children\":[{\"children\":[],\"id\":1,\"isLock\":false,\"label\":\"未分类\",\"parentId\":0},{\"children\":[],\"id\":3,\"isLock\":false,\"label\":\"生活随笔\",\"parentId\":0},{\"children\":[{\"children\":[],\"id\":9,\"isLock\":false,\"label\":\"Java\",\"parentId\":8}],\"id\":8,\"isLock\":false,\"label\":\"学习\",\"parentId\":0}],\"id\":0,\"isLock\":false,\"label\":\"root\",\"parentId\":-1},\"msg\":\"操作成功\"}','2026-05-23 20:40:04','2026-05-23 20:40:04'),(60,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.categoryUpdate','[{\"categoryId\":0,\"categoryName\":\"root\",\"parentCategoryId\":-1}]','testuser','UPDATE','{\"code\":200,\"data\":{\"categoryId\":11,\"categoryName\":\"root\",\"createTime\":\"2026-05-23T20:40:05.720804000\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:05.720856000\"},\"msg\":\"操作成功\"}','2026-05-23 20:40:06','2026-05-23 20:40:06'),(61,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryTree','[]','testuser','SELECT','{\"code\":200,\"data\":{\"children\":[{\"children\":[],\"id\":1,\"isLock\":false,\"label\":\"未分类\",\"parentId\":0},{\"children\":[],\"id\":3,\"isLock\":false,\"label\":\"生活随笔\",\"parentId\":0},{\"children\":[{\"children\":[],\"id\":9,\"isLock\":false,\"label\":\"Java\",\"parentId\":8}],\"id\":8,\"isLock\":false,\"label\":\"学习\",\"parentId\":0}],\"id\":0,\"isLock\":false,\"label\":\"root\",\"parentId\":-1},\"msg\":\"操作成功\"}','2026-05-23 20:40:06','2026-05-23 20:40:06'),(62,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.categoryUpdate','[{\"categoryId\":0,\"categoryName\":\"root111\",\"parentCategoryId\":-1}]','testuser','UPDATE','{\"code\":200,\"data\":{\"categoryId\":12,\"categoryName\":\"root111\",\"createTime\":\"2026-05-23T20:40:14.426783000\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:14.426815000\"},\"msg\":\"操作成功\"}','2026-05-23 20:40:15','2026-05-23 20:40:15'),(63,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryTree','[]','testuser','SELECT','{\"code\":200,\"data\":{\"children\":[{\"children\":[],\"id\":1,\"isLock\":false,\"label\":\"未分类\",\"parentId\":0},{\"children\":[],\"id\":3,\"isLock\":false,\"label\":\"生活随笔\",\"parentId\":0},{\"children\":[{\"children\":[],\"id\":9,\"isLock\":false,\"label\":\"Java\",\"parentId\":8}],\"id\":8,\"isLock\":false,\"label\":\"学习\",\"parentId\":0}],\"id\":0,\"isLock\":false,\"label\":\"root\",\"parentId\":-1},\"msg\":\"操作成功\"}','2026-05-23 20:40:15','2026-05-23 20:40:15'),(64,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryTree','[]','testuser','SELECT','{\"code\":200,\"data\":{\"children\":[{\"children\":[],\"id\":1,\"isLock\":false,\"label\":\"未分类\",\"parentId\":0},{\"children\":[],\"id\":3,\"isLock\":false,\"label\":\"生活随笔\",\"parentId\":0},{\"children\":[{\"children\":[],\"id\":9,\"isLock\":false,\"label\":\"Java\",\"parentId\":8}],\"id\":8,\"isLock\":false,\"label\":\"学习\",\"parentId\":0}],\"id\":0,\"isLock\":false,\"label\":\"root\",\"parentId\":-1},\"msg\":\"操作成功\"}','2026-05-23 20:41:37','2026-05-23 20:41:37'),(65,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryTree','[]','testuser','SELECT','{\"code\":200,\"data\":{\"children\":[{\"children\":[],\"id\":1,\"isLock\":false,\"label\":\"未分类\",\"parentId\":0},{\"children\":[],\"id\":3,\"isLock\":false,\"label\":\"生活随笔\",\"parentId\":0},{\"children\":[{\"children\":[],\"id\":9,\"isLock\":false,\"label\":\"Java\",\"parentId\":8}],\"id\":8,\"isLock\":false,\"label\":\"学习\",\"parentId\":0}],\"id\":0,\"isLock\":false,\"label\":\"root\",\"parentId\":-1},\"msg\":\"操作成功\"}','2026-05-23 20:42:52','2026-05-23 20:42:52'),(66,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":12,\"categoryName\":\"root111\",\"createTime\":\"2026-05-23T20:40:14\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:14\"},{\"categoryId\":11,\"categoryName\":\"root\",\"createTime\":\"2026-05-23T20:40:06\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:06\"},{\"categoryId\":10,\"categoryName\":\"root2\",\"createTime\":\"2026-05-23T20:40:01\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:01\"},{\"categoryId\":9,\"categoryName\":\"Java\",\"createTime\":\"2026-05-23T20:39:35\",\"parentCategoryId\":8,\"updateTime\":\"2026-05-23T20:39:35\"},{\"categoryId\":8,\"categoryName\":\"学习\",\"createTime\":\"2026-05-23T20:39:30\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:39:30\"},{\"categoryId\":6,\"categoryName\":\"前端1\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":2,\"updateTime\":\"2026-05-23T20:33:11\"},{\"categoryId\":3,\"categoryName\":\"生活随笔\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:30:14\"},{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 20:42:55','2026-05-23 20:42:55'),(67,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":12,\"categoryName\":\"root111\",\"createTime\":\"2026-05-23T20:40:14\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:14\"},{\"categoryId\":11,\"categoryName\":\"root\",\"createTime\":\"2026-05-23T20:40:06\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:06\"},{\"categoryId\":10,\"categoryName\":\"root2\",\"createTime\":\"2026-05-23T20:40:01\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:01\"},{\"categoryId\":9,\"categoryName\":\"Java\",\"createTime\":\"2026-05-23T20:39:35\",\"parentCategoryId\":8,\"updateTime\":\"2026-05-23T20:39:35\"},{\"categoryId\":8,\"categoryName\":\"学习\",\"createTime\":\"2026-05-23T20:39:30\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:39:30\"},{\"categoryId\":6,\"categoryName\":\"前端1\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":2,\"updateTime\":\"2026-05-23T20:33:11\"},{\"categoryId\":3,\"categoryName\":\"生活随笔\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:30:14\"},{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 20:43:52','2026-05-23 20:43:52'),(68,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryTree','[]','testuser','SELECT','{\"code\":200,\"data\":{\"children\":[{\"children\":[],\"id\":1,\"isLock\":false,\"label\":\"未分类\",\"parentId\":0},{\"children\":[],\"id\":3,\"isLock\":false,\"label\":\"生活随笔\",\"parentId\":0},{\"children\":[{\"children\":[],\"id\":9,\"isLock\":false,\"label\":\"Java\",\"parentId\":8}],\"id\":8,\"isLock\":false,\"label\":\"学习\",\"parentId\":0}],\"id\":0,\"isLock\":false,\"label\":\"root\",\"parentId\":-1},\"msg\":\"操作成功\"}','2026-05-23 20:44:25','2026-05-23 20:44:25'),(69,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":12,\"categoryName\":\"root111\",\"createTime\":\"2026-05-23T20:40:14\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:14\"},{\"categoryId\":11,\"categoryName\":\"root\",\"createTime\":\"2026-05-23T20:40:06\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:06\"},{\"categoryId\":10,\"categoryName\":\"root2\",\"createTime\":\"2026-05-23T20:40:01\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:01\"},{\"categoryId\":9,\"categoryName\":\"Java\",\"createTime\":\"2026-05-23T20:39:35\",\"parentCategoryId\":8,\"updateTime\":\"2026-05-23T20:39:35\"},{\"categoryId\":8,\"categoryName\":\"学习\",\"createTime\":\"2026-05-23T20:39:30\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:39:30\"},{\"categoryId\":6,\"categoryName\":\"前端1\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":2,\"updateTime\":\"2026-05-23T20:33:11\"},{\"categoryId\":3,\"categoryName\":\"生活随笔\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:30:14\"},{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 21:19:55','2026-05-23 21:19:55'),(70,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":12,\"categoryName\":\"root111\",\"createTime\":\"2026-05-23T20:40:14\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:14\"},{\"categoryId\":11,\"categoryName\":\"root\",\"createTime\":\"2026-05-23T20:40:06\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:06\"},{\"categoryId\":10,\"categoryName\":\"root2\",\"createTime\":\"2026-05-23T20:40:01\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:01\"},{\"categoryId\":9,\"categoryName\":\"Java\",\"createTime\":\"2026-05-23T20:39:35\",\"parentCategoryId\":8,\"updateTime\":\"2026-05-23T20:39:35\"},{\"categoryId\":8,\"categoryName\":\"学习\",\"createTime\":\"2026-05-23T20:39:30\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:39:30\"},{\"categoryId\":6,\"categoryName\":\"前端1\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":2,\"updateTime\":\"2026-05-23T20:33:11\"},{\"categoryId\":3,\"categoryName\":\"生活随笔\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:30:14\"},{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 21:39:36','2026-05-23 21:39:36'),(71,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":12,\"categoryName\":\"root111\",\"createTime\":\"2026-05-23T20:40:14\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:14\"},{\"categoryId\":11,\"categoryName\":\"root\",\"createTime\":\"2026-05-23T20:40:06\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:06\"},{\"categoryId\":10,\"categoryName\":\"root2\",\"createTime\":\"2026-05-23T20:40:01\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:01\"},{\"categoryId\":9,\"categoryName\":\"Java\",\"createTime\":\"2026-05-23T20:39:35\",\"parentCategoryId\":8,\"updateTime\":\"2026-05-23T20:39:35\"},{\"categoryId\":8,\"categoryName\":\"学习\",\"createTime\":\"2026-05-23T20:39:30\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:39:30\"},{\"categoryId\":6,\"categoryName\":\"前端1\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":2,\"updateTime\":\"2026-05-23T20:33:11\"},{\"categoryId\":3,\"categoryName\":\"生活随笔\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:30:14\"},{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T19:37:59\"}],\"msg\":\"操作成功\"}','2026-05-23 21:39:39','2026-05-23 21:39:39'),(72,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryTree','[]','testuser','SELECT','{\"code\":200,\"data\":{\"children\":[{\"children\":[],\"id\":1,\"isLock\":false,\"label\":\"未分类\",\"parentId\":0},{\"children\":[],\"id\":3,\"isLock\":false,\"label\":\"生活随笔\",\"parentId\":0},{\"children\":[{\"children\":[],\"id\":9,\"isLock\":false,\"label\":\"Java\",\"parentId\":8}],\"id\":8,\"isLock\":false,\"label\":\"学习\",\"parentId\":0}],\"id\":0,\"isLock\":false,\"label\":\"root\",\"parentId\":-1},\"msg\":\"操作成功\"}','2026-05-23 21:39:46','2026-05-23 21:39:46'),(73,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[{\"bgColor\":\"rgb(225, 201, 72, 0.12)\",\"color\":\"#E1C948\",\"tagName\":\"测试\",\"value\":\"29\"},{\"bgColor\":\"rgb(224, 63, 96, 0.12)\",\"color\":\"#E03F60\",\"tagName\":\"111\",\"value\":\"26\"}],\"msg\":\"操作成功\"}','2026-05-23 21:39:53','2026-05-23 21:39:53'),(74,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryTree','[]','testuser','SELECT','{\"code\":200,\"data\":{\"children\":[{\"children\":[],\"id\":1,\"isLock\":false,\"label\":\"未分类\",\"parentId\":0},{\"children\":[],\"id\":3,\"isLock\":false,\"label\":\"生活随笔\",\"parentId\":0},{\"children\":[{\"children\":[],\"id\":9,\"isLock\":false,\"label\":\"Java\",\"parentId\":8}],\"id\":8,\"isLock\":false,\"label\":\"学习\",\"parentId\":0}],\"id\":0,\"isLock\":false,\"label\":\"root\",\"parentId\":-1},\"msg\":\"操作成功\"}','2026-05-23 21:40:36','2026-05-23 21:40:36'),(75,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryTree','[]','testuser','SELECT','{\"code\":200,\"data\":{\"children\":[{\"children\":[],\"id\":1,\"isLock\":false,\"label\":\"未分类\",\"parentId\":0},{\"children\":[],\"id\":3,\"isLock\":false,\"label\":\"生活随笔\",\"parentId\":0},{\"children\":[{\"children\":[],\"id\":9,\"isLock\":false,\"label\":\"Java\",\"parentId\":8}],\"id\":8,\"isLock\":false,\"label\":\"学习\",\"parentId\":0}],\"id\":0,\"isLock\":false,\"label\":\"root\",\"parentId\":-1},\"msg\":\"操作成功\"}','2026-05-23 21:40:37','2026-05-23 21:40:37'),(76,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryTree','[]','testuser','SELECT','{\"code\":200,\"data\":{\"children\":[{\"children\":[],\"id\":1,\"isLock\":false,\"label\":\"未分类\",\"parentId\":0},{\"children\":[],\"id\":3,\"isLock\":false,\"label\":\"生活随笔\",\"parentId\":0},{\"children\":[{\"children\":[],\"id\":9,\"isLock\":false,\"label\":\"Java\",\"parentId\":8}],\"id\":8,\"isLock\":false,\"label\":\"学习\",\"parentId\":0}],\"id\":0,\"isLock\":false,\"label\":\"root\",\"parentId\":-1},\"msg\":\"操作成功\"}','2026-05-23 21:40:42','2026-05-23 21:40:42'),(77,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryTree','[]','testuser','SELECT','{\"code\":200,\"data\":{\"children\":[{\"children\":[],\"id\":1,\"isLock\":false,\"label\":\"未分类\",\"parentId\":0},{\"children\":[],\"id\":3,\"isLock\":false,\"label\":\"生活随笔\",\"parentId\":0},{\"children\":[{\"children\":[],\"id\":9,\"isLock\":false,\"label\":\"Java\",\"parentId\":8}],\"id\":8,\"isLock\":false,\"label\":\"学习\",\"parentId\":0}],\"id\":0,\"isLock\":false,\"label\":\"root\",\"parentId\":-1},\"msg\":\"操作成功\"}','2026-05-23 21:40:44','2026-05-23 21:40:44'),(78,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[{\"bgColor\":\"rgb(24, 125, 25, 0.12)\",\"color\":\"#187D19\",\"tagName\":\"测试\",\"value\":\"26\"},{\"bgColor\":\"rgb(209, 134, 29, 0.12)\",\"color\":\"#D1861D\",\"tagName\":\"111\",\"value\":\"61\"}],\"msg\":\"操作成功\"}','2026-05-23 21:41:11','2026-05-23 21:41:11'),(79,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[{\"bgColor\":\"rgb(13, 132, 234, 0.12)\",\"color\":\"#0D84EA\",\"tagName\":\"测试\",\"value\":\"48\"},{\"bgColor\":\"rgb(130, 136, 87, 0.12)\",\"color\":\"#828857\",\"tagName\":\"111\",\"value\":\"72\"}],\"msg\":\"操作成功\"}','2026-05-23 21:41:36','2026-05-23 21:41:36'),(80,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryTree','[]','testuser','SELECT','{\"code\":200,\"data\":{\"children\":[{\"children\":[],\"id\":1,\"isLock\":false,\"label\":\"未分类\",\"parentId\":0},{\"children\":[],\"id\":3,\"isLock\":false,\"label\":\"生活随笔\",\"parentId\":0},{\"children\":[{\"children\":[],\"id\":9,\"isLock\":false,\"label\":\"Java\",\"parentId\":8}],\"id\":8,\"isLock\":false,\"label\":\"学习\",\"parentId\":0}],\"id\":0,\"isLock\":false,\"label\":\"root\",\"parentId\":-1},\"msg\":\"操作成功\"}','2026-05-23 21:42:00','2026-05-23 21:42:00'),(81,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[{\"bgColor\":\"rgb(219, 173, 223, 0.12)\",\"color\":\"#DBADDF\",\"tagName\":\"测试\",\"value\":\"81\"},{\"bgColor\":\"rgb(146, 247, 65, 0.12)\",\"color\":\"#92F741\",\"tagName\":\"111\",\"value\":\"58\"}],\"msg\":\"操作成功\"}','2026-05-23 22:41:18','2026-05-23 22:41:18'),(82,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryTree','[]','testuser','SELECT','{\"code\":200,\"data\":{\"children\":[{\"children\":[],\"id\":1,\"isLock\":false,\"label\":\"未分类\",\"parentId\":0},{\"children\":[],\"id\":3,\"isLock\":false,\"label\":\"生活随笔\",\"parentId\":0},{\"children\":[{\"children\":[],\"id\":9,\"isLock\":false,\"label\":\"Java\",\"parentId\":8}],\"id\":8,\"isLock\":false,\"label\":\"学习\",\"parentId\":0}],\"id\":0,\"isLock\":false,\"label\":\"root\",\"parentId\":-1},\"msg\":\"操作成功\"}','2026-05-23 22:41:36','2026-05-23 22:41:36'),(83,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T19:37:59\"},{\"categoryId\":3,\"categoryName\":\"生活随笔\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:30:14\"},{\"categoryId\":6,\"categoryName\":\"前端1\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":2,\"updateTime\":\"2026-05-23T20:33:11\"},{\"categoryId\":8,\"categoryName\":\"学习\",\"createTime\":\"2026-05-23T20:39:30\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:39:30\"},{\"categoryId\":9,\"categoryName\":\"Java\",\"createTime\":\"2026-05-23T20:39:35\",\"parentCategoryId\":8,\"updateTime\":\"2026-05-23T20:39:35\"},{\"categoryId\":10,\"categoryName\":\"root2\",\"createTime\":\"2026-05-23T20:40:01\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:01\"},{\"categoryId\":11,\"categoryName\":\"root\",\"createTime\":\"2026-05-23T20:40:06\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:06\"},{\"categoryId\":12,\"categoryName\":\"root111\",\"createTime\":\"2026-05-23T20:40:14\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:14\"}],\"msg\":\"操作成功\"}','2026-05-23 22:41:39','2026-05-23 22:41:39'),(84,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[{\"bgColor\":\"rgb(149, 200, 21, 0.12)\",\"color\":\"#95C815\",\"tagName\":\"测试\",\"value\":\"8\"},{\"bgColor\":\"rgb(40, 34, 12, 0.12)\",\"color\":\"#28220C\",\"tagName\":\"111\",\"value\":\"10\"}],\"msg\":\"操作成功\"}','2026-05-23 22:43:47','2026-05-23 22:43:47'),(85,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[{\"bgColor\":\"rgb(76, 255, 182, 0.12)\",\"color\":\"#4CFFB6\",\"tagName\":\"测试\",\"value\":\"70\"},{\"bgColor\":\"rgb(55, 244, 246, 0.12)\",\"color\":\"#37F4F6\",\"tagName\":\"111\",\"value\":\"95\"}],\"msg\":\"操作成功\"}','2026-05-23 22:52:28','2026-05-23 22:52:28'),(86,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[{\"bgColor\":\"rgb(206, 4, 38, 0.12)\",\"color\":\"#CE0426\",\"tagName\":\"测试\",\"value\":\"3\"},{\"bgColor\":\"rgb(255, 172, 70, 0.12)\",\"color\":\"#FFAC46\",\"tagName\":\"111\",\"value\":\"83\"}],\"msg\":\"操作成功\"}','2026-05-23 22:52:34','2026-05-23 22:52:34'),(87,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[{\"bgColor\":\"rgb(84, 49, 70, 0.12)\",\"color\":\"#543146\",\"tagName\":\"测试\",\"value\":\"75\"},{\"bgColor\":\"rgb(86, 65, 153, 0.12)\",\"color\":\"#564199\",\"tagName\":\"111\",\"value\":\"65\"}],\"msg\":\"操作成功\"}','2026-05-23 22:53:26','2026-05-23 22:53:26'),(88,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[{\"bgColor\":\"rgb(10, 49, 43, 0.12)\",\"color\":\"#0A312B\",\"tagName\":\"测试\",\"value\":\"59\"},{\"bgColor\":\"rgb(52, 48, 199, 0.12)\",\"color\":\"#3430C7\",\"tagName\":\"111\",\"value\":\"37\"}],\"msg\":\"操作成功\"}','2026-05-23 22:54:01','2026-05-23 22:54:01'),(89,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[{\"bgColor\":\"rgb(56, 117, 244, 0.12)\",\"color\":\"#3875F4\",\"tagName\":\"测试\",\"value\":\"57\"},{\"bgColor\":\"rgb(7, 73, 47, 0.12)\",\"color\":\"#07492F\",\"tagName\":\"111\",\"value\":\"32\"}],\"msg\":\"操作成功\"}','2026-05-23 22:54:11','2026-05-23 22:54:11'),(90,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[{\"bgColor\":\"rgb(55, 227, 46, 0.12)\",\"color\":\"#37E32E\",\"tagName\":\"测试\",\"value\":\"7\"},{\"bgColor\":\"rgb(136, 35, 153, 0.12)\",\"color\":\"#882399\",\"tagName\":\"111\",\"value\":\"91\"}],\"msg\":\"操作成功\"}','2026-05-23 22:54:25','2026-05-23 22:54:25'),(91,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[{\"bgColor\":\"rgb(48, 64, 147, 0.12)\",\"color\":\"#304093\",\"tagName\":\"测试\",\"value\":\"1\"},{\"bgColor\":\"rgb(65, 45, 4, 0.12)\",\"color\":\"#412D04\",\"tagName\":\"111\",\"value\":\"38\"}],\"msg\":\"操作成功\"}','2026-05-23 22:54:43','2026-05-23 22:54:43'),(92,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[{\"bgColor\":\"rgb(160, 185, 155, 0.12)\",\"color\":\"#A0B99B\",\"tagName\":\"测试\",\"value\":\"26\"},{\"bgColor\":\"rgb(29, 205, 81, 0.12)\",\"color\":\"#1DCD51\",\"tagName\":\"111\",\"value\":\"46\"}],\"msg\":\"操作成功\"}','2026-05-23 22:54:46','2026-05-23 22:54:46'),(93,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[{\"bgColor\":\"rgb(85, 165, 213, 0.12)\",\"color\":\"#55A5D5\",\"tagName\":\"测试\",\"value\":\"1\"},{\"bgColor\":\"rgb(77, 188, 101, 0.12)\",\"color\":\"#4DBC65\",\"tagName\":\"111\",\"value\":\"42\"}],\"msg\":\"操作成功\"}','2026-05-23 22:56:26','2026-05-23 22:56:26'),(94,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[{\"bgColor\":\"rgb(210, 230, 104, 0.12)\",\"color\":\"#D2E668\",\"tagName\":\"测试\",\"value\":\"95\"},{\"bgColor\":\"rgb(192, 100, 36, 0.12)\",\"color\":\"#C06424\",\"tagName\":\"111\",\"value\":\"36\"}],\"msg\":\"操作成功\"}','2026-05-23 22:59:45','2026-05-23 22:59:45'),(95,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[{\"bgColor\":\"rgb(161, 131, 221, 0.12)\",\"color\":\"#A183DD\",\"tagName\":\"测试\",\"value\":\"59\"},{\"bgColor\":\"rgb(158, 240, 119, 0.12)\",\"color\":\"#9EF077\",\"tagName\":\"111\",\"value\":\"51\"}],\"msg\":\"操作成功\"}','2026-05-23 23:10:42','2026-05-23 23:10:42'),(96,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[{\"bgColor\":\"rgb(145, 191, 73, 0.12)\",\"color\":\"#91BF49\",\"tagName\":\"测试\",\"value\":\"45\"},{\"bgColor\":\"rgb(61, 226, 65, 0.12)\",\"color\":\"#3DE241\",\"tagName\":\"111\",\"value\":\"83\"}],\"msg\":\"操作成功\"}','2026-05-23 23:37:14','2026-05-23 23:37:14'),(97,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[{\"bgColor\":\"rgb(46, 130, 79, 0.12)\",\"color\":\"#2E824F\",\"tagName\":\"测试\",\"value\":\"57\"},{\"bgColor\":\"rgb(213, 246, 96, 0.12)\",\"color\":\"#D5F660\",\"tagName\":\"111\",\"value\":\"98\"}],\"msg\":\"操作成功\"}','2026-05-24 10:08:16','2026-05-24 10:08:16'),(98,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T19:37:59\"},{\"categoryId\":3,\"categoryName\":\"生活随笔\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:30:14\"},{\"categoryId\":6,\"categoryName\":\"前端1\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":2,\"updateTime\":\"2026-05-23T20:33:11\"},{\"categoryId\":8,\"categoryName\":\"学习\",\"createTime\":\"2026-05-23T20:39:30\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:39:30\"},{\"categoryId\":9,\"categoryName\":\"Java\",\"createTime\":\"2026-05-23T20:39:35\",\"parentCategoryId\":8,\"updateTime\":\"2026-05-23T20:39:35\"},{\"categoryId\":10,\"categoryName\":\"root2\",\"createTime\":\"2026-05-23T20:40:01\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:01\"},{\"categoryId\":11,\"categoryName\":\"root\",\"createTime\":\"2026-05-23T20:40:06\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:06\"},{\"categoryId\":12,\"categoryName\":\"root111\",\"createTime\":\"2026-05-23T20:40:14\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:14\"}],\"msg\":\"操作成功\"}','2026-05-24 10:09:38','2026-05-24 10:09:38'),(99,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T19:37:59\"},{\"categoryId\":3,\"categoryName\":\"生活随笔\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:30:14\"},{\"categoryId\":6,\"categoryName\":\"前端1\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":2,\"updateTime\":\"2026-05-23T20:33:11\"},{\"categoryId\":8,\"categoryName\":\"学习\",\"createTime\":\"2026-05-23T20:39:30\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:39:30\"},{\"categoryId\":9,\"categoryName\":\"Java\",\"createTime\":\"2026-05-23T20:39:35\",\"parentCategoryId\":8,\"updateTime\":\"2026-05-23T20:39:35\"},{\"categoryId\":10,\"categoryName\":\"root2\",\"createTime\":\"2026-05-23T20:40:01\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:01\"},{\"categoryId\":11,\"categoryName\":\"root\",\"createTime\":\"2026-05-23T20:40:06\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:06\"},{\"categoryId\":12,\"categoryName\":\"root111\",\"createTime\":\"2026-05-23T20:40:14\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:14\"}],\"msg\":\"操作成功\"}','2026-05-24 10:09:40','2026-05-24 10:09:40'),(100,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T19:37:59\"},{\"categoryId\":3,\"categoryName\":\"生活随笔\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:30:14\"},{\"categoryId\":6,\"categoryName\":\"前端1\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":2,\"updateTime\":\"2026-05-23T20:33:11\"},{\"categoryId\":8,\"categoryName\":\"学习\",\"createTime\":\"2026-05-23T20:39:30\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:39:30\"},{\"categoryId\":9,\"categoryName\":\"Java\",\"createTime\":\"2026-05-23T20:39:35\",\"parentCategoryId\":8,\"updateTime\":\"2026-05-23T20:39:35\"},{\"categoryId\":10,\"categoryName\":\"root2\",\"createTime\":\"2026-05-23T20:40:01\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:01\"},{\"categoryId\":11,\"categoryName\":\"root\",\"createTime\":\"2026-05-23T20:40:06\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:06\"},{\"categoryId\":12,\"categoryName\":\"root111\",\"createTime\":\"2026-05-23T20:40:14\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:14\"}],\"msg\":\"操作成功\"}','2026-05-24 10:09:54','2026-05-24 10:09:54'),(101,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryTree','[]','testuser','SELECT','{\"code\":200,\"data\":{\"children\":[{\"children\":[],\"id\":1,\"isLock\":false,\"label\":\"未分类\",\"parentId\":0},{\"children\":[],\"id\":3,\"isLock\":false,\"label\":\"生活随笔\",\"parentId\":0},{\"children\":[{\"children\":[],\"id\":9,\"isLock\":false,\"label\":\"Java\",\"parentId\":8}],\"id\":8,\"isLock\":false,\"label\":\"学习\",\"parentId\":0}],\"id\":0,\"isLock\":false,\"label\":\"root\",\"parentId\":-1},\"msg\":\"操作成功\"}','2026-05-24 10:10:00','2026-05-24 10:10:00'),(102,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T19:37:59\"},{\"categoryId\":3,\"categoryName\":\"生活随笔\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:30:14\"},{\"categoryId\":6,\"categoryName\":\"前端1\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":2,\"updateTime\":\"2026-05-23T20:33:11\"},{\"categoryId\":8,\"categoryName\":\"学习\",\"createTime\":\"2026-05-23T20:39:30\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:39:30\"},{\"categoryId\":9,\"categoryName\":\"Java\",\"createTime\":\"2026-05-23T20:39:35\",\"parentCategoryId\":8,\"updateTime\":\"2026-05-23T20:39:35\"},{\"categoryId\":10,\"categoryName\":\"root2\",\"createTime\":\"2026-05-23T20:40:01\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:01\"},{\"categoryId\":11,\"categoryName\":\"root\",\"createTime\":\"2026-05-23T20:40:06\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:06\"},{\"categoryId\":12,\"categoryName\":\"root111\",\"createTime\":\"2026-05-23T20:40:14\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:14\"}],\"msg\":\"操作成功\"}','2026-05-24 10:10:10','2026-05-24 10:10:10'),(103,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T19:37:59\"},{\"categoryId\":3,\"categoryName\":\"生活随笔\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:30:14\"},{\"categoryId\":6,\"categoryName\":\"前端1\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":2,\"updateTime\":\"2026-05-23T20:33:11\"},{\"categoryId\":8,\"categoryName\":\"学习\",\"createTime\":\"2026-05-23T20:39:30\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:39:30\"},{\"categoryId\":9,\"categoryName\":\"Java\",\"createTime\":\"2026-05-23T20:39:35\",\"parentCategoryId\":8,\"updateTime\":\"2026-05-23T20:39:35\"},{\"categoryId\":10,\"categoryName\":\"root2\",\"createTime\":\"2026-05-23T20:40:01\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:01\"},{\"categoryId\":11,\"categoryName\":\"root\",\"createTime\":\"2026-05-23T20:40:06\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:06\"},{\"categoryId\":12,\"categoryName\":\"root111\",\"createTime\":\"2026-05-23T20:40:14\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:14\"}],\"msg\":\"操作成功\"}','2026-05-24 10:10:11','2026-05-24 10:10:11'),(104,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.CategoryController.getCategoryByName','[{\"categoryName\":\"\"}]','testuser','SELECT','{\"code\":200,\"data\":[{\"categoryId\":1,\"categoryName\":\"未分类\",\"createTime\":\"2026-05-23T19:37:59\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T19:37:59\"},{\"categoryId\":3,\"categoryName\":\"生活随笔\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:30:14\"},{\"categoryId\":6,\"categoryName\":\"前端1\",\"createTime\":\"2026-05-23T20:30:14\",\"parentCategoryId\":2,\"updateTime\":\"2026-05-23T20:33:11\"},{\"categoryId\":8,\"categoryName\":\"学习\",\"createTime\":\"2026-05-23T20:39:30\",\"parentCategoryId\":0,\"updateTime\":\"2026-05-23T20:39:30\"},{\"categoryId\":9,\"categoryName\":\"Java\",\"createTime\":\"2026-05-23T20:39:35\",\"parentCategoryId\":8,\"updateTime\":\"2026-05-23T20:39:35\"},{\"categoryId\":10,\"categoryName\":\"root2\",\"createTime\":\"2026-05-23T20:40:01\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:01\"},{\"categoryId\":11,\"categoryName\":\"root\",\"createTime\":\"2026-05-23T20:40:06\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:06\"},{\"categoryId\":12,\"categoryName\":\"root111\",\"createTime\":\"2026-05-23T20:40:14\",\"parentCategoryId\":-1,\"updateTime\":\"2026-05-23T20:40:14\"}],\"msg\":\"操作成功\"}','2026-05-24 10:22:07','2026-05-24 10:22:07'),(105,'0:0:0:0:0:0:0:1','','com.jinkang.blogservice.controller.ControlStatController.getWordCloud','[]','testuser','SELECT','{\"code\":200,\"data\":[{\"bgColor\":\"rgb(136, 90, 177, 0.12)\",\"color\":\"#885AB1\",\"tagName\":\"测试\",\"value\":\"3\"},{\"bgColor\":\"rgb(84, 253, 56, 0.12)\",\"color\":\"#54FD38\",\"tagName\":\"111\",\"value\":\"40\"}],\"msg\":\"操作成功\"}','2026-05-24 10:22:22','2026-05-24 10:22:22');
/*!40000 ALTER TABLE `person_operation_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `person_photo`
--

DROP TABLE IF EXISTS `person_photo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `person_photo` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `photo_name` varchar(255) COLLATE utf8mb4_bin NOT NULL COMMENT '相片名称',
  `photo_md5_name` varchar(255) COLLATE utf8mb4_bin NOT NULL COMMENT '相片MD5名称',
  `description` text COLLATE utf8mb4_bin COMMENT '相片描述',
  `album_id` int NOT NULL COMMENT '相册ID',
  `uploader_id` int NOT NULL COMMENT '上传者ID',
  `upload_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  `shot_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '拍摄时间',
  `original_photo_path` varchar(255) COLLATE utf8mb4_bin NOT NULL COMMENT '原始图路径',
  `thumbnail_path` varchar(255) COLLATE utf8mb4_bin NOT NULL COMMENT '缩略图路径',
  `file_type` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '图片文件类型',
  `file_size` int DEFAULT NULL COMMENT '图片大小',
  `width` int DEFAULT NULL COMMENT '图片宽度',
  `height` int DEFAULT NULL COMMENT '图片高度',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '删除标志',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=317 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='相片表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `person_photo`
--

LOCK TABLES `person_photo` WRITE;
/*!40000 ALTER TABLE `person_photo` DISABLE KEYS */;
INSERT INTO `person_photo` VALUES (311,'2004102305734','c49c2ebf1ecab1e228996640f2c38ad1.jpg',NULL,4,1,NULL,NULL,'http://localhost:8080/blog/blog/uploadFile/articles/1/PHOTO/c49c2ebf1ecab1e228996640f2c38ad1.jpg','http://localhost:8080/blog/blog/uploadFile/articles/1/THUMBNAIL/c49c2ebf1ecab1e228996640f2c38ad1.jpg','.jpg',136624,NULL,NULL,0,'2024-03-29 22:59:48','2024-03-29 22:59:48'),(312,'061115adreamyworld11','373488e1a4a3d4efc2d8f258214bec5f.jpg',NULL,4,1,NULL,NULL,'http://localhost:8080/blog/blog/uploadFile/articles/1/PHOTO/373488e1a4a3d4efc2d8f258214bec5f.jpg','http://localhost:8080/blog/blog/uploadFile/articles/1/THUMBNAIL/373488e1a4a3d4efc2d8f258214bec5f.jpg','.jpg',204654,NULL,NULL,0,'2024-03-29 23:07:29','2024-03-29 23:07:29'),(313,'050817goodfeng05','ea50ac8bf68372ac255a3b3c50312ef8.jpg',NULL,4,1,NULL,NULL,'http://localhost:8080/blog/blog/uploadFile/articles/1/PHOTO/ea50ac8bf68372ac255a3b3c50312ef8.jpg','http://localhost:8080/blog/blog/uploadFile/articles/1/THUMBNAIL/ea50ac8bf68372ac255a3b3c50312ef8.jpg','.jpg',244992,NULL,NULL,0,'2024-03-29 23:07:29','2024-03-29 23:07:29'),(314,'2004101421429','9caf1e6300a1517b1b78df4df245244f.jpg',NULL,4,1,NULL,NULL,'http://localhost:8080/blog/blog/uploadFile/articles/1/PHOTO/9caf1e6300a1517b1b78df4df245244f.jpg','http://localhost:8080/blog/blog/uploadFile/articles/1/THUMBNAIL/9caf1e6300a1517b1b78df4df245244f.jpg','.jpg',147110,NULL,NULL,0,'2024-03-29 23:08:20','2024-03-29 23:08:20'),(315,'2004116183436','554116f2b4623d04c393031f63c001e4.jpg',NULL,4,1,NULL,NULL,'http://localhost:8080/blog/blog/uploadFile/articles/1/PHOTO/554116f2b4623d04c393031f63c001e4.jpg','http://localhost:8080/blog/blog/uploadFile/articles/1/THUMBNAIL/554116f2b4623d04c393031f63c001e4.jpg','.jpg',99506,NULL,NULL,0,'2024-03-29 23:14:50','2024-03-29 23:14:50'),(316,'2004116183410','1e5ec9c34cc84f1bd9939d247864661f.jpg',NULL,4,1,NULL,'2004-08-07 02:14:54','http://localhost:8080/blog/blog/uploadFile/articles/1/PHOTO/1e5ec9c34cc84f1bd9939d247864661f.jpg','http://localhost:8080/blog/blog/uploadFile/articles/1/THUMBNAIL/1e5ec9c34cc84f1bd9939d247864661f.jpg','.jpg',323406,850,650,0,'2024-03-29 23:31:38','2024-03-29 23:31:38');
/*!40000 ALTER TABLE `person_photo` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `person_tag`
--

DROP TABLE IF EXISTS `person_tag`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `person_tag` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `tag_name` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '标签名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='标签管理表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `person_tag`
--

LOCK TABLES `person_tag` WRITE;
/*!40000 ALTER TABLE `person_tag` DISABLE KEYS */;
INSERT INTO `person_tag` VALUES (1,'测试','2026-05-23 19:30:08','2026-05-23 19:30:08'),(2,'111','2026-05-23 19:39:42','2026-05-23 19:39:42');
/*!40000 ALTER TABLE `person_tag` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `person_user`
--

DROP TABLE IF EXISTS `person_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `person_user` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(255) COLLATE utf8mb4_bin NOT NULL COMMENT '用户名',
  `password` varchar(255) COLLATE utf8mb4_bin NOT NULL COMMENT '密码',
  `email` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '邮箱',
  `last_login_time` datetime DEFAULT NULL COMMENT '上次登录时间',
  `phone` bigint NOT NULL DEFAULT '0' COMMENT '手机号',
  `nickname` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '昵称',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `device_token` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL,
  `wechat_open_id` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='用户管理表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `person_user`
--

LOCK TABLES `person_user` WRITE;
/*!40000 ALTER TABLE `person_user` DISABLE KEYS */;
INSERT INTO `person_user` VALUES (3,'testuser','E10ADC3949BA59ABBE56E057F20F883E','test@example.com',NULL,13800138000,'测试用户','2026-05-23 19:17:38','2026-05-23 19:17:38',NULL,NULL);
/*!40000 ALTER TABLE `person_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `system_config`
--

DROP TABLE IF EXISTS `system_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `system_config` (
  `config_id` int NOT NULL AUTO_INCREMENT,
  `create_time` datetime(6) DEFAULT NULL,
  `update_time` datetime(6) NOT NULL,
  `config_key` varchar(255) NOT NULL,
  `config_name` varchar(255) DEFAULT NULL,
  `config_type` varchar(255) DEFAULT NULL,
  `config_value` text,
  `description` varchar(255) DEFAULT NULL,
  `enabled` bit(1) DEFAULT NULL,
  PRIMARY KEY (`config_id`),
  UNIQUE KEY `UK_npsxm1erd0lbetjn5d3ayrsof` (`config_key`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `system_config`
--

LOCK TABLES `system_config` WRITE;
/*!40000 ALTER TABLE `system_config` DISABLE KEYS */;
INSERT INTO `system_config` VALUES (1,'2026-05-24 10:29:34.804000','2026-05-24 10:29:34.804000','sms.enabled','短信服务开关','sms','true','控制短信提醒功能是否启用',_binary ''),(2,'2026-05-24 10:29:34.809000','2026-05-24 10:29:34.809000','sms.provider','短信服务商','sms','aliyun','支持的运营商: aliyun, tencent, huaxin',_binary ''),(3,'2026-05-24 10:29:34.810000','2026-05-24 10:29:34.810000','sms.aliyun.accessKeyId','阿里云AccessKeyId','sms','','阿里云短信服务AccessKeyId',_binary ''),(4,'2026-05-24 10:29:34.810000','2026-05-24 10:29:34.810000','sms.aliyun.accessKeySecret','阿里云AccessKeySecret','sms','','阿里云短信服务AccessKeySecret',_binary ''),(5,'2026-05-24 10:29:34.811000','2026-05-24 10:29:34.811000','sms.aliyun.signName','阿里云短信签名','sms','','短信签名名称',_binary ''),(6,'2026-05-24 10:29:34.812000','2026-05-24 10:29:34.812000','sms.aliyun.templateCode','阿里云短信模板码','sms','','短信模板CODE',_binary ''),(7,'2026-05-24 10:29:34.812000','2026-05-24 10:29:34.812000','sms.tencent.appId','腾讯云AppId','sms','','腾讯云短信应用AppId',_binary ''),(8,'2026-05-24 10:29:34.813000','2026-05-24 10:29:34.813000','sms.tencent.appKey','腾讯云AppKey','sms','','腾讯云短信应用AppKey',_binary ''),(9,'2026-05-24 10:29:34.814000','2026-05-24 10:29:34.814000','sms.tencent.signName','腾讯云签名','sms','','短信签名内容',_binary ''),(10,'2026-05-24 10:29:34.814000','2026-05-24 10:29:34.814000','sms.tencent.templateId','腾讯云模板ID','sms','','短信模板ID',_binary ''),(11,'2026-05-24 10:29:34.815000','2026-05-24 10:29:34.815000','email.enabled','邮件服务开关','email','true','控制邮件提醒功能是否启用',_binary ''),(12,'2026-05-24 10:29:34.816000','2026-05-24 10:29:34.816000','email.smtp.host','SMTP服务器地址','email','smtp.163.com','邮件SMTP服务器地址',_binary ''),(13,'2026-05-24 10:29:34.816000','2026-05-24 10:29:34.816000','email.smtp.port','SMTP服务器端口','email','465','邮件SMTP服务器端口',_binary ''),(14,'2026-05-24 10:29:34.817000','2026-05-24 10:29:34.817000','email.username','邮箱账号','email','jk888xin@163.com','发送邮件的邮箱账号',_binary ''),(15,'2026-05-24 10:29:34.818000','2026-05-24 10:29:34.818000','email.password','邮箱密码','email','VRXHRNtqmdnnrgeF','发送邮件的邮箱密码或授权码',_binary ''),(16,'2026-05-24 10:29:34.819000','2026-05-24 10:29:34.819000','email.from','发件人地址','email','jk888xin@163.com','默认发件人邮箱地址',_binary ''),(17,'2026-05-24 10:29:34.819000','2026-05-24 10:29:34.819000','wechat.enabled','微信服务开关','wechat','false','控制微信提醒功能是否启用',_binary ''),(18,'2026-05-24 10:29:34.820000','2026-05-24 10:29:34.820000','wechat.appId','微信AppId','wechat','','微信公众平台AppId',_binary ''),(19,'2026-05-24 10:29:34.821000','2026-05-24 10:29:34.821000','wechat.appSecret','微信AppSecret','wechat','','微信公众平台AppSecret',_binary ''),(20,'2026-05-24 10:29:34.821000','2026-05-24 10:29:34.821000','wechat.templateId','微信模板ID','wechat','','消息模板ID',_binary ''),(21,'2026-05-24 10:29:34.822000','2026-05-24 10:29:34.822000','wechat.miniProgramId','小程序ID','wechat','','微信小程序AppId（可选）',_binary '');
/*!40000 ALTER TABLE `system_config` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-05-24 13:56:54
