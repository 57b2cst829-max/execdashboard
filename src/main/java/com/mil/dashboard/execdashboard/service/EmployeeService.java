package com.mil.dashboard.execdashboard.service;

import com.mil.dashboard.execdashboard.entity.Employee;
import com.mil.dashboard.execdashboard.repository.EmployeeRepository;
import com.mil.dashboard.execdashboard.exception.ErrorCode;
import com.mil.dashboard.execdashboard.exception.ResourceNotFoundException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final TaskPermissionService taskPermissionService;

    public EmployeeService(EmployeeRepository employeeRepository,
                           TaskPermissionService taskPermissionService) {
        this.employeeRepository = employeeRepository;
        this.taskPermissionService = taskPermissionService;
    }

    public static boolean isAdministrator(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if ("ROLE_ADMIN".equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }

    public Employee getEmployeeFromAuth(Authentication authentication) {

        String username = authentication.getName();

        return employeeRepository.findByAppUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found for user: " + username,
                        ErrorCode.ERR_EMPLOYEE_NOT_FOUND.name()
                ));
    }

    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found",
                        ErrorCode.ERR_EMPLOYEE_NOT_FOUND.name()));
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    /**
     * Assignee list: same-command pool for most users; Command 5 uses all commands with rank rules.
     */
    public List<Employee> getEmployeesForAssignment(Employee currentUser, boolean isAdmin) {
        if (taskPermissionService.isGlobalCommand5Employee(currentUser)) {
            return employeeRepository.findAllByOrderByFullNameAsc().stream()
                    .filter(e -> taskPermissionService.canAssignTo(currentUser, e, isAdmin))
                    .collect(Collectors.toList());
        }
        return employeeRepository.findByCommandOrderByFullNameAsc(currentUser.getCommand()).stream()
                .filter(e -> taskPermissionService.canAssignTo(currentUser, e, isAdmin))
                .collect(Collectors.toList());
    }
}
