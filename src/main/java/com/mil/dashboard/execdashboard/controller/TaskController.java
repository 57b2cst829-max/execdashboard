package com.mil.dashboard.execdashboard.controller;

import com.mil.dashboard.execdashboard.dto.TaskRequestDTO;
import com.mil.dashboard.execdashboard.dto.TaskResponseDTO;
import com.mil.dashboard.execdashboard.entity.Employee;
import com.mil.dashboard.execdashboard.service.TaskService;
import com.mil.dashboard.execdashboard.service.EmployeeService;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;
    private final EmployeeService employeeService;

    public TaskController(TaskService taskService, EmployeeService employeeService) {
        this.taskService = taskService;
        this.employeeService = employeeService;
    }

    @PostMapping
    public TaskResponseDTO createTask(@Valid @RequestBody TaskRequestDTO dto,
                                      Authentication auth) {
        Employee user = employeeService.getEmployeeFromAuth(auth);
        boolean isAdmin = EmployeeService.isAdministrator(auth);
        return taskService.createTask(dto, user, isAdmin);
    }

    @PutMapping("/{id}")
    public TaskResponseDTO updateTask(@PathVariable Long id,
                                      @Valid @RequestBody TaskRequestDTO dto,
                                      Authentication auth) {
        Employee user = employeeService.getEmployeeFromAuth(auth);
        boolean isAdmin = EmployeeService.isAdministrator(auth);
        return taskService.updateTask(id, dto, user, isAdmin);
    }

    @DeleteMapping("/{id}")
    public String deleteTask(@PathVariable Long id,
                             Authentication auth) {
        Employee user = employeeService.getEmployeeFromAuth(auth);
        boolean isAdmin = EmployeeService.isAdministrator(auth);
        taskService.deleteTask(id, user, isAdmin);
        return "Deleted";
    }
}
