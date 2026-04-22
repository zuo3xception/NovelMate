package com.myagent.novelmate.domain.ai;

/**
 * AI 生成类型枚举
 */
public enum AiGenerationType {
    // 生成类
    CONTINUE("续写"),
    EXPAND("扩写"),
    ENHANCE("增强"),
    IMITATE("仿写"),
    VARIATION("多版本"),
    CHAT("对话"),
    QUALITY_EVAL("质量评估"),

    // 分析类
    FORESHADOWING_DETECT("伏笔检测"),
    BEHAVIOR_VALIDATE("信息边界校验"),
    CHARACTER_EXTRACT("角色提取"),
    OUTLINE_SUGGEST("大纲建议"),
    OUTLINE_NODE_SUGGEST("大纲节点建议"),
    BATTLE_SCENE("战斗场景"),
    BREAKTHROUGH_SCENE("突破场景"),
    CONFLICT_DETECT("冲突检测"),
    REVEAL_SUGGEST("揭示建议"),
    INTEREST_ANALYSIS("利益分析"),

    // 校验类
    CHAPTER_OUTLINE_VALIDATE("章节大纲校验"),
    CHAPTER_CHARACTER_VALIDATE("章节角色校验"),
    NOVEL_CHARACTER_VALIDATE("全书角色校验"),
    NOVEL_PLOT_VALIDATE("全书情节校验"),
    NOVEL_WORLD_VALIDATE("全书世界观校验"),
    NOVEL_TIMELINE_VALIDATE("全书时间线校验"),
    CHAPTER_FULL_VALIDATE("章节综合校验"),
    KNOWLEDGE_CASE_COMPARE("知识库对比"),
    TRENDING_WORK_COMPARE("热门作品对比");

    private final String displayName;

    AiGenerationType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}