package com.studymate.progress;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Set;

@Component
public class StreakCalculator {

    public int calculate(Set<LocalDate> sessionDates, LocalDate today) {
        if (sessionDates == null || sessionDates.isEmpty()) {
            return 0;
        }
        LocalDate cursor = sessionDates.contains(today) ? today : today.minusDays(1);
        int streak = 0;
        while (sessionDates.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }
}
