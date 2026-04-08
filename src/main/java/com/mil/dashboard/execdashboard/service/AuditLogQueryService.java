package com.mil.dashboard.execdashboard.service;

import com.mil.dashboard.execdashboard.dto.AuditLogViewDTO;
import com.mil.dashboard.execdashboard.dto.LogFilter;
import com.mil.dashboard.execdashboard.entity.AuditLog;
import com.mil.dashboard.execdashboard.entity.Employee;
import com.mil.dashboard.execdashboard.entity.Rank;
import com.mil.dashboard.execdashboard.repository.AuditLogRepository;
import com.mil.dashboard.execdashboard.repository.EmployeeRepository;
import com.mil.dashboard.execdashboard.repository.TaskRepository;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import jakarta.persistence.criteria.Predicate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuditLogQueryService {

    private final AuditLogRepository auditLogRepository;
    private final TaskRepository taskRepository;
    private final EmployeeRepository employeeRepository;

    public AuditLogQueryService(AuditLogRepository auditLogRepository,
                                TaskRepository taskRepository,
                                EmployeeRepository employeeRepository) {
        this.auditLogRepository = auditLogRepository;
        this.taskRepository = taskRepository;
        this.employeeRepository = employeeRepository;
    }

    @Transactional(readOnly = true)
    public List<AuditLogViewDTO> findLogsForDisplay(LogFilter rawFilter) {
        LogFilter f = normalize(rawFilter);
        List<Long> taskIds = StringUtils.hasText(f.getSearch())
                ? taskRepository.findTaskIdsByTitleContaining(f.getSearch().trim())
                : Collections.emptyList();
        List<Long> empIds = StringUtils.hasText(f.getSearch())
                ? employeeRepository.findIdsByRankOrNameContaining(f.getSearch().trim())
                : Collections.emptyList();

        Specification<AuditLog> spec = buildSpecification(f, taskIds, empIds);
        List<AuditLog> rows = auditLogRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "timestamp"));
        return mapToDtos(rows);
    }

    @Transactional(readOnly = true)
    public List<AuditLogViewDTO> findLogsForExport(LogFilter rawFilter) {
        return findLogsForDisplay(rawFilter);
    }

    public LogFilter normalize(LogFilter raw) {
        if (raw == null) {
            return new LogFilter();
        }
        LogFilter f = new LogFilter();
        f.setSearch(blankToNull(raw.getSearch()));
        f.setDateFrom(raw.getDateFrom());
        f.setDateTo(raw.getDateTo());
        if (f.getDateFrom() != null && f.getDateTo() != null && f.getDateFrom().isAfter(f.getDateTo())) {
            var t = f.getDateFrom();
            f.setDateFrom(f.getDateTo());
            f.setDateTo(t);
        }
        return f;
    }

    private static String blankToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private Specification<AuditLog> buildSpecification(LogFilter f, List<Long> taskIds, List<Long> empIds) {
        return (root, query, cb) -> {
            List<Predicate> ands = new ArrayList<>();
            if (f.getDateFrom() != null) {
                LocalDateTime start = f.getDateFrom().atStartOfDay();
                ands.add(cb.greaterThanOrEqualTo(root.get("timestamp"), start));
            }
            if (f.getDateTo() != null) {
                LocalDateTime end = f.getDateTo().atTime(23, 59, 59, 999_999_999);
                ands.add(cb.lessThanOrEqualTo(root.get("timestamp"), end));
            }
            if (StringUtils.hasText(f.getSearch())) {
                String term = "%" + f.getSearch().trim().toLowerCase() + "%";
                List<Predicate> ors = new ArrayList<>();
                ors.add(cb.like(cb.lower(root.get("action")), term));
                if (!taskIds.isEmpty()) {
                    ors.add(root.get("taskId").in(taskIds));
                }
                if (!empIds.isEmpty()) {
                    ors.add(root.get("performedBy").in(empIds));
                }
                ands.add(cb.or(ors.toArray(Predicate[]::new)));
            }
            if (ands.isEmpty()) {
                return cb.conjunction();
            }
            return cb.and(ands.toArray(Predicate[]::new));
        };
    }

    private List<AuditLogViewDTO> mapToDtos(List<AuditLog> logs) {
        if (logs.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> taskIds = new HashSet<>();
        Set<Long> empIds = new HashSet<>();
        for (AuditLog al : logs) {
            if (al.getTaskId() != null) {
                taskIds.add(al.getTaskId());
            }
            if (al.getPerformedBy() != null) {
                empIds.add(al.getPerformedBy());
            }
        }
        Map<Long, String> taskTitles = new HashMap<>();
        if (!taskIds.isEmpty()) {
            taskRepository.findAllById(taskIds).forEach(t -> taskTitles.put(t.getId(), t.getTitle()));
        }
        Map<Long, Employee> employees = new HashMap<>();
        if (!empIds.isEmpty()) {
            employeeRepository.findAllByIdInWithRank(empIds).forEach(e -> employees.put(e.getId(), e));
        }
        return logs.stream().map(al -> toDto(al, taskTitles, employees)).collect(Collectors.toList());
    }

    private AuditLogViewDTO toDto(AuditLog al, Map<Long, String> taskTitles, Map<Long, Employee> employees) {
        String taskTitle = al.getTaskId() == null ? "—" : taskTitles.getOrDefault(al.getTaskId(), "(task removed)");
        Employee emp = al.getPerformedBy() == null ? null : employees.get(al.getPerformedBy());
        String performedByName = formatPerformer(emp);
        String details = buildDetails(al);
        return new AuditLogViewDTO(al.getTimestamp(), al.getAction(), taskTitle, performedByName, details);
    }

    private static String formatPerformer(Employee emp) {
        if (emp == null) {
            return "—";
        }
        String full = emp.getFullName() != null ? emp.getFullName().trim() : "";
        Rank rank = emp.getRank();
        if (rank == null) {
            return full.isEmpty() ? "—" : full;
        }
        String abbr = rank.getAbbreviation() != null ? rank.getAbbreviation().trim() : "";
        if (full.isEmpty()) {
            return abbr.isEmpty() ? "—" : abbr;
        }
        if (!abbr.isEmpty()) {
            String fullUpper = full.toUpperCase();
            String abbrUpper = abbr.toUpperCase();
            if (fullUpper.startsWith(abbrUpper + " ") || fullUpper.equals(abbrUpper)) {
                return full;
            }
        }
        return abbr.isEmpty() ? full : abbr + " " + full;
    }

    private static String buildDetails(AuditLog al) {
        if (StringUtils.hasText(al.getFieldName())) {
            StringBuilder sb = new StringBuilder(al.getFieldName().trim());
            if (al.getOldValue() != null || al.getNewValue() != null) {
                sb.append(": ");
                sb.append(al.getOldValue() == null || al.getOldValue().isBlank() ? "—" : al.getOldValue());
                sb.append(" → ");
                sb.append(al.getNewValue() == null || al.getNewValue().isBlank() ? "—" : al.getNewValue());
            }
            return sb.toString();
        }
        if (StringUtils.hasText(al.getOldValue()) || StringUtils.hasText(al.getNewValue())) {
            String o = al.getOldValue() == null ? "—" : al.getOldValue();
            String n = al.getNewValue() == null ? "—" : al.getNewValue();
            return o + " → " + n;
        }
        return "";
    }
}
