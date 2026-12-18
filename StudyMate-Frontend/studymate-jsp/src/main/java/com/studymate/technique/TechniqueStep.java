package com.studymate.technique;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "technique_steps")
public class TechniqueStep {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "technique_id", nullable = false)
    private Technique technique;

    @Column(name = "step_order", nullable = false, columnDefinition = "TINYINT")
    private Integer stepOrder;

    @Column(nullable = false, length = 80)
    private String title;

    @Column(nullable = false, length = 255)
    private String description;

    private Integer minutes;

    @Column(name = "notes_enabled", nullable = false)
    private boolean notesEnabled = true;

    protected TechniqueStep() {
    }

    public TechniqueStep(Technique technique, Integer stepOrder, String title, String description, Integer minutes, boolean notesEnabled) {
        this.technique = technique;
        this.stepOrder = stepOrder;
        this.title = title;
        this.description = description;
        this.minutes = minutes;
        this.notesEnabled = notesEnabled;
    }

    public Integer getId() {
        return id;
    }

    public Technique getTechnique() {
        return technique;
    }

    public Integer getStepOrder() {
        return stepOrder;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Integer getMinutes() {
        return minutes;
    }

    public boolean isNotesEnabled() {
        return notesEnabled;
    }
}
