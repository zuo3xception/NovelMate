package com.myagent.novelmate.application.dto.plot;

import com.myagent.novelmate.domain.timeline.TimeType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record TimelineEventCreateRequest(
    @NotBlank(message = "事件标题不能为空")
    @Size(max = 200, message = "事件标题长度不能超过200字符")
    String title,

    String description,

    @NotBlank(message = "时间类型不能为空")
    TimeType timeType,

    LocalDateTime absoluteTime,

    String relativeTimeDescription,

    Long chapterId,

    Integer sortOrder
) {}