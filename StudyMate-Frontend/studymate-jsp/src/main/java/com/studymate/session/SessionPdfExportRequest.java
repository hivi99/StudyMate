package com.studymate.session;

import jakarta.validation.constraints.NotBlank;

public record SessionPdfExportRequest(
        @NotBlank(message = "Topic is required.")
        String topic,
        String technique,
        String techniqueName,
        String date,
        String notes,
        String metadataJson
) {
}
