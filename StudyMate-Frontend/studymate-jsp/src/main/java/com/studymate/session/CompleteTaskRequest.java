package com.studymate.session;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CompleteTaskRequest(
        @NotNull(message = "Please select a rating from 1 to 5.")
        @Min(value = 1, message = "Rating must be between 1 and 5.")
        @Max(value = 5, message = "Rating must be between 1 and 5.")
        Integer rating,

        String notes,

        @Min(value = 1, message = "Minutes must be at least 1.")
        @Max(value = 720, message = "Minutes must be at most 720.")
        Integer minutes,

        String metadataJson,

        String recallEase
) {
    public CompleteTaskRequest(Integer rating, String notes, Integer minutes) {
        this(rating, notes, minutes, null, null);
    }
}
