package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.system.SystemAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SystemAttributeRepository extends JpaRepository<SystemAttribute, Long> {

    List<SystemAttribute> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    SystemAttribute findByIdAndNovelId(Long id, Long novelId);

    void deleteByIdAndNovelId(Long id, Long novelId);
}