package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.cultivation.CultivationSystem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CultivationSystemRepository extends JpaRepository<CultivationSystem, Long> {

    List<CultivationSystem> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    CultivationSystem findByIdAndNovelId(Long id, Long novelId);
}