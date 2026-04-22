package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.character.Character;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CharacterRepository extends JpaRepository<Character, Long> {

    List<Character> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    @Query("SELECT c FROM Character c LEFT JOIN FETCH c.relationships WHERE c.id = :id")
    Character findByIdWithRelationships(@Param("id") Long id);

    @Query("SELECT c FROM Character c WHERE c.novel.id = :novelId ORDER BY c.name ASC")
    List<Character> findByNovelIdOrdered(@Param("novelId") Long novelId);

    @Query("SELECT COUNT(c) FROM Character c WHERE c.novel.id = :novelId")
    long countByNovelId(@Param("novelId") Long novelId);

    void deleteByNovelId(Long novelId);
}