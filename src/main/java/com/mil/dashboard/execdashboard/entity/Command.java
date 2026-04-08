package com.mil.dashboard.execdashboard.entity;

import jakarta.persistence.*;
import java.util.List;

@Entity
public class Command {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    // One Command → Many Employees
    @OneToMany(mappedBy = "command")
    private List<Employee> employees;

    // One Command → Many Tasks
    @OneToMany(mappedBy = "command")
    private List<Task> tasks;

    // Constructors
    public Command() {}

    public Command(String name) {
        this.name = name;
    }

    // Getters & Setters
    public Long getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<Employee> getEmployees() { return employees; }
    public void setEmployees(List<Employee> employees) { this.employees = employees; }

    public List<Task> getTasks() { return tasks; }
    public void setTasks(List<Task> tasks) { this.tasks = tasks; }
}