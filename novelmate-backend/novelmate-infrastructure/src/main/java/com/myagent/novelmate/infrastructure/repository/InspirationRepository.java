package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.inspiration.Inspiration;
import com.myagent.novelmate.domain.inspiration.InspirationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InspirationRepository extends JpaRepository<Inspiration, Long> {

    List<Inspiration> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    List<Inspiration> findByNovelIdAndTypeOrderByCreatedAtDesc(Long novelId, InspirationType type);

    List<Inspiration> findByNovelIdAndArchivedOrderByCreatedAtDesc(Long novelId, Boolean archived);

    List<Inspiration> findByNovelIdAndTypeAndArchivedOrderByCreatedAtDesc(Long novelId, InspirationType type, Boolean archived);
}