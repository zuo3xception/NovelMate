package com.myagent.novelmate.application.dto.visualization;

public record GraphEdge(
    Long source,
    Long target,
    String label,
    String type,     // relationship, interaction, influence
    Integer weight
) {}