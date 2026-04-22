package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.artifact.Artifact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArtifactRepository extends JpaRepository<Artifact, Long> {

    List<Artifact> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    List<Artifact> findByOwnerId(Long ownerId);
}