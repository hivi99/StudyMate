package com.studymate.technique;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "techniques")
public class Technique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 60)
    private String name;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(name = "best_for", length = 30)
    private String bestFor;

    @OneToMany(mappedBy = "technique")
    @OrderBy("stepOrder ASC")
    private List<TechniqueStep> steps = new ArrayList<>();

    protected Technique() {
    }

    public Technique(String code, String name, String description, String bestFor) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.bestFor = bestFor;
    }

    public Integer getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getBestFor() {
        return bestFor;
    }

    public List<TechniqueStep> getSteps() {
        return steps;
    }
}
