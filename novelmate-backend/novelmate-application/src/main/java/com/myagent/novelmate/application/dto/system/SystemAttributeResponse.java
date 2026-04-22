package com.myagent.novelmate.application.dto.system;

import com.myagent.novelmate.domain.system.SystemAttribute;

import java.math.BigDecimal;
import java.time.Instant;

public record SystemAttributeResponse(
    Long id,
    Long novelId,
    String name,
    String description,
    BigDecimal baseValue,
    BigDecimal maxValue,
    String growthFormula,
    String displayUnit,
    Instant createdAt,
    Instant updatedAt
) {
    public static SystemAttributeResponse fromEntity(SystemAttribute attr) {
        return new SystemAttributeResponse(
            attr.getId(),
            attr.getNovel().getId(),
            attr.getName(),
            attr.getDescription(),
            attr.getBaseValue(),
            attr.getMaxValue(),
            attr.getGrowthFormula(),
            attr.getDisplayUnit(),
            attr.getCreatedAt(),
            attr.getUpdatedAt()
        );
    }
}