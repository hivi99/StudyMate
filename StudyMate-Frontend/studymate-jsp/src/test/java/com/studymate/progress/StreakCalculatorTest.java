package com.studymate.progress;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class StreakCalculatorTest {

    private final StreakCalculator calculator = new StreakCalculator();
    private final LocalDate today = LocalDate.of(2026, 12, 17);

    @Test
    void returnsZeroWhenNoSessions() {
        assertThat(calculator.calculate(Set.of(), today)).isZero();
    }

    @Test
    void countsConsecutiveDaysEndingToday() {
        Set<LocalDate> dates = Set.of(today, today.minusDays(1), today.minusDays(2), today.minusDays(5));
        assertThat(calculator.calculate(dates, today)).isEqualTo(3);
    }

    @Test
    void countsConsecutiveDaysEndingYesterdayWhenNothingToday() {
        Set<LocalDate> dates = Set.of(today.minusDays(1), today.minusDays(2));
        assertThat(calculator.calculate(dates, today)).isEqualTo(2);
    }

    @Test
    void returnsZeroWhenLastSessionWasTwoDaysAgo() {
        Set<LocalDate> dates = Set.of(today.minusDays(2), today.minusDays(3));
        assertThat(calculator.calculate(dates, today)).isZero();
    }
}
