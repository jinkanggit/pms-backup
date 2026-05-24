-- 为person_category表添加parent_category_id字段
-- 日期: 2024-05-23

USE personal_blog;

-- 添加parent_category_id字段
ALTER TABLE `person_category` 
ADD COLUMN `parent_category_id` INT NULL DEFAULT 0 COMMENT '父分类ID' 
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
