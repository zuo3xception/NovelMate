package com.myagent.novelmate.application.dto.request;

import jakarta.validation.constraints.Size;

public record VolumeUpdateRequest(
    @Size(max = 100, message = "卷名不能超过100个字符")
    String title,

    @Size(max = 2000, message = "简介不能超过2000个字符")
    String description,

    Integer volumeNumber
) {}