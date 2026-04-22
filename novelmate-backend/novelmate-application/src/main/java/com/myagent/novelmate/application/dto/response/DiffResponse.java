package com.myagent.novelmate.application.dto.response;

public record DiffResponse(
    int added,
    int removed,
    int unchanged,
    String diffHtml
) {}