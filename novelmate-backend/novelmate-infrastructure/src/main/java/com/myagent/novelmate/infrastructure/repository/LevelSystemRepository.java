package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.level.LevelSystem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LevelSystemRepository extends JpaRepository<LevelSystem, Long> {

    List<LevelSystem> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    LevelSystem findByIdAndNovelId(Long id, Long novelId);
}