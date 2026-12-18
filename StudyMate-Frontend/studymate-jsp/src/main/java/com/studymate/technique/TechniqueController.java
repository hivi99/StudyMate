package com.studymate.technique;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TechniqueController {

    private final TechniqueService techniqueService;
    private final RecommendationService recommendationService;

    public TechniqueController(TechniqueService techniqueService,
                               RecommendationService recommendationService) {
        this.techniqueService = techniqueService;
        this.recommendationService = recommendationService;
    }

    @GetMapping("/techniques")
    public List<TechniqueDto> listTechniques() {
        return techniqueService.listAll();
    }

    @GetMapping("/recommendation")
    public RecommendationDto recommend(@RequestParam String material) {
        return recommendationService.recommend(material);
    }
}
