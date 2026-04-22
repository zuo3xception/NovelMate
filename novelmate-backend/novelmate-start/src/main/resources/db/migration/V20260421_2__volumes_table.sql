-- ============================================================================
-- V20260421__volumes_table.sql
-- 创建卷表，支持分卷分章的树形章节结构
-- ============================================================================

-- 创建卷表
CREATE TABLE IF NOT EXISTS volumes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '卷ID',
    novel_id BIGINT NOT NULL COMMENT '所属小说ID',
    volume_number INT NOT NULL COMMENT '卷序号，同一小说下唯一',
    title VARCHAR(100) NOT NULL COMMENT '卷名',
    description TEXT COMMENT '卷简介',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT fk_volume_novel FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE,
    INDEX idx_volume_novel_id (novel_id),
    UNIQUE INDEX idx_novel_volume_number (novel_id, volume_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='卷表 - 小说分卷组织章节';

-- 为章节表添加卷关联字段
ALTER TABLE chapters ADD COLUMN volume_id BIGINT NULL COMMENT '所属卷ID，可为空表示未分卷';
ALTER TABLE chapters ADD CONSTRAINT fk_chapter_volume FOREIGN KEY (volume_id) REFERENCES volumes(id) ON DELETE SET NULL;
ALTER TABLE chapters ADD INDEX idx_chapter_volume_id (volume_id);