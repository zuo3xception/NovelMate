package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.user.LLMConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LLMConfigRepository extends JpaRepository<LLMConfig, Long> {

    List<LLMConfig> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<LLMConfig> findByIdAndUserId(Long id, Long userId);

    Optional<LLMConfig> findByUserIdAndIsDefaultTrue(Long userId);

    @Modifying
    @Query("UPDATE LLMConfig c SET c.isDefault = false WHERE c.user.id = :userId")
    void unsetAllDefaults(@Param("userId") Long userId);

    void deleteByUserId(Long userId);
}