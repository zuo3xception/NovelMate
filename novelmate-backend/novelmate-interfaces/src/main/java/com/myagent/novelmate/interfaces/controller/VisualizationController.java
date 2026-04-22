package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.visualization.*;
import com.myagent.novelmate.application.service.VisualizationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "可视化", description = "数据可视化相关接口")
@RestController
@RequestMapping("/api/v1/novels/{novelId}/visualization")
@RequiredArgsConstructor
public class VisualizationController {

    private final VisualizationService visualizationService;

    @Operation(summary = "获取世界观关系图谱")
    @GetMapping("/world-graph")
    public ResponseEntity<WorldRelationGraphResponse> getWorldGraph(@PathVariable Long novelId) {
        WorldRelationGraphResponse graph = visualizationService.generateWorldRelationGraph(novelId);
        return ResponseEntity.ok(graph);
    }
}