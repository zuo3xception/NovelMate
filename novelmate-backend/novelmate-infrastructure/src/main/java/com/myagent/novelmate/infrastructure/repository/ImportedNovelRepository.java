package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.analysis.ImportedNovel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 导入小说 Repository
 */
@Repository
public interface ImportedNovelRepository extends JpaRepository<ImportedNovel, Long> {

    /**
     * 根据用户ID查询导入记录，按创建时间倒序
     */
    List<ImportedNovel> findByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * 根据用户ID和状态查询导入记录
     */
    List<ImportedNovel> findByUserIdAndStatus(Long userId, com.myagent.novelmate.domain.analysis.ImportStatus status);

    /**
     * 根据目标小说ID查询导入记录
     */
    ImportedNovel findByTargetNovelId(Long targetNovelId);
}