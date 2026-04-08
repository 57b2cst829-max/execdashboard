package com.mil.dashboard.execdashboard.controller;

import com.mil.dashboard.execdashboard.dto.AuditLogViewDTO;
import com.mil.dashboard.execdashboard.dto.LogFilter;
import com.mil.dashboard.execdashboard.service.AuditLogQueryService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/admin/api/audit-logs")
public class AuditLogController {

    private final AuditLogQueryService auditLogQueryService;

    public AuditLogController(AuditLogQueryService auditLogQueryService) {
        this.auditLogQueryService = auditLogQueryService;
    }

    @GetMapping
    public List<AuditLogViewDTO> getLogs(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {

        LogFilter filter = auditLogQueryService.normalize(new LogFilter(search, dateFrom, dateTo));
        return auditLogQueryService.findLogsForDisplay(filter);
    }
}
