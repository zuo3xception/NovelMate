package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.market.MarketTrend;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

/**
 * 市场趋势 Repository
 */
@Repository
public interface MarketTrendRepository extends JpaRepository<MarketTrend, Long> {

    List<MarketTrend> findByGenreOrderByTrendScoreDescDataDateDesc(String genre, Pageable pageable);

    List<MarketTrend> findAllByOrderByTrendScoreDescDataDateDesc(Pageable pageable);

    @Query("SELECT DISTINCT m.dataDate FROM MarketTrend m ORDER BY m.dataDate DESC")
    List<Instant> findLatestDataDate();
}