package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.chapter.ChapterVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChapterVersionRepository extends JpaRepository<ChapterVersion, Long> {

    @Query("SELECT cv FROM ChapterVersion cv WHERE cv.chapter.id = :chapterId ORDER BY cv.versionNumber DESC")
    List<ChapterVersion> findByChapterIdOrderByVersionNumberDesc(@Param("chapterId") Long chapterId);

    @Query("SELECT cv FROM ChapterVersion cv WHERE cv.chapter.id = :chapterId ORDER BY cv.versionNumber DESC LIMIT 1")
    Optional<ChapterVersion> findLatestVersion(@Param("chapterId") Long chapterId);

    Optional<ChapterVersion> findByIdAndChapterId(Long id, Long chapterId);

    boolean existsByChapterIdAndVersionNumber(Long chapterId, Integer versionNumber);

    @Query("SELECT MAX(cv.versionNumber) FROM ChapterVersion cv WHERE cv.chapter.id = :chapterId")
    Integer findMaxVersionNumber(@Param("chapterId") Long chapterId);

    void deleteByChapterId(Long chapterId);

    @Query("SELECT cv FROM ChapterVersion cv WHERE cv.chapter.id = :chapterId AND cv.versionNumber = :versionNumber")
    Optional<ChapterVersion> findByChapterIdAndVersionNumber(@Param("chapterId") Long chapterId, @Param("versionNumber") Integer versionNumber);
}