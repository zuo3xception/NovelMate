package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.artifact.ArtifactSystem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArtifactSystemRepository extends JpaRepository<ArtifactSystem, Long> {

    List<ArtifactSystem> findByNovelIdOrderByCreatedAtDesc(Long novelId);
}