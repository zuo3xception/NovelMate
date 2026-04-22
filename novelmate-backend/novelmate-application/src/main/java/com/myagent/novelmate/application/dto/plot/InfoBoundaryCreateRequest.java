package com.myagent.novelmate.application.dto.plot;

import com.myagent.novelmate.domain.infoboundary.InfoStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record InfoBoundaryCreateRequest(
    @NotBlank(message = "信息类型不能为空")
    @Size(max = 100, message = "信息类型长度不能超过100字符")
    String infoType,

    @NotBlank(message = "信息内容不能为空")
    String infoContent,

    @NotBlank(message = "信息状态不能为空")
    InfoStatus infoStatus,

    LocalDateTime acquiredAt,

    String source
) {}