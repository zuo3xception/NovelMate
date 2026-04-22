package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.conflict.PlotConflict;
import com.myagent.novelmate.domain.conflict.ConflictStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlotConflictRepository extends JpaRepository<PlotConflict, Long> {

    List<PlotConflict> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    List<PlotConflict> findByNovelIdAndStatusOrderByCreatedAtDesc(Long novelId, ConflictStatus status);
}