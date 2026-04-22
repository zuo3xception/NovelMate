package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.combat.BattleSystem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BattleSystemRepository extends JpaRepository<BattleSystem, Long> {

    List<BattleSystem> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    BattleSystem findByIdAndNovelId(Long id, Long novelId);
}