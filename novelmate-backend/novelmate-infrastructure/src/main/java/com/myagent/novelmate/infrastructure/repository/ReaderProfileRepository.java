package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.market.ReaderProfile;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 读者画像 Repository
 */
@Repository
public interface ReaderProfileRepository extends JpaRepository<ReaderProfile, Long> {

    List<ReaderProfile> findByGenreOrderByEngagementScoreDesc(String genre, Pageable pageable);

    List<ReaderProfile> findAllByOrderByEngagementScoreDesc(Pageable pageable);

    Optional<ReaderProfile> findFirstByGenreOrderByDataDateDesc(String genre);
}