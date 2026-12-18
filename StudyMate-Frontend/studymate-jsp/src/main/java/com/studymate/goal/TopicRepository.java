package com.studymate.goal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TopicRepository extends JpaRepository<Topic, Long> {
    List<Topic> findByGoalIdOrderByPositionAsc(Long goalId);
}
