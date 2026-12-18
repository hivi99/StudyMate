package com.studymate.session;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;

@Service
public class SessionPdfService {

    private static final Color NAVY = new Color(18, 52, 74);
    private static final Color TEAL = new Color(7, 141, 156);
    private static final Color MUTED = new Color(113, 134, 145);
    private static final Color SOFT_BG = new Color(245, 250, 251);
    private static final Color BORDER = new Color(210, 224, 228);

    private final ObjectMapper objectMapper;

    public SessionPdfService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public byte[] generatePdf(SessionPdfExportRequest req) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 42, 42, 44, 44);
        PdfWriter.getInstance(doc, out);
        doc.open();

        Font brandFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, TEAL);
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, NAVY);
        Font metaFont = FontFactory.getFont(FontFactory.HELVETICA, 10, MUTED);
        Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, TEAL);
        Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 11, Color.DARK_GRAY);

        Paragraph brand = new Paragraph("STUDYMATE · STUDY NOTES", brandFont);
        brand.setSpacingAfter(4);
        doc.add(brand);

        Paragraph title = new Paragraph(safe(req.topic(), "Study Notes"), titleFont);
        title.setSpacingAfter(4);
        doc.add(title);

        String techLabel = safe(req.techniqueName(), safe(req.technique(), "Study Session"));
        String subtitle = techLabel + (req.date() != null && !req.date().isBlank() ? "  ·  " + req.date() : "");
        Paragraph sub = new Paragraph(subtitle, metaFont);
        sub.setSpacingAfter(16);
        doc.add(sub);

        JsonNode meta = parseJson(req.metadataJson());
        String code = req.technique() == null ? "" : req.technique().trim().toLowerCase();

        if ("cornell".equals(code) && meta != null) {
            addCornellLayout(doc, meta, sectionFont, bodyFont);
        } else if ("feynman".equals(code) && meta != null) {
            addSection(doc, "Simplified Explanation", text(meta, "simplified"), sectionFont, bodyFont);
            addSection(doc, "Real-World Analogy", text(meta, "analogy"), sectionFont, bodyFont);
            if (meta.has("gaps") && meta.get("gaps").isArray() && !meta.get("gaps").isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (JsonNode g : meta.get("gaps")) {
                    boolean resolved = g.path("resolved").asBoolean(false);
                    sb.append(resolved ? "[x] " : "[ ] ").append(g.path("text").asText("")).append("\n");
                }
                addSection(doc, "Identified Gaps", sb.toString().trim(), sectionFont, bodyFont);
            }
            addSection(doc, "Initial Draft", text(meta, "draft"), sectionFont, bodyFont);
        } else if ("active".equals(code) && meta != null && meta.has("cards") && meta.get("cards").isArray()) {
            int correct = meta.path("correctCount").asInt(0);
            int total = meta.path("totalCount").asInt(0);
            int pct = meta.path("accuracyPercent").asInt(0);
            StringBuilder sb = new StringBuilder("Score: " + correct + "/" + total + " (" + pct + "%)\n\n");
            int idx = 1;
            for (JsonNode c : meta.get("cards")) {
                sb.append(idx++).append(". Q: ").append(c.path("question").asText("")).append("\n")
                        .append("   Expected: ").append(c.path("expected").asText("")).append("\n")
                        .append("   Your Answer: ").append(safe(c.path("answer").asText(""), "(blank)")).append("\n\n");
            }
            addSection(doc, "Active Recall Q&A", sb.toString().trim(), sectionFont, bodyFont);
        } else if ("pomodoro".equals(code) && meta != null) {
            int cycles = meta.path("completedCycles").asInt(0);
            int focusMins = meta.path("totalFocusMinutes").asInt(0);
            addSection(doc, "Pomodoro Summary", "Completed cycles: " + cycles + "\nTotal focus time: " + focusMins + " min", sectionFont, bodyFont);
            if (meta.has("distractionsLogged") && meta.get("distractionsLogged").isArray() && !meta.get("distractionsLogged").isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (JsonNode d : meta.get("distractionsLogged")) {
                    sb.append("• ").append(d.asText("")).append("\n");
                }
                addSection(doc, "Parked Distractions", sb.toString().trim(), sectionFont, bodyFont);
            }
        } else {
            addSection(doc, "Session Notes", safe(req.notes(), "(No notes recorded)"), sectionFont, bodyFont);
        }

        doc.close();
        return out.toByteArray();
    }

    private void addCornellLayout(Document doc, JsonNode meta, Font sectionFont, Font bodyFont) {
        PdfPTable table = new PdfPTable(new float[]{34f, 66f});
        table.setWidthPercentage(100);
        table.setSpacingAfter(12);

        table.addCell(makeCell("CUES & QUESTIONS", text(meta, "cues"), sectionFont, bodyFont));
        table.addCell(makeCell("MAIN NOTES", text(meta, "notes"), sectionFont, bodyFont));
        doc.add(table);

        addSection(doc, "Summary", safe(text(meta, "summary"), "(No summary)"), sectionFont, bodyFont);
    }

    private PdfPCell makeCell(String heading, String content, Font sectionFont, Font bodyFont) {
        PdfPCell cell = new PdfPCell();
        cell.setPadding(12);
        cell.setBorderColor(BORDER);
        cell.setBackgroundColor(SOFT_BG);
        cell.setVerticalAlignment(Element.ALIGN_TOP);
        Paragraph h = new Paragraph(heading, sectionFont);
        h.setSpacingAfter(6);
        cell.addElement(h);
        cell.addElement(new Paragraph(safe(content, "(Empty)"), bodyFont));
        return cell;
    }

    private void addSection(Document doc, String heading, String content, Font sectionFont, Font bodyFont) {
        if (content == null || content.isBlank()) {
            return;
        }
        PdfPTable box = new PdfPTable(1);
        box.setWidthPercentage(100);
        box.setSpacingAfter(12);
        box.addCell(makeCell(heading.toUpperCase(), content, sectionFont, bodyFont));
        doc.add(box);
    }

    private JsonNode parseJson(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readTree(raw);
        } catch (Exception e) {
            return null;
        }
    }

    private String text(JsonNode node, String field) {
        return node.has(field) && !node.get(field).isNull() ? node.get(field).asText("") : "";
    }

    private String safe(String val, String fallback) {
        return (val == null || val.isBlank()) ? fallback : val;
    }
}
