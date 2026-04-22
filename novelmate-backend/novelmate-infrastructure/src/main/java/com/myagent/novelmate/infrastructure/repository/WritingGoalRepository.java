package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.user.WritingGoal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface WritingGoalRepository extends JpaRepository<WritingGoal, Long> {

    List<WritingGoal> findByUserIdOrderByStartDateDesc(Long userId);

    @Query("SELECT g FROM WritingGoal g WHERE g.user.id = :userId AND g.active = true AND g.startDate <= :date")
    List<WritingGoal> findActiveGoals(@Param("userId") Long userId, @Param("date") LocalDate date);

    void deleteByUserId(Long userId);
}