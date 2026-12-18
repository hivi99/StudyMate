package com.studymate.session;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record QuickSessionRequest(
        @NotBlank(message = "Topic name is required.")
        @Size(max = 150, message = "Topic name must be at most 150 characters.")
        String topic,

        String technique,

        @NotNull(message = "Please select a rating from 1 to 5.")
        @Min(value = 1, message = "Rating must be between 1 and 5.")
        @Max(value = 5, message = "Rating must be between 1 and 5.")
        Integer rating,

        String notes,

        @NotNull(message = "Minutes is required.")
        @Min(value = 1, message = "Minutes must be at least 1.")
        @Max(value = 720, message = "Minutes must be at most 720.")
        Integer minutes,

        String metadataJson
) {
    public QuickSessionRequest(String topic, String technique, Integer rating, String notes, Integer minutes) {
        this(topic, technique, rating, notes, minutes, null);
    }
}
