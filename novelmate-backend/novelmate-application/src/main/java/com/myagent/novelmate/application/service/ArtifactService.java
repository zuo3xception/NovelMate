package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.system.*;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.domain.artifact.Artifact;
import com.myagent.novelmate.domain.artifact.ArtifactSystem;
import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.infrastructure.repository.ArtifactRepository;
import com.myagent.novelmate.infrastructure.repository.ArtifactSystemRepository;
import com.myagent.novelmate.infrastructure.repository.CharacterRepository;
import com.myagent.novelmate.infrastructure.repository.NovelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ArtifactService {

    private final ArtifactSystemRepository artifactSystemRepository;
    private final ArtifactRepository artifactRepository;
    private final NovelRepository novelRepository;
    private final CharacterRepository characterRepository;

    // Artifact System operations
    @Transactional(readOnly = true)
    public List<ArtifactSystemResponse> listArtifactSystems(Long novelId) {
        return artifactSystemRepository.findByNovelIdOrderByCreatedAtDesc(novelId)
                .stream()
                .map(ArtifactSystemResponse::fromEntity)
                .toList();
    }

    public ArtifactSystemResponse createArtifactSystem(Long novelId, ArtifactSystemCreateRequest request) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        ArtifactSystem system = ArtifactSystem.builder()
                .novel(novel)
                .name(request.name())
                .gradeSystem(request.gradeSystem())
                .description(request.description())
                .build();

        ArtifactSystem saved = artifactSystemRepository.save(system);
        log.info("ArtifactSystem created for novel {}: {}", novelId, saved.getName());

        return ArtifactSystemResponse.fromEntity(saved);
    }

    public void deleteArtifactSystem(Long systemId) {
        ArtifactSystem system = artifactSystemRepository.findById(systemId)
                .orElseThrow(() -> new ResourceNotFoundException("法宝体系不存在: " + systemId));
        artifactSystemRepository.delete(system);
        log.info("ArtifactSystem deleted: {}", systemId);
    }

    // Artifact operations
    @Transactional(readOnly = true)
    public List<ArtifactResponse> listArtifacts(Long novelId) {
        return artifactRepository.findByNovelIdOrderByCreatedAtDesc(novelId)
                .stream()
                .map(ArtifactResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ArtifactResponse> listCharacterArtifacts(Long characterId) {
        return artifactRepository.findByOwnerId(characterId)
                .stream()
                .map(ArtifactResponse::fromEntity)
                .toList();
    }

    public ArtifactResponse createArtifact(Long novelId, ArtifactCreateRequest request) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        ArtifactSystem system = request.artifactSystemId() != null
                ? artifactSystemRepository.findById(request.artifactSystemId()).orElse(null)
                : null;

        Artifact artifact = Artifact.builder()
                .novel(novel)
                .artifactSystem(system)
                .name(request.name())
                .grade(request.grade())
                .artifactType(request.artifactType())
                .effects(request.effects())
                .requirements(request.requirements())
                .build();

        Artifact saved = artifactRepository.save(artifact);
        log.info("Artifact created for novel {}: {}", novelId, saved.getName());

        return ArtifactResponse.fromEntity(saved);
    }

    public ArtifactResponse assignArtifactToCharacter(Long artifactId, Long characterId) {
        Artifact artifact = artifactRepository.findById(artifactId)
                .orElseThrow(() -> new ResourceNotFoundException("法宝不存在: " + artifactId));

        Character character = characterRepository.findById(characterId)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + characterId));

        artifact.setOwner(character);
        Artifact updated = artifactRepository.save(artifact);
        log.info("Artifact {} assigned to character {}", artifactId, characterId);

        return ArtifactResponse.fromEntity(updated);
    }

    public void deleteArtifact(Long artifactId) {
        Artifact artifact = artifactRepository.findById(artifactId)
                .orElseThrow(() -> new ResourceNotFoundException("法宝不存在: " + artifactId));
        artifactRepository.delete(artifact);
        log.info("Artifact deleted: {}", artifactId);
    }
}