package com.studymate.user;

import com.studymate.auth.AppUserDetails;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me/preferences")
public class PreferenceController {

    private final PreferenceService preferenceService;

    public PreferenceController(PreferenceService preferenceService) {
        this.preferenceService = preferenceService;
    }

    @GetMapping
    public PreferenceDto getPreferences(@AuthenticationPrincipal AppUserDetails user) {
        return preferenceService.getPreferences(user.getId());
    }

    @PutMapping
    public PreferenceDto savePreferences(@AuthenticationPrincipal AppUserDetails user,
                                         @Valid @RequestBody PreferenceDto request) {
        return preferenceService.savePreferences(user.getId(), request);
    }
}
