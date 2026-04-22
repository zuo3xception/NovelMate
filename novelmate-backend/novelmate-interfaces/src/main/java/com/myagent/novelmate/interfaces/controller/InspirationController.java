package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.inspiration.*;
import com.myagent.novelmate.application.service.InspirationService;
import com.myagent.novelmate.domain.inspiration.InspirationType;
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
@RequestMapping("/api/v1/novels/{novelId}/inspirations")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class InspirationController {

    private final InspirationService inspirationService;

    @GetMapping
    public ResponseEntity<List<InspirationResponse>> listInspirations(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long novelId) {
        return ResponseEntity.ok(inspirationService.listInspirations(principal.getId(), novelId));
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<InspirationResponse>> listInspirationsByType(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long novelId,
            @PathVariable InspirationType type) {
        return ResponseEntity.ok(inspirationService.listInspirationsByType(principal.getId(), novelId, type));
    }

    @GetMapping("/archived/{archived}")
    public ResponseEntity<List<InspirationResponse>> listInspirationsByArchived(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long novelId,
            @PathVariable Boolean archived) {
        return ResponseEntity.ok(inspirationService.listInspirationsByArchived(principal.getId(), novelId, archived));
    }

    @GetMapping("/{inspirationId}")
    public ResponseEntity<InspirationResponse> getInspiration(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long inspirationId) {
        return ResponseEntity.ok(inspirationService.getInspiration(principal.getId(), inspirationId));
    }

    @PostMapping
    public ResponseEntity<InspirationResponse> createInspiration(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long novelId,
            @Valid @RequestBody InspirationCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(inspirationService.createInspiration(principal.getId(), novelId, request));
    }

    @PutMapping("/{inspirationId}")
    public ResponseEntity<InspirationResponse> updateInspiration(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long inspirationId,
            @Valid @RequestBody InspirationUpdateRequest request) {
        return ResponseEntity.ok(inspirationService.updateInspiration(principal.getId(), inspirationId, request));
    }

    @DeleteMapping("/{inspirationId}")
    public ResponseEntity<Void> deleteInspiration(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long inspirationId) {
        inspirationService.deleteInspiration(principal.getId(), inspirationId);
        return ResponseEntity.noContent().build();
    }
}