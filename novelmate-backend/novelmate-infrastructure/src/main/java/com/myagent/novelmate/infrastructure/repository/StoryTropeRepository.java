package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.market.StoryTrope;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 故事套路 Repository
 */
@Repository
public interface StoryTropeRepository extends JpaRepository<StoryTrope, Long> {

    List<StoryTrope> findByGenreOrderByPopularityScoreDesc(String genre, Pageable pageable);

    List<StoryTrope> findAllByOrderByPopularityScoreDesc(Pageable pageable);
}