package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.foreshadowing.Foreshadowing;
import com.myagent.novelmate.domain.foreshadowing.ForeshadowingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ForeshadowingRepository extends JpaRepository<Foreshadowing, Long> {

    List<Foreshadowing> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    List<Foreshadowing> findByNovelIdAndStatusOrderByCreatedAtDesc(Long novelId, ForeshadowingStatus status);

    List<Foreshadowing> findByNovelIdAndStatusOrderByImportanceDesc(Long novelId, ForeshadowingStatus status);

    List<Foreshadowing> findByNovelIdOrderByImportanceDesc(Long novelId);
}