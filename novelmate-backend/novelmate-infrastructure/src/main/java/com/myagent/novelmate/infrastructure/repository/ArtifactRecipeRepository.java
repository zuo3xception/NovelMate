package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.system.ArtifactRecipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ArtifactRecipeRepository extends JpaRepository<ArtifactRecipe, Long> {

    Optional<ArtifactRecipe> findByArtifactId(Long artifactId);

    void deleteByArtifactId(Long artifactId);
}