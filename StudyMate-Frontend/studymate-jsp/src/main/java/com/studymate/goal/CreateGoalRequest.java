package com.studymate.goal;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record CreateGoalRequest(
        @NotBlank(message = "Goal title is required.")
        @Size(max = 200, message = "Goal title must be at most 200 characters.")
        String title,

        @NotNull(message = "Deadline is required.")
        LocalDate deadline,

        @NotNull(message = "Daily minutes is required.")
        @Min(value = 5, message = "Daily minutes must be at least 5.")
        @Max(value = 720, message = "Daily minutes must be at most 720.")
        Integer dailyMinutes,

        @NotBlank(message = "Material type is required.")
        String material,

        @NotBlank(message = "Technique is required.")
        String technique,

        @NotEmpty(message = "Add at least one topic before generating your plan.")
        List<String> topics
) {
}
