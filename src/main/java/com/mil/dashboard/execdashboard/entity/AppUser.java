package com.mil.dashboard.execdashboard.entity;

import jakarta.persistence.*;

@Entity
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String password;
    private String role;

    // 2FA ready
    private String phoneNumber;
    private boolean twoFactorEnabled;
    private String verificationCode;
    private Long codeExpiry;

    @OneToOne(optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    // ===== GETTERS =====
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public String getPhoneNumber() { return phoneNumber; }
    public boolean isTwoFactorEnabled() { return twoFactorEnabled; }
    public String getVerificationCode() { return verificationCode; }
    public Long getCodeExpiry() { return codeExpiry; }
    public Employee getEmployee() { return employee; }

    // ===== SETTERS =====
    public void setId(Long id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role) { this.role = role; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public void setTwoFactorEnabled(boolean twoFactorEnabled) { this.twoFactorEnabled = twoFactorEnabled; }
    public void setVerificationCode(String verificationCode) { this.verificationCode = verificationCode; }
    public void setCodeExpiry(Long codeExpiry) { this.codeExpiry = codeExpiry; }
    public void setEmployee(Employee employee) { this.employee = employee; }
}