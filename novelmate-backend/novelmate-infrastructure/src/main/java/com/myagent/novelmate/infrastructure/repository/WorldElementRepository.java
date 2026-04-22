package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.world.WorldElement;
import com.myagent.novelmate.domain.world.WorldElementType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorldElementRepository extends JpaRepository<WorldElement, Long> {

    List<WorldElement> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    List<WorldElement> findByNovelIdAndTypeOrderByCreatedAtDesc(Long novelId, WorldElementType type);

    @Query("SELECT we FROM WorldElement we WHERE we.novel.id = :novelId ORDER BY we.type, we.name")
    List<WorldElement> findByNovelIdOrdered(@Param("novelId") Long novelId);

    void deleteByNovelId(Long novelId);
}