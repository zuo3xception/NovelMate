package com.myagent.novelmate.application.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UserUpdateRequest(
    @Size(max = 50, message = "昵称长度不能超过50")
    String nickname,

    String avatar,

    @Email(message = "邮箱格式不正确")
    String email
) {}