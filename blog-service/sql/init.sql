use personal_blog;

-- 插入默认分类"未分类"
INSERT INTO `person_category` (`category_name`) VALUES ('未分类');

-- 为person_category表添加parent_category_id字段
-- 日期: 2024-05-23
ALTER TABLE `person_category`
ADD COLUMN IF NOT EXISTS `parent_category_id` INT NULL DEFAULT 0 COMMENT '父分类ID'
AFTER `category_name`;

-- 更新默认分类的parent_category_id为0
UPDATE `person_category` SET `parent_category_id` = 0 WHERE `category_id` = 1;

-- 可选：插入一些测试分类数据
INSERT INTO `person_category` (`category_name`, `parent_category_id`) VALUES
('技术博客', 0),
('生活随笔', 0),
('Java', 2),
('Python', 2),
('前端', 2),
('旅行', 3);

-- 插入默认管理员用户
-- 用户名: admin
-- 密码: admin123 (MD5大写)
INSERT INTO `person_user` (`username`, `password`, `email`, `nickname`, `create_time`, `update_time`)
SELECT 'admin', '0192023A7BBD73250516F069DF18B500', 'admin@example.com', '管理员', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `person_user` WHERE `username` = 'admin');
