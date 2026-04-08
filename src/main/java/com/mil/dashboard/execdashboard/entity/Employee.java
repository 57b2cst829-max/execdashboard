package com.mil.dashboard.execdashboard.entity;

import jakarta.persistence.*;

@Entity
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ✅ FIX: One-to-One mapped by AppUser
    @OneToOne(mappedBy = "employee")
    private AppUser appUser;

    @Column(nullable = false)
    private String fullName;

    @Column(unique = true)
    private String serviceNumber;

    @ManyToOne(optional = false)
    @JoinColumn(name = "rank_id", nullable = false)
    private Rank rank;

    @ManyToOne(optional = false)
    @JoinColumn(name = "command_id", nullable = false)
    private Command command;

    // ===== GETTERS =====

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getServiceNumber() {
        return serviceNumber;
    }

    public Rank getRank() {
        return rank;
    }

    public Command getCommand() {
        return command;
    }

    // ===== SETTERS =====

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setServiceNumber(String serviceNumber) {
        this.serviceNumber = serviceNumber;
    }

    public void setRank(Rank rank) {
        this.rank = rank;
    }

    public void setCommand(Command command) {
        this.command = command;
    }
}