package com.studymate.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "user_preferences")
public class UserPreference {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(length = 50)
    private String purpose;

    @Column(name = "daily_minutes")
    private Integer dailyMinutes;

    @Column(name = "learning_style", length = 50)
    private String learningStyle;

    protected UserPreference() {
    }

    public UserPreference(Long userId, String purpose, Integer dailyMinutes, String learningStyle) {
        this.userId = userId;
        this.purpose = purpose;
        this.dailyMinutes = dailyMinutes;
        this.learningStyle = learningStyle;
    }

    public Long getUserId() {
        return userId;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public Integer getDailyMinutes() {
        return dailyMinutes;
    }

    public void setDailyMinutes(Integer dailyMinutes) {
        this.dailyMinutes = dailyMinutes;
    }

    public String getLearningStyle() {
        return learningStyle;
    }

    public void setLearningStyle(String learningStyle) {
        this.learningStyle = learningStyle;
    }
}
