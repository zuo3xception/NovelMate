package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.domain.novel.NovelStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NovelRepository extends JpaRepository<Novel, Long> {

    Page<Novel> findByUserIdOrderByUpdatedAtDesc(Long userId, Pageable pageable);

    Page<Novel> findByUserIdAndStatusOrderByUpdatedAtDesc(Long userId, NovelStatus status, Pageable pageable);

    List<Novel> findByUserIdOrderByUpdatedAtDesc(Long userId);

    List<Novel> findByUserIdAndStatusOrderByUpdatedAtDesc(Long userId, NovelStatus status);

    Optional<Novel> findByIdAndUserId(Long id, Long userId);

    boolean existsByUserIdAndTitle(Long userId, String title);

    @Query("SELECT COUNT(n) FROM Novel n WHERE n.user.id = :userId")
    long countByUserId(@Param("userId") Long userId);

    @Query("SELECT SUM(n.currentWordCount) FROM Novel n WHERE n.user.id = :userId")
    Long sumWordCountByUserId(@Param("userId") Long userId);

    @Query("SELECT n FROM Novel n WHERE n.user.id = :userId AND n.title LIKE %:title%")
    List<Novel> findByUserIdAndTitleContaining(@Param("userId") Long userId, @Param("title") String title);

    boolean existsByIdAndUserId(Long id, Long userId);

    List<Novel> findByGenreAndIdNot(String genre, Long id);
}