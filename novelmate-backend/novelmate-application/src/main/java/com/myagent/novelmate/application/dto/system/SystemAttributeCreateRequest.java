package com.myagent.novelmate.application.dto.system;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record SystemAttributeCreateRequest(
    @NotBlank(message = "属性名称不能为空")
    @Size(max = 100, message = "属性名称长度不能超过100字符")
    String name,

    String description,

    BigDecimal baseValue,

    BigDecimal maxValue,

    String growthFormula,

    String displayUnit
) {}