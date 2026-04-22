package com.myagent.novelmate.application.dto.system;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WorldRuleCreateRequest(
    @NotBlank(message = "规则名称不能为空")
    @Size(max = 100, message = "规则名称长度不能超过100字符")
    String ruleName,

    String ruleType,

    String description,

    String constraints,

    String violationConsequences
) {}