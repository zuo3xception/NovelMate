package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.cultivation.CultivationRealm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CultivationRealmRepository extends JpaRepository<CultivationRealm, Long> {

    List<CultivationRealm> findByCultivationSystemIdOrderByRealmOrderAsc(Long cultivationSystemId);

    CultivationRealm findByCultivationSystemIdAndRealmOrder(Long cultivationSystemId, Integer realmOrder);
}