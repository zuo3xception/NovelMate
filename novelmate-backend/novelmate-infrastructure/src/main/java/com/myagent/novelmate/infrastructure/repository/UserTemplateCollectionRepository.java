package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.knowledge.UserTemplateCollection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserTemplateCollectionRepository extends JpaRepository<UserTemplateCollection, Long> {

    List<UserTemplateCollection> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<UserTemplateCollection> findByUserIdAndTemplateId(Long userId, Long templateId);

    boolean existsByUserIdAndTemplateId(Long userId, Long templateId);

    void deleteByUserIdAndTemplateId(Long userId, Long templateId);
}