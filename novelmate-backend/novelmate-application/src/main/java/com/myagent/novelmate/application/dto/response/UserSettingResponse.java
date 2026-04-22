package com.myagent.novelmate.application.dto.response;

import com.myagent.novelmate.domain.user.UserSetting;

public record UserSettingResponse(
    Long id,
    Long userId,
    Long defaultLlmId,
    Integer autoSaveInterval,
    String theme,
    String language
) {
    public static UserSettingResponse fromEntity(UserSetting setting) {
        return new UserSettingResponse(
            setting.getId(),
            setting.getUser().getId(),
            setting.getDefaultLlmId(),
            setting.getAutoSaveInterval(),
            setting.getTheme(),
            setting.getLanguage()
        );
    }
}