package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.combat.CharacterSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CharacterSkillRepository extends JpaRepository<CharacterSkill, Long> {

    List<CharacterSkill> findByCharacterIdOrderByCreatedAtDesc(Long characterId);

    List<CharacterSkill> findBySkillId(Long skillId);

    Optional<CharacterSkill> findByCharacterIdAndSkillId(Long characterId, Long skillId);

    void deleteByCharacterIdAndSkillId(Long characterId, Long skillId);

    List<CharacterSkill> findByCharacterIdAndIsPrimaryTrue(Long characterId);

    boolean existsByCharacterIdAndSkillId(Long characterId, Long skillId);
}