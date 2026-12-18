package com.studymate.technique;

import com.studymate.common.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TechniqueService {

    private final TechniqueRepository techniqueRepository;

    public TechniqueService(TechniqueRepository techniqueRepository) {
        this.techniqueRepository = techniqueRepository;
    }

    @Transactional(readOnly = true)
    public List<TechniqueDto> listAll() {
        return techniqueRepository.findAllByOrderByIdAsc().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public Technique getByCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Technique code is required.");
        }
        return techniqueRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new NotFoundException("Unknown technique: " + code));
    }

    public TechniqueDto toDto(Technique technique) {
        List<TechniqueStepDto> steps = technique.getSteps().stream()
                .map(s -> new TechniqueStepDto(
                        s.getStepOrder(),
                        s.getTitle(),
                        s.getDescription(),
                        s.getMinutes(),
                        s.isNotesEnabled()
                ))
                .toList();
        return new TechniqueDto(technique.getCode(), technique.getName(), technique.getDescription(), steps);
    }
}
