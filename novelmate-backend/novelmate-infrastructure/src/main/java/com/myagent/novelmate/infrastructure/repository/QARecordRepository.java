package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.knowledge.QARecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QARecordRepository extends JpaRepository<QARecord, Long> {

    Page<QARecord> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    List<QARecord> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<QARecord> findTop20ByUserIdOrderByCreatedAtDesc(Long userId);
}