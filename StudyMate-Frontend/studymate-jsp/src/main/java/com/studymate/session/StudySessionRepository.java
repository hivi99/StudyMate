package com.studymate.session;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudySessionRepository extends JpaRepository<StudySession, Long> {

    @EntityGraph(attributePaths = "technique")
    List<StudySession> findByUserIdOrderBySessionDateDescIdDesc(Long userId);

    Optional<StudySession> findFirstByUserIdAndTopicNameIgnoreCaseAndTechniqueCodeOrderByIdDesc(
            Long userId, String topicName, String techniqueCode);
}
