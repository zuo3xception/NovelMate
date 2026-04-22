package com.myagent.novelmate.application.dto.visualization;

public record GraphNode(
    Long id,
    String label,
    String type,     // character, location, item, event
    String group,
    Double x,
    Double y
) {}