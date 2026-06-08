-- RSS订阅功能初始化SQL脚本
-- 数据库: personal_blog
-- 说明: Hibernate ddl-auto=update会自动创建表结构，此脚本仅用于添加索引和默认数据

-- 为rss_source添加索引
CREATE INDEX idx_rss_source_folder_id ON rss_source(folder_id);
CREATE INDEX idx_rss_source_health_status ON rss_source(health_status);
CREATE INDEX idx_rss_source_enabled ON rss_source(enabled);
CREATE INDEX idx_rss_source_last_fetch_time ON rss_source(last_fetch_time);

-- 为rss_article添加索引
CREATE INDEX idx_rss_article_source_id ON rss_article(source_id);
CREATE INDEX idx_rss_article_published_at ON rss_article(published_at);
CREATE INDEX idx_rss_article_is_read ON rss_article(is_read);
CREATE INDEX idx_rss_article_is_starred ON rss_article(is_starred);
CREATE INDEX idx_rss_article_source_published ON rss_article(source_id, published_at);

-- 为rss_folder添加索引
CREATE INDEX idx_rss_folder_parent_id ON rss_folder(parent_id);

-- 插入默认RSS设置
INSERT INTO rss_setting (config_key, config_value, description, create_time, update_time) VALUES
('rss.fetch.enabled', 'true', '是否启用全局RSS抓取', NOW(), NOW()),
('rss.fetch.global_interval_minutes', '60', '全局默认抓取间隔（分钟）', NOW(), NOW()),
('rss.max_articles_per_source', '500', '每个源最大保留文章数', NOW(), NOW())
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value);
