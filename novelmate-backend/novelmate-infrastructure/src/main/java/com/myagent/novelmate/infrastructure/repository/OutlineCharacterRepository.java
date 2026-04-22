package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.outline.OutlineCharacter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OutlineCharacterRepository extends JpaRepository<OutlineCharacter, Long> {

    List<OutlineCharacter> findByOutlineId(Long outlineId);

    void deleteByOutlineId(Long outlineId);

    void deleteByOutlineIdAndCharacterId(Long outlineId, Long characterId);

    boolean existsByOutlineIdAndCharacterId(Long outlineId, Long characterId);
}