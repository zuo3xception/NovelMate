package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.knowledge.TermDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TermDefinitionRepository extends JpaRepository<TermDefinition, Long> {

    Optional<TermDefinition> findByTermIgnoreCase(String term);

    @Query("SELECT t FROM TermDefinition t WHERE LOWER(t.term) LIKE LOWER(:query)")
    List<TermDefinition> findByTermContainingIgnoreCase(@Param("query") String query);

    List<TermDefinition> findByCategoryOrderByTerm(String category);

    List<TermDefinition> findAllByOrderByTermAsc();

    boolean existsByTermIgnoreCase(String term);
}