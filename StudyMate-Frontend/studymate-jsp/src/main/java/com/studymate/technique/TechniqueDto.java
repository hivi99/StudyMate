package com.studymate.technique;

import java.util.List;

public record TechniqueDto(
        String code,
        String name,
        String description,
        List<TechniqueStepDto> steps
) {
}
