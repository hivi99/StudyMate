package com.studymate.session;

import com.studymate.task.StudyTask;
import com.studymate.technique.Technique;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "study_sessions")
public class StudySession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id")
    private StudyTask task;

    @Column(name = "topic_name", nullable = false, length = 150)
    private String topicName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "technique_id", nullable = false)
    private Technique technique;

    @Column(nullable = false)
    private Integer minutes;

    @Column(nullable = false, columnDefinition = "TINYINT")
    private Integer rating;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "metadata_json", columnDefinition = "TEXT")
    private String metadataJson;

    @Column(name = "session_date", nullable = false)
    private LocalDate sessionDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected StudySession() {
    }

    public StudySession(Long userId,
                        StudyTask task,
                        String topicName,
                        Technique technique,
                        Integer minutes,
                        Integer rating,
                        String notes,
                        LocalDate sessionDate) {
        this(userId, task, topicName, technique, minutes, rating, notes, null, sessionDate);
    }

    public StudySession(Long userId,
                        StudyTask task,
                        String topicName,
                        Technique technique,
                        Integer minutes,
                        Integer rating,
                        String notes,
                        String metadataJson,
                        LocalDate sessionDate) {
        this.userId = userId;
        this.task = task;
        this.topicName = topicName;
        this.technique = technique;
        this.minutes = minutes;
        this.rating = rating;
        this.notes = notes;
        this.metadataJson = metadataJson;
        this.sessionDate = sessionDate;
    }

    @PrePersist
    void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public StudyTask getTask() {
        return task;
    }

    public String getTopicName() {
        return topicName;
    }

    public Technique getTechnique() {
        return technique;
    }

    public Integer getMinutes() {
        return minutes;
    }

    public Integer getRating() {
        return rating;
    }

    public String getNotes() {
        return notes;
    }

    public String getMetadataJson() {
        return metadataJson;
    }

    public LocalDate getSessionDate() {
        return sessionDate;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
