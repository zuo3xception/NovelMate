package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.market.KeywordCloud;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 关键词云 Repository
 */
@Repository
public interface KeywordCloudRepository extends JpaRepository<KeywordCloud, Long> {

    List<KeywordCloud> findByGenreOrderByFrequencyDesc(String genre, Pageable pageable);

    List<KeywordCloud> findAllByOrderByFrequencyDesc(Pageable pageable);

    @Query("SELECT k.keyword as keyword, SUM(k.frequency) as totalFreq FROM KeywordCloud k GROUP BY k.keyword ORDER BY totalFreq DESC")
    List<Object[]> findTopKeywords(Pageable pageable);
}