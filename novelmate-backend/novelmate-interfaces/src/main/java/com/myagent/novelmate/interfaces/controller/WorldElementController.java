package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.world.*;
import com.myagent.novelmate.application.service.WorldElementService;
import com.myagent.novelmate.domain.world.WorldElementType;
import com.myagent.novelmate.infrastructure.security.UserPrincipal;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/novels/{novelId}/world-elements")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class WorldElementController {

    private final WorldElementService worldElementService;

    @GetMapping
    public ResponseEntity<List<WorldElementResponse>> listWorldElements(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long novelId) {
        return ResponseEntity.ok(worldElementService.listWorldElements(principal.getId(), novelId));
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<WorldElementResponse>> listWorldElementsByType(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long novelId,
            @PathVariable WorldElementType type) {
        return ResponseEntity.ok(worldElementService.listWorldElementsByType(principal.getId(), novelId, type));
    }

    @GetMapping("/{elementId}")
    public ResponseEntity<WorldElementResponse> getWorldElement(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long elementId) {
        return ResponseEntity.ok(worldElementService.getWorldElement(principal.getId(), elementId));
    }

    @PostMapping
    public ResponseEntity<WorldElementResponse> createWorldElement(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long novelId,
            @Valid @RequestBody WorldElementCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(worldElementService.createWorldElement(principal.getId(), novelId, request));
    }

    @PutMapping("/{elementId}")
    public ResponseEntity<WorldElementResponse> updateWorldElement(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long elementId,
            @Valid @RequestBody WorldElementUpdateRequest request) {
        return ResponseEntity.ok(worldElementService.updateWorldElement(principal.getId(), elementId, request));
    }

    @DeleteMapping("/{elementId}")
    public ResponseEntity<Void> deleteWorldElement(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long elementId) {
        worldElementService.deleteWorldElement(principal.getId(), elementId);
        return ResponseEntity.noContent().build();
    }
}