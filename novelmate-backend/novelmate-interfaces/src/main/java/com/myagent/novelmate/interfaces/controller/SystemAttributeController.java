package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.system.*;
import com.myagent.novelmate.application.service.SystemAttributeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/novels/{novelId}/system/attributes")
@RequiredArgsConstructor
public class SystemAttributeController {

    private final SystemAttributeService attributeService;

    @GetMapping
    public ResponseEntity<List<SystemAttributeResponse>> listAttributes(@PathVariable Long novelId) {
        return ResponseEntity.ok(attributeService.listAttributes(novelId));
    }

    @GetMapping("/{attributeId}")
    public ResponseEntity<SystemAttributeResponse> getAttribute(@PathVariable Long attributeId) {
        return ResponseEntity.ok(attributeService.getAttribute(attributeId));
    }

    @PostMapping
    public ResponseEntity<SystemAttributeResponse> createAttribute(
            @PathVariable Long novelId,
            @Valid @RequestBody SystemAttributeCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(attributeService.createAttribute(novelId, request));
    }

    @PutMapping("/{attributeId}")
    public ResponseEntity<SystemAttributeResponse> updateAttribute(
            @PathVariable Long attributeId,
            @Valid @RequestBody SystemAttributeUpdateRequest request) {
        return ResponseEntity.ok(attributeService.updateAttribute(attributeId, request));
    }

    @DeleteMapping("/{attributeId}")
    public ResponseEntity<Void> deleteAttribute(@PathVariable Long attributeId) {
        attributeService.deleteAttribute(attributeId);
        return ResponseEntity.noContent().build();
    }
}