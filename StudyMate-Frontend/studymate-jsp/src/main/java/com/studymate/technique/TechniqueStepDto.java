package com.studymate.technique;

public record TechniqueStepDto(
        int order,
        String title,
        String description,
        Integer minutes,
        boolean notesEnabled
) {
}
