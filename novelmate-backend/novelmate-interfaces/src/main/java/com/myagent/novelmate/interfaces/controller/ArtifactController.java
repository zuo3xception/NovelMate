package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.system.*;
import com.myagent.novelmate.application.service.ArtifactService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/novels/{novelId}/system/artifacts")
@RequiredArgsConstructor
public class ArtifactController {

    private final ArtifactService artifactService;

    // Artifact System endpoints
    @GetMapping("/systems")
    public ResponseEntity<List<ArtifactSystemResponse>> listArtifactSystems(@PathVariable Long novelId) {
        return ResponseEntity.ok(artifactService.listArtifactSystems(novelId));
    }

    @PostMapping("/systems")
    public ResponseEntity<ArtifactSystemResponse> createArtifactSystem(
            @PathVariable Long novelId,
            @Valid @RequestBody ArtifactSystemCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(artifactService.createArtifactSystem(novelId, request));
    }

    @DeleteMapping("/systems/{systemId}")
    public ResponseEntity<Void> deleteArtifactSystem(@PathVariable Long systemId) {
        artifactService.deleteArtifactSystem(systemId);
        return ResponseEntity.noContent().build();
    }

    // Artifact endpoints
    @GetMapping
    public ResponseEntity<List<ArtifactResponse>> listArtifacts(@PathVariable Long novelId) {
        return ResponseEntity.ok(artifactService.listArtifacts(novelId));
    }

    @GetMapping("/{artifactId}")
    public ResponseEntity<ArtifactResponse> getArtifact(@PathVariable Long artifactId) {
        return ResponseEntity.ok(artifactService.listArtifacts(null).stream()
                .filter(a -> a.id().equals(artifactId))
                .findFirst()
                .orElse(null));
    }

    @PostMapping
    public ResponseEntity<ArtifactResponse> createArtifact(
            @PathVariable Long novelId,
            @Valid @RequestBody ArtifactCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(artifactService.createArtifact(novelId, request));
    }

    @PostMapping("/{artifactId}/assign")
    public ResponseEntity<ArtifactResponse> assignArtifact(
            @PathVariable Long artifactId,
            @RequestParam Long characterId) {
        return ResponseEntity.ok(artifactService.assignArtifactToCharacter(artifactId, characterId));
    }

    @DeleteMapping("/{artifactId}")
    public ResponseEntity<Void> deleteArtifact(@PathVariable Long artifactId) {
        artifactService.deleteArtifact(artifactId);
        return ResponseEntity.noContent().build();
    }

    // Character artifacts endpoint
    @GetMapping("/characters/{characterId}")
    public ResponseEntity<List<ArtifactResponse>> listCharacterArtifacts(@PathVariable Long characterId) {
        return ResponseEntity.ok(artifactService.listCharacterArtifacts(characterId));
    }
}