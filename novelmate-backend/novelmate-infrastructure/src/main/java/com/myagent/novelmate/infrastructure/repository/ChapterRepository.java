package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.chapter.ChapterStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChapterRepository extends JpaRepository<Chapter, Long> {

    List<Chapter> findByNovelIdOrderByChapterNumberAsc(Long novelId);

    @Query("SELECT c FROM Chapter c WHERE c.novel.id = :novelId ORDER BY c.chapterNumber ASC")
    List<Chapter> findByNovelIdOrdered(@Param("novelId") Long novelId);

    Optional<Chapter> findByIdAndNovelId(Long id, Long novelId);

    boolean existsByNovelIdAndChapterNumber(Long novelId, Integer chapterNumber);

    @Modifying
    @Query("UPDATE Chapter c SET c.chapterNumber = :newNumber WHERE c.id = :id")
    void updateChapterNumber(@Param("id") Long id, @Param("newNumber") Integer newNumber);

    @Query("SELECT COUNT(c) FROM Chapter c WHERE c.novel.id = :novelId")
    long countByNovelId(@Param("novelId") Long novelId);

    @Query("SELECT SUM(c.wordCount) FROM Chapter c WHERE c.novel.id = :novelId")
    Long sumWordCountByNovelId(@Param("novelId") Long novelId);

    void deleteByNovelId(Long novelId);

    List<Chapter> findByNovelIdAndStatus(Long novelId, ChapterStatus status);

    @Query("SELECT MAX(c.chapterNumber) FROM Chapter c WHERE c.novel.id = :novelId")
    Integer findMaxChapterNumber(@Param("novelId") Long novelId);

    @Query("SELECT c FROM Chapter c WHERE c.novel.id = :novelId ORDER BY c.chapterNumber DESC LIMIT :limit")
    List<Chapter> findTopNByNovelIdOrderByNumberDesc(@Param("novelId") Long novelId, @Param("limit") int limit);
}