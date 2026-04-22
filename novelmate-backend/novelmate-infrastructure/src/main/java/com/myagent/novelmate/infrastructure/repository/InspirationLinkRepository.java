package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.inspiration.InspirationLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InspirationLinkRepository extends JpaRepository<InspirationLink, Long> {

    List<InspirationLink> findByInspirationId(Long inspirationId);

    List<InspirationLink> findByNovelId(Long novelId);

    void deleteByInspirationId(Long inspirationId);
}