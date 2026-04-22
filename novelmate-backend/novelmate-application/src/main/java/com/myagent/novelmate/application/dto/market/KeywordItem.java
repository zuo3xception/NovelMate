package com.myagent.novelmate.application.dto.market;

/**
 * 关键词项
 */
public record KeywordItem(
    String text,
    Integer value,
    Double trend
) {}