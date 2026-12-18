package com.studymate.user;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PreferenceService {

    private final UserPreferenceRepository preferenceRepository;

    public PreferenceService(UserPreferenceRepository preferenceRepository) {
        this.preferenceRepository = preferenceRepository;
    }

    @Transactional(readOnly = true)
    public PreferenceDto getPreferences(Long userId) {
        return preferenceRepository.findById(userId)
                .map(p -> new PreferenceDto(p.getPurpose(), p.getDailyMinutes(), p.getLearningStyle()))
                .orElse(new PreferenceDto(null, null, null));
    }

    @Transactional
    public PreferenceDto savePreferences(Long userId, PreferenceDto dto) {
        UserPreference pref = preferenceRepository.findById(userId)
                .orElseGet(() -> new UserPreference(userId, dto.purpose(), dto.dailyMinutes(), dto.learningStyle()));
        pref.setPurpose(dto.purpose().trim());
        pref.setDailyMinutes(dto.dailyMinutes());
        pref.setLearningStyle(dto.learningStyle().trim());
        UserPreference saved = preferenceRepository.save(pref);
        return new PreferenceDto(saved.getPurpose(), saved.getDailyMinutes(), saved.getLearningStyle());
    }
}
