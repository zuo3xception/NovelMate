package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

/**
 * 作者指纹
 */
public record AuthorFingerprint(
    List<String> uniqueExpressions,
    List<String> repeatedPatterns,
    List<String> signaturePhrases
) {}