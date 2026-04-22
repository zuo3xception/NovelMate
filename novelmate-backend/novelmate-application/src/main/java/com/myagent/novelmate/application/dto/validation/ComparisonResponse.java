package com.myagent.novelmate.application.dto.validation;

import java.time.Instant;
import java.util.List;

/**
 * 对比分析响应
 */
public record ComparisonResponse(
    Long novelId,
    String comparisonType,
    List<ComparisonItem> comparisons,
    MultiDimensionAnalysis overallAnalysis,
    List<ImprovementSuggestion> suggestions,
    String modelName,
    Integer tokensUsed,
    Instant createdAt
) {
    /**
     * 单个对比项
     */
    public record ComparisonItem(
        Long caseId,
        String caseTitle,
        String caseAuthor,
        String caseGenre,
        double similarityScore,
        List<DimensionScore> dimensionScores,
        List<String> strengths,
        List<String> weaknesses,
        List<String> keyDifferences
    ) {}

    /**
     * 维度评分
     */
    public record DimensionScore(
        String dimension,
        double yourScore,
        double referenceScore,
        double gap,
        String analysis
    ) {}

    /**
     * 多维度分析
     */
    public record MultiDimensionAnalysis(
        PlotAnalysis plot,
        CharacterAnalysis character,
        StyleAnalysis style,
        StructureAnalysis structure,
        String overallSummary,
        double overallRating
    ) {}

    /**
     * 情节分析
     */
    public record PlotAnalysis(
        double coherenceScore,
        double tensionScore,
        double pacingScore,
        double originalityScore,
        List<String> plotStrengths,
        List<String> plotWeaknesses
    ) {}

    /**
     * 角色分析
     */
    public record CharacterAnalysis(
        double depthScore,
        double consistencyScore,
        double developmentScore,
        double relationScore,
        List<String> characterStrengths,
        List<String> characterWeaknesses
    ) {}

    /**
     * 风格分析
     */
    public record StyleAnalysis(
        double languageScore,
        double descriptionScore,
        double dialogueScore,
        double emotionScore,
        List<String> styleStrengths,
        List<String> styleWeaknesses
    ) {}

    /**
     * 结构分析
     */
    public record StructureAnalysis(
        double openingScore,
        double middleScore,
        double climaxScore,
        double endingScore,
        List<String> structureStrengths,
        List<String> structureWeaknesses
    ) {}

    /**
     * 改进建议
     */
    public record ImprovementSuggestion(
        String dimension,
        String priority,
        String issueDescription,
        String suggestion,
        List<String> actionItems,
        String referenceExample
    ) {}
}