package com.myagent.novelmate.application.dto.analysis;

public record ViolationDetail(
    String type,           // used_unknown, missed_known
    String infoType,
    String description,
    String suggestion
) {}