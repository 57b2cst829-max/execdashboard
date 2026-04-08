package com.mil.dashboard.execdashboard.entity;

import jakarta.persistence.*;

@Entity
public class Rank {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false, unique = true)
    private String abbreviation;

    // 🔴 NEW FIELD — hierarchy level
    @Column(nullable = false)
    private int level;

    // Constructors
    public Rank() {}

    public Rank(String name, String abbreviation, int level) {
        this.name = name;
        this.abbreviation = abbreviation;
        this.level = level;
    }

    // Getters & Setters
    public Long getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAbbreviation() { return abbreviation; }
    public void setAbbreviation(String abbreviation) { this.abbreviation = abbreviation; }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
}