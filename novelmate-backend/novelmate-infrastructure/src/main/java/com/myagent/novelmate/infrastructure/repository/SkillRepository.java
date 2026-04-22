package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.combat.Skill;
import com.myagent.novelmate.domain.combat.SkillType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    List<Skill> findByBattleSystemIdOrderByCreatedAtDesc(Long battleSystemId);

    List<Skill> findByBattleSystemIdAndSkillType(Long battleSystemId, SkillType skillType);

    @Query("SELECT s FROM Skill s WHERE s.battleSystem.novel.id = :novelId ORDER BY s.createdAt DESC")
    List<Skill> findByNovelIdOrderByCreatedAtDesc(@Param("novelId") Long novelId);

    @Query("SELECT s FROM Skill s WHERE s.battleSystem.novel.id = :novelId AND s.skillType = :skillType ORDER BY s.createdAt DESC")
    List<Skill> findByNovelIdAndSkillType(@Param("novelId") Long novelId, @Param("skillType") SkillType skillType);

    Skill findByIdAndBattleSystemId(Long id, Long battleSystemId);
}