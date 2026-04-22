-- ============================================================================
-- V20260420__combat_tables.sql
-- NovelMate 角色与战斗体系数据库迁移脚本
--
-- 版本: 1.0
-- 日期: 2026-04-20
-- 描述: 创建角色相关表和战斗体系相关表结构
--       (characters, character_relationships, character_appearances,
--        battle_systems, skills, character_skills)
--
-- MySQL版本要求: 5.7+ 或 MariaDB 10.2+
-- ============================================================================

-- ============================================================================
-- 1. 角色表
-- 功能: 定义小说中的角色
-- ============================================================================
CREATE TABLE IF NOT EXISTS characters (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    novel_id BIGINT NOT NULL COMMENT '所属小说ID',
    name VARCHAR(100) NOT NULL COMMENT '角色名称',
    age VARCHAR(50) COMMENT '年龄',
    gender VARCHAR(20) DEFAULT 'UNKNOWN' COMMENT '性别: MALE, FEMALE, UNKNOWN',
    identity VARCHAR(200) COMMENT '身份',
    personality TEXT COMMENT '性格描述',
    appearance TEXT COMMENT '外貌描述',
    background TEXT COMMENT '背景故事',
    avatar VARCHAR(255) COMMENT '头像URL',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT fk_char_novel FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE,
    INDEX idx_character_novel_id (novel_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ============================================================================
-- 2. 角色关系表
-- 功能: 定义角色之间的关系
-- ============================================================================
CREATE TABLE IF NOT EXISTS character_relationships (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '关系ID',
    character_id BIGINT NOT NULL COMMENT '角色ID',
    related_character_id BIGINT NOT NULL COMMENT '关联角色ID',
    relationship_type VARCHAR(50) NOT NULL COMMENT '关系类型',
    description TEXT COMMENT '关系描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    CONSTRAINT fk_rel_character FOREIGN KEY (character_id) REFERENCES characters(id) ON DELETE CASCADE,
    CONSTRAINT fk_rel_related FOREIGN KEY (related_character_id) REFERENCES characters(id) ON DELETE CASCADE,
    INDEX idx_rel_character_id (character_id),
    INDEX idx_rel_related_id (related_character_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色关系表';

-- ============================================================================
-- 3. 角色出场表
-- 功能: 记录角色在各章节的出场情况
-- ============================================================================
CREATE TABLE IF NOT EXISTS character_appearances (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '出场记录ID',
    character_id BIGINT NOT NULL COMMENT '角色ID',
    chapter_id BIGINT NOT NULL COMMENT '章节ID',
    appearance_type VARCHAR(20) COMMENT '出场类型: MAIN, SUPPORTING, MENTIONED',
    plot_summary TEXT COMMENT '出场情节概要',
    appearance_count INT COMMENT '出场次数(章节内)',
    key_actions TEXT COMMENT '关键对话/行为摘要',
    description TEXT COMMENT '出场描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    CONSTRAINT fk_appear_character FOREIGN KEY (character_id) REFERENCES characters(id) ON DELETE CASCADE,
    CONSTRAINT fk_appear_chapter FOREIGN KEY (chapter_id) REFERENCES chapters(id) ON DELETE CASCADE,
    CONSTRAINT uk_ca_character_chapter UNIQUE (character_id, chapter_id),
    INDEX idx_appear_character_id (character_id),
    INDEX idx_appear_chapter_id (chapter_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色出场表';

-- ============================================================================
-- 4. 战斗体系表
-- 功能: 定义小说世界观中的战斗规则和体系
-- ============================================================================
CREATE TABLE IF NOT EXISTS battle_systems (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '体系ID',
    novel_id BIGINT NOT NULL COMMENT '所属小说ID',
    name VARCHAR(100) NOT NULL COMMENT '体系名称',
    battle_type VARCHAR(20) NOT NULL COMMENT '战斗类型: TURN_BASED, REAL_TIME, POWER_COMPARISON, HYBRID',
    description TEXT COMMENT '体系描述',
    damage_formula TEXT COMMENT '伤害计算公式',
    battle_flow_rules TEXT COMMENT '战斗流程规则',
    turn_time_limit INT DEFAULT 0 COMMENT '回合时间限制(秒, 用于回合制)',
    max_turns INT DEFAULT 100 COMMENT '最大回合数(用于回合制)',
    enable_evasion BOOLEAN DEFAULT TRUE COMMENT '是否启用闪避机制',
    enable_critical_hit BOOLEAN DEFAULT TRUE COMMENT '是否启用暴击机制',
    enable_counter_attack BOOLEAN DEFAULT FALSE COMMENT '是否启用反击机制',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT fk_bs_novel FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE,
    INDEX idx_battle_sys_novel_id (novel_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='战斗体系表 - 定义世界观中的战斗规则和体系';

-- ============================================================================
-- 5. 技能表
-- 功能: 定义小说世界观中的技能
-- ============================================================================
CREATE TABLE IF NOT EXISTS skills (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '技能ID',
    battle_system_id BIGINT NOT NULL COMMENT '所属战斗体系ID',
    name VARCHAR(100) NOT NULL COMMENT '技能名称',
    skill_type VARCHAR(20) NOT NULL COMMENT '技能类型: ATTACK, DEFENSE, SUPPORT, CONTROL, HEAL, SPECIAL',
    level VARCHAR(50) COMMENT '技能等级',
    effects TEXT COMMENT '技能效果描述',
    damage_params TEXT COMMENT '伤害计算参数',
    cost INT DEFAULT 0 COMMENT '消耗值',
    cost_type VARCHAR(50) DEFAULT '灵力' COMMENT '消耗类型(如: 体力、灵力、法力等)',
    cooldown INT DEFAULT 0 COMMENT '冷却时间(回合数或秒数)',
    skill_range INT DEFAULT 0 COMMENT '施放距离',
    area_of_effect INT DEFAULT 1 COMMENT '作用范围(单位数量)',
    learning_conditions TEXT COMMENT '学习条件',
    description TEXT COMMENT '技能描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT fk_skill_battle_system FOREIGN KEY (battle_system_id) REFERENCES battle_systems(id) ON DELETE CASCADE,
    INDEX idx_skill_battle_system_id (battle_system_id),
    INDEX idx_skill_type (skill_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='技能表 - 定义世界观中的技能';

-- ============================================================================
-- 6. 角色技能表
-- 功能: 记录角色已学会的技能及熟练度
-- ============================================================================
CREATE TABLE IF NOT EXISTS character_skills (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    character_id BIGINT NOT NULL COMMENT '角色ID',
    skill_id BIGINT NOT NULL COMMENT '技能ID',
    proficiency_level INT DEFAULT 1 COMMENT '熟练度等级(1-10)',
    proficiency_progress INT DEFAULT 0 COMMENT '熟练度进度(0-100)',
    is_primary BOOLEAN DEFAULT FALSE COMMENT '是否为主技能',
    usage_count INT DEFAULT 0 COMMENT '使用次数统计',
    last_used_at TIMESTAMP NULL COMMENT '最后使用时间',
    learning_notes TEXT COMMENT '学习备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间(学会时间)',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT fk_cs_character FOREIGN KEY (character_id) REFERENCES characters(id) ON DELETE CASCADE,
    CONSTRAINT fk_cs_skill FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE,
    CONSTRAINT uk_character_skill UNIQUE (character_id, skill_id),
    INDEX idx_char_skill_character_id (character_id),
    INDEX idx_char_skill_skill_id (skill_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色技能表 - 记录角色已学会的技能及熟练度';

-- ============================================================================
-- 迁移脚本结束
-- ============================================================================