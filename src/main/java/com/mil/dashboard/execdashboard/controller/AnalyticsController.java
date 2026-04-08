package com.mil.dashboard.execdashboard.controller;

import com.mil.dashboard.execdashboard.domain.TaskStatusCodes;
import com.mil.dashboard.execdashboard.dto.TaskResponseDTO;
import com.mil.dashboard.execdashboard.entity.Employee;
import com.mil.dashboard.execdashboard.service.TaskService;
import com.mil.dashboard.execdashboard.service.EmployeeService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final TaskService taskService;
    private final EmployeeService employeeService;

    public AnalyticsController(TaskService taskService,
                               EmployeeService employeeService) {
        this.taskService = taskService;
        this.employeeService = employeeService;
    }

    @GetMapping("/priority")
    public Map<String, Long> priority(Authentication auth) {
        Employee e = employeeService.getEmployeeFromAuth(auth);
        boolean isAdmin = EmployeeService.isAdministrator(auth);

        return taskService.getTasksForEmployee(e, isAdmin)
                .stream()
                .collect(Collectors.groupingBy(
                        t -> t.getPriority() == null ? "UNSET" : t.getPriority(),
                        Collectors.counting()
                ));
    }

    @GetMapping("/summary")
    public Map<String, Object> summary(Authentication auth) {
        Employee e = employeeService.getEmployeeFromAuth(auth);
        boolean isAdmin = EmployeeService.isAdministrator(auth);

        List<TaskResponseDTO> tasks = taskService.getTasksForEmployee(e, isAdmin);

        long total = tasks.size();
        long completed = tasks.stream()
                .filter(t -> TaskStatusCodes.COMPLETED.equals(t.getStatusCode()))
                .count();

        long overdue = tasks.stream()
                .filter(t -> TaskStatusCodes.DELAYED.equals(t.getStatusCode()))
                .count();

        Map<String, Long> byCommand = tasks.stream()
                .filter(t -> t.getCommandName() != null)
                .collect(Collectors.groupingBy(
                        TaskResponseDTO::getCommandName,
                        Collectors.counting()
                ));

        return Map.of(
                "totalTasks", total,
                "completedTasks", completed,
                "overdueTasks", overdue,
                "tasksByCommand", byCommand
        );
    }
}
