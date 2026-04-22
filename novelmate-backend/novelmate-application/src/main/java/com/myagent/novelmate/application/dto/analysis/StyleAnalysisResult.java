package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

/**
 * 风格分析结果
 */
public record StyleAnalysisResult(
    WritingStyleFeatures writingFeatures,
    LanguageStyle languageStyle,
    AuthorFingerprint authorFingerprint,
    List<String> styleTags,
    List<String> similarAuthors
) {}