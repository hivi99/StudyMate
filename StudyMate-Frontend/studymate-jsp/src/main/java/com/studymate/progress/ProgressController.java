package com.studymate.progress;

import com.studymate.auth.AppUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ProgressController {

    private final ProgressService progressService;

    public ProgressController(ProgressService progressService) {
        this.progressService = progressService;
    }

    @GetMapping("/dashboard")
    public DashboardDto getDashboard(@AuthenticationPrincipal AppUserDetails user) {
        return progressService.getDashboard(user.getId());
    }

    @GetMapping("/progress")
    public ProgressDto getProgress(@AuthenticationPrincipal AppUserDetails user) {
        return progressService.getProgress(user.getId());
    }
}
