package com.myagent.novelmate.application.dto.user;

import java.util.List;

public record UserDataExport(
    Long userId,
    String username,
    List<NovelExport> novels,
    List<CharacterExport> characters,
    List<SettingExport> settings,
    String exportedAt
) {
    public record NovelExport(Long id, String title, String genre, List<ChapterExport> chapters) {}
    public record ChapterExport(Long id, Integer number, String title, String content) {}
    public record CharacterExport(Long id, String name, String identity, Long novelId) {}
    public record SettingExport(String key, String value) {}
}