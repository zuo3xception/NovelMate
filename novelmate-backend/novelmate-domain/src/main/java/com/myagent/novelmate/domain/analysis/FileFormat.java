package com.myagent.novelmate.domain.analysis;

/**
 * 文件格式枚举
 */
public enum FileFormat {
    TXT("txt"),
    EPUB("epub"),
    DOCX("docx");

    private final String value;

    FileFormat(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}