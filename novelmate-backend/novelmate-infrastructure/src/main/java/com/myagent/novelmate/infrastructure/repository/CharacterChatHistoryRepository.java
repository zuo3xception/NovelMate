package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.ai.CharacterChatHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CharacterChatHistoryRepository extends JpaRepository<CharacterChatHistory, Long> {

    List<CharacterChatHistory> findByNovelIdAndCharacterIdOrderByCreatedAtDesc(Long novelId, Long characterId);

    List<CharacterChatHistory> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    @Modifying
    @Query("DELETE FROM CharacterChatHistory h WHERE h.novelId = :novelId")
    void deleteByNovelId(@Param("novelId") Long novelId);

    @Modifying
    @Query("DELETE FROM CharacterChatHistory h WHERE h.novelId = :novelId AND h.characterId = :characterId")
    void deleteByNovelIdAndCharacterId(@Param("novelId") Long novelId, @Param("characterId") Long characterId);
}