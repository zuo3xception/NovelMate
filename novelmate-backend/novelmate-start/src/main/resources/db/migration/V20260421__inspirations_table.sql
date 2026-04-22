-- ============================================================================
-- V20260421__inspirations_table.sql
-- 创建灵感表
-- ============================================================================

CREATE TABLE IF NOT EXISTS inspirations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '灵感ID',
    novel_id BIGINT NOT NULL COMMENT '所属小说ID',
    type VARCHAR(20) NOT NULL DEFAULT 'OTHER' COMMENT '灵感类型：IDEA-想法，QUOTE-引用，SCENE-场景，CHARACTER-角色，SETTING-设定，PLOT-情节，OTHER-其他',
    source_type VARCHAR(20) COMMENT '灵感来源：BOOK-书籍，MOVIE-影视，MUSIC-音乐，LIFE-生活，DREAM-梦境，CHAT-聊天，OTHER-其他',
    title VARCHAR(200) NOT NULL COMMENT '灵感标题',
    content TEXT COMMENT '灵感内容详情',
    tags JSON COMMENT '标签集合，JSON格式存储',
    metadata JSON COMMENT '扩展元数据，JSON格式存储',
    image_url VARCHAR(500) COMMENT '相关图片URL',
    reference_url VARCHAR(500) COMMENT '参考链接URL',
    is_archived BOOLEAN DEFAULT FALSE COMMENT '是否已归档',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT fk_inspiration_novel FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE,
    INDEX idx_inspiration_novel_id (novel_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='灵感表 - 收集创作灵感素材';