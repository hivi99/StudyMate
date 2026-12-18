package com.studymate.goal;

import com.studymate.technique.Technique;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "goals")
public class Goal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false)
    private LocalDate deadline;

    @Column(name = "daily_minutes", nullable = false)
    private Integer dailyMinutes;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_type", nullable = false, columnDefinition = "ENUM('THEORY','PROBLEM','MEMORY','MIXED')")
    private MaterialType materialType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "technique_id", nullable = false)
    private Technique technique;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "ENUM('ACTIVE','ARCHIVED')")
    private GoalStatus status = GoalStatus.ACTIVE;

    @Column(name = "created_on", nullable = false)
    private LocalDate createdOn;

    protected Goal() {
    }

    public Goal(Long userId, String title, LocalDate deadline, Integer dailyMinutes,
                MaterialType materialType, Technique technique, LocalDate createdOn) {
        this.userId = userId;
        this.title = title;
        this.deadline = deadline;
        this.dailyMinutes = dailyMinutes;
        this.materialType = materialType;
        this.technique = technique;
        this.status = GoalStatus.ACTIVE;
        this.createdOn = createdOn;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public Integer getDailyMinutes() {
        return dailyMinutes;
    }

    public MaterialType getMaterialType() {
        return materialType;
    }

    public Technique getTechnique() {
        return technique;
    }

    public GoalStatus getStatus() {
        return status;
    }

    public LocalDate getCreatedOn() {
        return createdOn;
    }

    public void archive() {
        this.status = GoalStatus.ARCHIVED;
    }
}
