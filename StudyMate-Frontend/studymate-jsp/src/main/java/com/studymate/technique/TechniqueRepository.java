package com.studymate.technique;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TechniqueRepository extends JpaRepository<Technique, Integer> {

    @EntityGraph(attributePaths = "steps")
    List<Technique> findAllByOrderByIdAsc();

    Optional<Technique> findByCodeIgnoreCase(String code);
}
