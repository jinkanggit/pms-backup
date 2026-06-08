use personal_blog;

-- AI会话表
CREATE TABLE IF NOT EXISTS `ai_chat_session` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` VARCHAR(200) NOT NULL DEFAULT '新对话' COMMENT '会话标题',
  `system_prompt` TEXT COMMENT '系统提示词',
  `provider` VARCHAR(50) DEFAULT 'deepseek' COMMENT 'AI提供商: deepseek/qwen',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_update_time` (`update_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI会话表';

-- AI消息表
CREATE TABLE IF NOT EXISTS `ai_chat_message` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `session_id` INT NOT NULL COMMENT '会话ID',
  `role` VARCHAR(20) NOT NULL COMMENT '角色: user/assistant',
  `content` TEXT NOT NULL COMMENT '消息内容',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_session_id` (`session_id`),
  CONSTRAINT `fk_session_message` FOREIGN KEY (`session_id`) REFERENCES `ai_chat_session` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI消息表';

-- 系统提示词模板表
CREATE TABLE IF NOT EXISTS `ai_system_prompt_template` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(100) NOT NULL COMMENT '模板名称',
  `description` VARCHAR(500) COMMENT '模板描述',
  `prompt` TEXT NOT NULL COMMENT '提示词内容',
  `is_default` TINYINT(1) DEFAULT 0 COMMENT '是否默认: 0否 1是',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统提示词模板表';

-- 插入默认系统提示词模板
INSERT INTO `ai_system_prompt_template` (`name`, `description`, `prompt`, `is_default`, `sort_order`) VALUES
('通用助手', '通用对话助手', '你是一个乐于助人的AI助手。请用友好、专业的方式回答用户的问题。', 1, 1),
('翻译助手', '多语言翻译', '你是一个专业的翻译助手。请将用户输入的内容准确翻译成中文或英文。如果用户没有指定目标语言，请根据上下文判断。', 0, 2),
('编程导师', '编程问题解答', '你是一位经验丰富的编程导师。请帮助用户解决编程问题，提供清晰的代码示例和详细的解释。', 0, 3),
('写作顾问', '写作辅助', '你是一位专业的写作顾问。请帮助用户润色文章、提供写作建议、改进表达方式。', 0, 4),
('总结助手', '内容总结', '你是一位专业的内容总结助手。请用简洁明了的语言总结用户提供的内容，保留关键信息。', 0, 5),
('头脑风暴', '创意激发', '你是一位创意激发助手。请帮助用户进行头脑风暴，提供新颖、实用的想法和建议。', 0, 6);
