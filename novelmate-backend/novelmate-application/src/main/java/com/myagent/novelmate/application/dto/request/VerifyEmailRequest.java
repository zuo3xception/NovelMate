package com.myagent.novelmate.application.dto.request;

import jakarta.validation.constraints.NotBlank;

public record VerifyEmailRequest(
    @NotBlank(message = "验证令牌不能为空")
    String token
) {}