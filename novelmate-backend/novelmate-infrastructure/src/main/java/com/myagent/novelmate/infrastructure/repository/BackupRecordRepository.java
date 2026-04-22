package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.backup.BackupRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BackupRecordRepository extends JpaRepository<BackupRecord, Long> {

    List<BackupRecord> findByUserIdOrderByCreatedAtDesc(Long userId);
}