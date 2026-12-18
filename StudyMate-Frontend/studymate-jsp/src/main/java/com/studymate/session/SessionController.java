package com.studymate.session;

import com.studymate.auth.AppUserDetails;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api")
public class SessionController {

    private final SessionService sessionService;
    private final SessionPdfService sessionPdfService;

    public SessionController(SessionService sessionService, SessionPdfService sessionPdfService) {
        this.sessionService = sessionService;
        this.sessionPdfService = sessionPdfService;
    }

    @GetMapping("/sessions")
    public List<SessionDto> listSessions(@AuthenticationPrincipal AppUserDetails user) {
        return sessionService.listSessions(user.getId());
    }

    @PostMapping("/sessions/export-pdf")
    public ResponseEntity<byte[]> exportPdf(@Valid @RequestBody SessionPdfExportRequest request) {
        byte[] pdf = sessionPdfService.generatePdf(request);
        String slug = request.topic().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        if (slug.isBlank()) {
            slug = "study-notes";
        }
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + slug + ".pdf\"")
                .body(pdf);
    }

    @PostMapping("/tasks/{id}/complete")
    public SessionDto completeTask(@AuthenticationPrincipal AppUserDetails user,
                                   @PathVariable Long id,
                                   @Valid @RequestBody CompleteTaskRequest request) {
        return sessionService.completeTask(user.getId(), id, request);
    }

    @PostMapping("/sessions/quick")
    public ResponseEntity<SessionDto> createQuickSession(@AuthenticationPrincipal AppUserDetails user,
                                                         @Valid @RequestBody QuickSessionRequest request) {
        SessionDto created = sessionService.createQuickSession(user.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
