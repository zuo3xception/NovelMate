package com.myagent.novelmate.application.dto.visualization;

import java.util.List;

public record WorldRelationGraphResponse(
    List<GraphNode> nodes,
    List<GraphEdge> edges,
    String layout
) {}