package com.studymate.user;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PreferenceDto(
        @NotBlank(message = "Please select what you are studying for.")
        @Size(max = 50, message = "Purpose must be at most 50 characters.")
        String purpose,

        @NotNull(message = "Please select your daily study time.")
        @Min(value = 5, message = "Daily minutes must be at least 5.")
        @Max(value = 720, message = "Daily minutes must be at most 720.")
        Integer dailyMinutes,

        @NotBlank(message = "Please select what helps you learn best.")
        @Size(max = 50, message = "Learning style must be at most 50 characters.")
        String learningStyle
) {
}
