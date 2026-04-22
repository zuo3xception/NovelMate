package com.myagent.novelmate.application.dto.analysis;

/**
 * 语言风格
 */
public record LanguageStyle(
    String formality,             // formal/informal
    String tone,                  // dark/optimistic/serious
    String narrativePerspective,  // first/third
    String temporalFlow           // linear/non-linear
) {}