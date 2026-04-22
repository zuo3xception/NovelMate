package com.myagent.novelmate.application.dto.analysis;

import java.util.List;
import java.util.Map;

/**
 * 分析类型枚举
 */
public enum AnalysisType {
    STRUCTURE("structure"),
    CHARACTERS("characters"),
    PLOT("plot"),
    STYLE("style"),
    EMOTION("emotion"),
    CONSISTENCY("consistency");

    private final String value;

    AnalysisType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}