package com.studymate.technique;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Map;

@Service
public class RecommendationService {

    private static final Map<String, String> MATERIAL_TO_TECHNIQUE = Map.of(
            "theory", "feynman",
            "problem", "active",
            "memory", "spaced",
            "mixed", "pomodoro"
    );

    private static final Map<String, String> TECHNIQUE_REASONS = Map.of(
            "feynman", "best for understanding concepts by explaining them simply.",
            "active", "helps you test what you can solve without notes.",
            "spaced", "helps facts stay in your memory through repeat reviews.",
            "pomodoro", "helps you work in focused intervals.",
            "cornell", "helps organise and review structured notes."
    );

    private final TechniqueService techniqueService;

    public RecommendationService(TechniqueService techniqueService) {
        this.techniqueService = techniqueService;
    }

    public String recommendCode(String material) {
        if (material == null || material.isBlank()) {
            throw new IllegalArgumentException("Material type is required (theory, problem, memory, mixed).");
        }
        String code = MATERIAL_TO_TECHNIQUE.get(material.trim().toLowerCase(Locale.ROOT));
        if (code == null) {
            throw new IllegalArgumentException("Material must be one of: theory, problem, memory, mixed.");
        }
        return code;
    }

    @Transactional(readOnly = true)
    public RecommendationDto recommend(String material) {
        String code = recommendCode(material);
        Technique technique = techniqueService.getByCode(code);
        String reason = TECHNIQUE_REASONS.getOrDefault(code, technique.getDescription());
        return new RecommendationDto(technique.getCode(), technique.getName(), reason);
    }
}
