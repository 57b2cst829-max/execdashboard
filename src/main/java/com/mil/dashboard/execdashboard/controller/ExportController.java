package com.mil.dashboard.execdashboard.controller;

import com.mil.dashboard.execdashboard.dto.AuditLogViewDTO;
import com.mil.dashboard.execdashboard.dto.LogFilter;
import com.mil.dashboard.execdashboard.service.AuditLogQueryService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/export")
public class ExportController {

    private final AuditLogQueryService auditLogQueryService;

    public ExportController(AuditLogQueryService auditLogQueryService) {
        this.auditLogQueryService = auditLogQueryService;
    }

    @GetMapping("/csv")
    public ResponseEntity<String> exportCSV(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {

        LogFilter filter = auditLogQueryService.normalize(new LogFilter(search, dateFrom, dateTo));
        List<AuditLogViewDTO> rows = auditLogQueryService.findLogsForExport(filter);

        String header = "Timestamp,Action,Task,Performed By,Details\n";
        String csv = header + rows.stream().map(this::toCsvRow).collect(Collectors.joining("\n"));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=logs.csv")
                .body(csv);
    }

    private String toCsvRow(AuditLogViewDTO l) {
        return String.join(",",
                esc(l.getTimestamp()),
                esc(l.getAction()),
                esc(l.getTaskTitle()),
                esc(l.getPerformedByName()),
                esc(l.getDetails())
        );
    }

    private static String esc(Object o) {
        if (o == null) {
            return "";
        }
        String s = String.valueOf(o);
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
