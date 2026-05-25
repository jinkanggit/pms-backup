-- ============================================
-- 定时任务功能 - 数据库初始化脚本
-- 创建时间: 2026-05-25
-- ============================================

USE personal_blog;

-- 定时任务配置表
CREATE TABLE IF NOT EXISTS `scheduled_task_config` (
    `id` INT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `task_name` VARCHAR(50) DEFAULT '每日邮件推送' COMMENT '任务名称',
    `enabled` TINYINT(1) DEFAULT 0 COMMENT '是否启用 0-禁用 1-启用',
    `include_weather` TINYINT(1) DEFAULT 1 COMMENT '邮件是否包含天气',
    `include_events` TINYINT(1) DEFAULT 1 COMMENT '邮件是否包含事务',
    `event_status_filter` VARCHAR(500) DEFAULT '["PENDING","IN_PROGRESS","OVERDUE"]' COMMENT '事务状态筛选(JSON数组)',
    `cron_expression` VARCHAR(50) DEFAULT '0 0 8 * * ?' COMMENT 'Cron表达式(默认每天早上8点)',
    `interval_type` VARCHAR(20) DEFAULT 'CRON' COMMENT '间隔类型: CRON/FIXED_RATE',
    `interval_value` INT DEFAULT NULL COMMENT '间隔数值(分钟,FIXED_RATE时使用)',
    `recipient_email` VARCHAR(500) DEFAULT NULL COMMENT '收件人邮箱(多个逗号分隔)',
    `email_subject` VARCHAR(200) DEFAULT '【每日推送】您的日程与天气' COMMENT '邮件主题模板',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定时任务配置表';

-- 定时任务执行日志表（后续扩展使用）
CREATE TABLE IF NOT EXISTS `scheduled_task_log` (
    `id` INT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `task_id` INT DEFAULT NULL COMMENT '关联任务ID',
    `execute_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '执行时间',
    `status` VARCHAR(20) DEFAULT 'SUCCESS' COMMENT '执行状态: SUCCESS/FAILED',
    `error_message` TEXT DEFAULT NULL COMMENT '错误信息',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_task_id` (`task_id`),
    KEY `idx_execute_time` (`execute_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定时任务执行日志表';

-- 插入默认配置
INSERT INTO `scheduled_task_config` (`task_name`, `enabled`, `include_weather`, `include_events`, `event_status_filter`, `cron_expression`, `interval_type`, `recipient_email`, `email_subject`)
VALUES ('每日邮件推送', 0, 1, 1, '["PENDING","IN_PROGRESS","OVERDUE"]', '0 0 8 * * ?', 'CRON', NULL, '【每日推送】您的日程与天气')
ON DUPLICATE KEY UPDATE `task_name` = VALUES(`task_name`);