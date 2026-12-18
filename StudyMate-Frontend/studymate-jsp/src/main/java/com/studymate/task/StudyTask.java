package com.studymate.task;

import com.studymate.goal.Goal;
import com.studymate.goal.Topic;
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
@Table(name = "study_tasks")
public class StudyTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "goal_id", nullable = false)
    private Goal goal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "topic_id", nullable = false)
    private Topic topic;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "technique_id", nullable = false)
    private Technique technique;

    @Column(name = "scheduled_date", nullable = false)
    private LocalDate scheduledDate;

    @Column(name = "review_round", nullable = false, columnDefinition = "TINYINT")
    private Integer reviewRound = 1;

    @Column(name = "planned_minutes", nullable = false)
    private Integer plannedMinutes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "ENUM('PENDING','COMPLETED')")
    private TaskStatus status = TaskStatus.PENDING;

    @Column(name = "completed_on")
    private LocalDate completedOn;

    protected StudyTask() {
    }

    public StudyTask(Goal goal, Topic topic, Technique technique, LocalDate scheduledDate, Integer reviewRound, Integer plannedMinutes) {
        this.goal = goal;
        this.topic = topic;
        this.technique = technique;
        this.scheduledDate = scheduledDate;
        this.reviewRound = reviewRound;
        this.plannedMinutes = plannedMinutes;
        this.status = TaskStatus.PENDING;
    }

    public Long getId() {
        return id;
    }

    public Goal getGoal() {
        return goal;
    }

    public Topic getTopic() {
        return topic;
    }

    public Technique getTechnique() {
        return technique;
    }

    public LocalDate getScheduledDate() {
        return scheduledDate;
    }

    public Integer getReviewRound() {
        return reviewRound;
    }

    public Integer getPlannedMinutes() {
        return plannedMinutes;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public LocalDate getCompletedOn() {
        return completedOn;
    }

    public void markCompleted(LocalDate completedOn) {
        this.status = TaskStatus.COMPLETED;
        this.completedOn = completedOn;
    }

    public void reschedule(LocalDate newDate) {
        this.scheduledDate = newDate;
    }
}
