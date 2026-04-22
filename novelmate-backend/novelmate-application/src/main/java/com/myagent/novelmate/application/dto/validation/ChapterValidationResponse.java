package com.myagent.novelmate.application.dto.validation;

import java.time.Instant;
import java.util.List;

/**
 * 章节校验响应
 */
public record ChapterValidationResponse(
    Long novelId,
    Long chapterId,
    Integer chapterNumber,
    String chapterTitle,
    OutlineMatchResult outlineMatch,
    CharacterConsistencyResult characterConsistency,
    WorldConsistencyResult worldConsistency,
    TimelineConsistencyResult timelineConsistency,
    PlotCoherenceResult plotCoherence,
    double overallScore,
    boolean passed,
    List<ValidationIssue> allIssues,
    String summary,
    String modelName,
    Integer tokensUsed,
    Instant createdAt
) {
    /**
     * 大纲匹配结果
     */
    public record OutlineMatchResult(
        double matchScore,
        boolean matchesOutline,
        Outline outlineReference,
        List<String> deviations,
        List<String> missingElements,
        List<String> extraElements,
        String suggestion
    ) {}

    /**
     * 大纲引用
     */
    public record Outline(
        Long outlineId,
        String outlineTitle,
        String outlineContent,
        Integer expectedChapterNumber
    ) {}

    /**
     * 角色一致性结果
     */
    public record CharacterConsistencyResult(
        double consistencyScore,
        List<CharacterIssue> characterIssues,
        List<String> appearingCharacters,
        List<String> missingExpectedCharacters,
        String overallAnalysis
    ) {}

    /**
     * 角色问题
     */
    public record CharacterIssue(
        Long characterId,
        String characterName,
        String issueType,
        String severity,
        String description,
        String evidence,
        String suggestion
    ) {}

    /**
     * 世界观一致性结果
     */
    public record WorldConsistencyResult(
        double consistencyScore,
        List<WorldIssue> worldIssues,
        List<String> violatedRules,
        List<String> referencedElements,
        String overallAnalysis
    ) {}

    /**
     * 世界观问题
     */
    public record WorldIssue(
        Long elementId,
        String elementType,
        String elementName,
        String issueType,
        String severity,
        String description,
        String suggestion
    ) {}

    /**
     * 时间线一致性结果
     */
    public record TimelineConsistencyResult(
        double consistencyScore,
        List<TimelineIssue> timelineIssues,
        String estimatedTimeInStory,
        List<String> inconsistencies,
        String overallAnalysis
    ) {}

    /**
     * 时间线问题
     */
    public record TimelineIssue(
        String issueType,
        String severity,
        String description,
        String evidence,
        String affectedCharacters,
        String suggestion
    ) {}

    /**
     * 情节连贯性结果
     */
    public record PlotCoherenceResult(
        double coherenceScore,
        List<PlotIssue> plotIssues,
        List<String> unresolvedThreads,
        List<String> weakConnections,
        String overallAnalysis
    ) {}

    /**
     * 情节问题
     */
    public record PlotIssue(
        String issueType,
        String severity,
        String description,
        String location,
        String relatedForeshadowing,
        String suggestion
    ) {}
}