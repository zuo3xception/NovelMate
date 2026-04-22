package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.character.CharacterAppearance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CharacterAppearanceRepository extends JpaRepository<CharacterAppearance, Long> {

    List<CharacterAppearance> findByCharacterIdOrderByChapterId(Long characterId);

    List<CharacterAppearance> findByChapterId(Long chapterId);

    Optional<CharacterAppearance> findByCharacterIdAndChapterId(Long characterId, Long chapterId);

    void deleteByCharacterId(Long characterId);

    @Query("SELECT ca FROM CharacterAppearance ca WHERE ca.character.novel.id = :novelId ORDER BY ca.chapter.chapterNumber")
    List<CharacterAppearance> findByNovelIdOrderByChapterNumber(Long novelId);
}