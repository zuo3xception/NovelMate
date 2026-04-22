package com.myagent.novelmate.application.dto.plot;

import com.myagent.novelmate.domain.timeline.TimeType;
import com.myagent.novelmate.domain.timeline.TimelineType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record TimelineCreateRequest(
    @NotBlank(message = "时间线名称不能为空")
    @Size(max = 200, message = "时间线名称长度不能超过200字符")
    String name,

    @NotBlank(message = "时间线类型不能为空")
    TimelineType timelineType,

    Long characterId,

    String description
) {}