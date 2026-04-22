package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.cultivation.CultivationTechnique;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CultivationTechniqueRepository extends JpaRepository<CultivationTechnique, Long> {

    List<CultivationTechnique> findBySystemIdOrderByGradeAscNameAsc(Long systemId);

    List<CultivationTechnique> findByIsPublicTrueOrderByGradeAscNameAsc();

    @Query("SELECT t FROM CultivationTechnique t WHERE t.system.novel.id = :novelId ORDER BY t.grade, t.name")
    List<CultivationTechnique> findByNovelId(@Param("novelId") Long novelId);

    @Query("SELECT t FROM CultivationTechnique t WHERE t.system.id = :systemId AND t.minRealmLevel <= :realmLevel ORDER BY t.grade")
    List<CultivationTechnique> findAvailableForRealm(@Param("systemId") Long systemId, @Param("realmLevel") Integer realmLevel);
}