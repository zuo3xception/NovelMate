package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.market.HotWork;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 热门作品 Repository
 */
@Repository
public interface HotWorkRepository extends JpaRepository<HotWork, Long> {

    List<HotWork> findByGenreOrderByHeatScoreDescRankingAsc(String genre, Pageable pageable);

    List<HotWork> findAllByOrderByHeatScoreDescRankingAsc(Pageable pageable);
}