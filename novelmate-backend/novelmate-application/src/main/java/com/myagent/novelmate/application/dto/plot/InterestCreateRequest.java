package com.myagent.novelmate.application.dto.plot;

import com.myagent.novelmate.domain.interest.InterestType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InterestCreateRequest(
    @NotBlank(message = "利益类型不能为空")
    InterestType interestType,

    @NotBlank(message = "利益名称不能为空")
    @Size(max = 200, message = "利益名称长度不能超过200字符")
    String name,

    String description,

    Integer priority
) {}