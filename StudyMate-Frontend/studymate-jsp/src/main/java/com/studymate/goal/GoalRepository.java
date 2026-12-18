package com.studymate.goal;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GoalRepository extends JpaRepository<Goal, Long> {

    @EntityGraph(attributePaths = "technique")
    Optional<Goal> findFirstByUserIdAndStatusOrderByIdDesc(Long userId, GoalStatus status);

    List<Goal> findByUserIdAndStatus(Long userId, GoalStatus status);
}
