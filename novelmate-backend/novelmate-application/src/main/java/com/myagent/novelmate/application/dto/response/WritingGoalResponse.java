package com.myagent.novelmate.application.dto.response;

import com.myagent.novelmate.domain.user.WritingGoal;

import java.time.LocalDate;

public record WritingGoalResponse(
    Long id,
    String goalType,
    Integer wordCount,
    LocalDate startDate,
    LocalDate endDate,
    Boolean active
) {
    public static WritingGoalResponse fromEntity(WritingGoal goal) {
        return new WritingGoalResponse(
            goal.getId(),
            goal.getGoalType().getValue(),
            goal.getWordCount(),
            goal.getStartDate(),
            goal.getEndDate(),
            goal.getActive()
        );
    }
}