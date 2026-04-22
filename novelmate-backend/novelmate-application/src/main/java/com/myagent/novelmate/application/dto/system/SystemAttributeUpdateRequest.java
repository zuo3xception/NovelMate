package com.myagent.novelmate.application.dto.system;

import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record SystemAttributeUpdateRequest(
    @Size(max = 100, message = "属性名称长度不能超过100字符")
    String name,

    String description,

    BigDecimal baseValue,

    BigDecimal maxValue,

    String growthFormula,

    String displayUnit
) {}