-- ============================================================================
-- V20260407__missing_features_tables.sql
-- NovelMate 缺失功能数据库迁移脚本
--
-- 版本: 1.0
-- 日期: 2026-04-07
-- 描述: 实现 22 项缺失功能的数据库表结构
--
-- MySQL版本要求: 5.7+ 或 MariaDB 10.2+
-- ============================================================================

-- ============================================================================
-- 1. AI 分析结果通用表
-- 功能: FR-178 伏笔检测, FR-193 信息边界校验, FR-171 冲突检测等
-- ============================================================================
CREATE TABLE IF NOT EXISTS ai_analysis_results (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    novel_id BIGINT COMMENT '关联的小说ID',
    chapter_id BIGINT COMMENT '关联的章节ID（可选）',
    analysis_type VARCHAR(50) NOT NULL COMMENT '分析类型：FORESHADOWING_DETECT, CONFLICT_DETECT, BEHAVIOR_VALIDATE等',
    input_json TEXT COMMENT '分析输入数据JSON',
    result_json TEXT COMMENT '分析结果数据JSON',
    model_name VARCHAR(100) COMMENT 'AI模型名称',
    tokens_used INT COMMENT '消耗token数',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_aar_novel_id (novel_id),
    INDEX idx_aar_type (analysis_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI分析结果表';

-- ============================================================================
-- 2. 章节即时分析表
-- 功能: FR-073 章节即时分析
-- ============================================================================
CREATE TABLE IF NOT EXISTS chapter_instant_analyses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    chapter_id BIGINT UNIQUE NOT NULL COMMENT '章节ID',
    plot_pace_score DECIMAL(5,2) COMMENT '情节节奏评分0-100',
    emotional_intensity_score DECIMAL(5,2) COMMENT '情感强度评分0-100',
    pace_analysis TEXT COMMENT '节奏分析详情JSON',
    emotional_curve TEXT COMMENT '情感曲线数据JSON',
    suggestions TEXT COMMENT '改进建议',
    analyzed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '分析时间',
    model_name VARCHAR(100) COMMENT 'AI模型名称',
    CONSTRAINT fk_cia_chapter FOREIGN KEY (chapter_id) REFERENCES chapters(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='章节即时分析表';

-- ============================================================================
-- 3. 角色弧光分析表
-- 功能: FR-115 角色弧光分析
-- ============================================================================
CREATE TABLE IF NOT EXISTS character_arc_analyses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    character_id BIGINT NOT NULL COMMENT '角色ID',
    arc_type TEXT COMMENT '弧光类型：成长型/堕落型/平坦型/复杂型',
    initial_state TEXT COMMENT '初始状态描述',
    turning_points TEXT COMMENT '转折点JSON数组',
    final_state TEXT COMMENT '最终状态描述',
    growth_analysis TEXT COMMENT '成长轨迹分析',
    key_events TEXT COMMENT '关键事件JSON数组',
    analyzed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '分析时间',
    CONSTRAINT fk_caa_character FOREIGN KEY (character_id) REFERENCES characters(id) ON DELETE CASCADE,
    INDEX idx_caa_character_id (character_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色弧光分析表';

-- ============================================================================
-- 4. 备份记录表
-- 功能: FR-162 备份文件加密
-- ============================================================================
CREATE TABLE IF NOT EXISTS backup_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    file_name VARCHAR(255) NOT NULL COMMENT '备份文件名',
    file_size BIGINT COMMENT '文件大小(字节)',
    encrypted BOOLEAN DEFAULT TRUE COMMENT '是否加密',
    backup_type VARCHAR(20) DEFAULT 'FULL' COMMENT '备份类型：FULL/PARTIAL',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    CONSTRAINT fk_br_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_br_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='备份记录表';

-- ============================================================================
-- 5. 灵感关联表
-- 功能: FR-061~064 灵感收集完整功能
-- ============================================================================
CREATE TABLE IF NOT EXISTS inspiration_links (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    inspiration_id BIGINT NOT NULL COMMENT '灵感ID',
    novel_id BIGINT COMMENT '关联小说ID',
    chapter_id BIGINT COMMENT '关联章节ID',
    link_type VARCHAR(20) DEFAULT 'MAIN' COMMENT '关联类型：MAIN/SECONDARY/POTENTIAL',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    CONSTRAINT fk_il_inspiration FOREIGN KEY (inspiration_id) REFERENCES inspirations(id) ON DELETE CASCADE,
    CONSTRAINT fk_il_novel FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE SET NULL,
    CONSTRAINT fk_il_chapter FOREIGN KEY (chapter_id) REFERENCES chapters(id) ON DELETE SET NULL,
    INDEX idx_il_inspiration_id (inspiration_id),
    INDEX idx_il_novel_id (novel_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='灵感关联表';

-- ============================================================================
-- 6. 法宝炼制配方表
-- 功能: FR-096 法宝炼制方法和材料需求
-- ============================================================================
CREATE TABLE IF NOT EXISTS artifact_recipes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    artifact_id BIGINT NOT NULL COMMENT '法宝ID',
    novel_id BIGINT NOT NULL COMMENT '小说ID',
    method TEXT COMMENT '炼制方法描述',
    materials TEXT COMMENT '材料需求JSON数组',
    steps TEXT COMMENT '炼制步骤JSON数组',
    required_days INT COMMENT '所需天数',
    success_rate INT COMMENT '成功率0-100',
    failure_consequence TEXT COMMENT '失败后果',
    prerequisites TEXT COMMENT '前置条件',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    CONSTRAINT fk_ar_artifact FOREIGN KEY (artifact_id) REFERENCES artifacts(id) ON DELETE CASCADE,
    CONSTRAINT fk_ar_novel FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE,
    INDEX idx_ar_artifact_id (artifact_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='法宝炼制配方表';

-- ============================================================================
-- 7. 角色出场记录表增强 (使用存储过程安全添加列)
-- 功能: FR-050 角色出场章节记录
-- ============================================================================

DELIMITER //

-- 创建安全添加列的存储过程
DROP PROCEDURE IF EXISTS safe_add_column //
CREATE PROCEDURE safe_add_column(
    IN table_name_param VARCHAR(100),
    IN column_name_param VARCHAR(100),
    IN column_definition VARCHAR(500)
)
BEGIN
    DECLARE column_exists INT DEFAULT 0;

    SELECT COUNT(*) INTO column_exists
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = table_name_param
      AND COLUMN_NAME = column_name_param;

    IF column_exists = 0 THEN
        SET @sql = CONCAT('ALTER TABLE `', table_name_param, '` ADD COLUMN `', column_name_param, '` ', column_definition);
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END //

DELIMITER ;

-- 为 character_appearances 表添加新字段
CALL safe_add_column('character_appearances', 'appearance_type', "VARCHAR(20) COMMENT '出场类型：MAIN-主角, SUPPORTING-配角, MENTIONED-提及'");
CALL safe_add_column('character_appearances', 'plot_summary', "TEXT COMMENT '出场情节概要'");
CALL safe_add_column('character_appearances', 'appearance_count', "INT COMMENT '出场次数'");
CALL safe_add_column('character_appearances', 'key_actions', "TEXT COMMENT '关键对话/行为摘要'");

-- 添加唯一约束（如果不存在）
SET @constraint_exists = (SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'character_appearances' AND CONSTRAINT_NAME = 'uk_ca_character_chapter');

SET @sql = IF(@constraint_exists = 0,
    'ALTER TABLE character_appearances ADD CONSTRAINT uk_ca_character_chapter UNIQUE (character_id, chapter_id)',
    'SELECT 1');

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 删除存储过程
DROP PROCEDURE IF EXISTS safe_add_column;

-- ============================================================================
-- 迁移脚本结束
-- ============================================================================