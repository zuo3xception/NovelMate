package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.outline.Outline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OutlineRepository extends JpaRepository<Outline, Long> {

    List<Outline> findByNovelIdOrderBySortOrderAsc(Long novelId);

    List<Outline> findByParentIdOrderBySortOrderAsc(Long parentId);

    @Query("SELECT o FROM Outline o LEFT JOIN FETCH o.children WHERE o.novel.id = :novelId")
    List<Outline> findByNovelIdWithChildren(@Param("novelId") Long novelId);

    void deleteByNovelId(Long novelId);
}