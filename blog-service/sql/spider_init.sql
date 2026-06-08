-- 爬虫任务表
CREATE TABLE IF NOT EXISTS `spider_task` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_name` varchar(256) NOT NULL COMMENT '任务名称',
  `target_url` varchar(1024) NOT NULL COMMENT '目标URL',
  `selector_type` varchar(32) NOT NULL COMMENT '选择器类型: css/xpath/regex',
  `selector_value` varchar(512) NOT NULL COMMENT '选择器值',
  `content_fields` text COMMENT '内容字段配置(JSON格式)',
  `status` int NOT NULL DEFAULT '0' COMMENT '状态: 0-待执行, 1-执行中, 2-失败, 3-完成',
  `result_count` int NOT NULL DEFAULT '0' COMMENT '结果数量',
  `error_message` text COMMENT '错误信息',
  `cron_expression` varchar(128) COMMENT 'Cron表达式',
  `schedule_enabled` tinyint(1) NOT NULL DEFAULT '0' COMMENT '定时任务是否启用: 0-禁用, 1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='爬虫任务表';

-- 爬虫结果表
CREATE TABLE IF NOT EXISTS `spider_result` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_id` int NOT NULL COMMENT '任务ID',
  `url` varchar(1024) COMMENT '来源URL',
  `title` varchar(512) COMMENT '标题',
  `content` text COMMENT '内容',
  `raw_data` text COMMENT '原始数据(JSON格式)',
  `cleaned_content` text COMMENT '清洗后内容',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_task_id` (`task_id`)
30| ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='爬虫结果表';

-- 为已存在的表添加定时任务字段
ALTER TABLE `spider_task` ADD COLUMN IF NOT EXISTS `cron_expression` varchar(128) COMMENT 'Cron表达式' AFTER `error_message`;
ALTER TABLE `spider_task` ADD COLUMN IF NOT EXISTS `schedule_enabled` tinyint(1) NOT NULL DEFAULT '0' COMMENT '定时任务是否启用: 0-禁用, 1-启用' AFTER `cron_expression`;
