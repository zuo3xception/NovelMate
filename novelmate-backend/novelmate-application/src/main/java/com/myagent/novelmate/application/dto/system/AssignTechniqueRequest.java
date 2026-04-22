package com.myagent.novelmate.application.dto.system;

import jakarta.validation.constraints.NotNull;

public record AssignTechniqueRequest(
    @NotNull Long techniqueId,
    Boolean isPrimary,
    String notes
) {}