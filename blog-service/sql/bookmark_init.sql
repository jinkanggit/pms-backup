-- 智能书签管理系统数据库初始化脚本
-- 创建时间: 2026-05-28

-- 书签版本表
CREATE TABLE IF NOT EXISTS `bookmark_version` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `version_no` varchar(50) NOT NULL COMMENT '版本号',
  `file_path` varchar(500) DEFAULT NULL COMMENT '文件存储路径',
  `original_file_name` varchar(200) DEFAULT NULL COMMENT '原始文件名',
  `upload_time` datetime DEFAULT NULL COMMENT '上传时间',
  `total_count` int(11) DEFAULT 0 COMMENT '书签总数',
  `parsed_count` int(11) DEFAULT 0 COMMENT '已解析数量',
  `status` varchar(20) NOT NULL DEFAULT 'processing' COMMENT '状态: processing, completed, failed',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_version_no` (`version_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='书签版本表';

-- 书签表
CREATE TABLE IF NOT EXISTS `bookmark` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `url` varchar(2048) NOT NULL COMMENT '书签URL',
  `title` varchar(500) DEFAULT NULL COMMENT '书签标题',
  `ai_description` varchar(500) DEFAULT NULL COMMENT 'AI生成的说明',
  `folder_path` varchar(1000) DEFAULT NULL COMMENT '文件夹层级路径',
  `add_time` datetime DEFAULT NULL COMMENT '原始添加时间',
  `version_id` int(11) DEFAULT NULL COMMENT '所属版本ID',
  `is_active` tinyint(1) DEFAULT NULL COMMENT '是否可用',
  `last_checked_at` datetime DEFAULT NULL COMMENT '最后检测时间',
  `http_status` int(11) DEFAULT NULL COMMENT 'HTTP状态码',
  `check_error` varchar(500) DEFAULT NULL COMMENT '检测错误信息',
  `ai_analyzed` tinyint(1) DEFAULT 0 COMMENT '是否已AI分析',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_version_id` (`version_id`),
  KEY `idx_is_active` (`is_active`),
  KEY `idx_ai_analyzed` (`ai_analyzed`),
  KEY `idx_last_checked` (`last_checked_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='书签表';

-- 书签标签表
CREATE TABLE IF NOT EXISTS `bookmark_tag` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `bookmark_id` int(11) NOT NULL COMMENT '书签ID',
  `tag_name` varchar(100) NOT NULL COMMENT '标签名称',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_bookmark_id` (`bookmark_id`),
  KEY `idx_tag_name` (`tag_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='书签标签表';

-- 书签设置表
CREATE TABLE IF NOT EXISTS `bookmark_setting` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `config_key` varchar(100) NOT NULL COMMENT '配置键',
  `config_value` varchar(500) DEFAULT NULL COMMENT '配置值',
  `description` varchar(200) DEFAULT NULL COMMENT '配置描述',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='书签设置表';

-- 初始化默认设置
INSERT IGNORE INTO `bookmark_setting` (`config_key`, `config_value`, `description`) VALUES
('bookmark.check_interval_hours', '24', '可用性检测时间间隔（小时）'),
('bookmark.ai_enabled', 'true', '是否启用AI分析'),
('bookmark.ai_batch_size', '10', 'AI分析每批次数量');
