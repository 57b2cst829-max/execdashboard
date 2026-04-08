package com.mil.dashboard.execdashboard.dto;

import java.time.LocalDate;

public class LogFilter {

    private String search;
    private LocalDate dateFrom;
    private LocalDate dateTo;

    public LogFilter() {
    }

    public LogFilter(String search, LocalDate dateFrom, LocalDate dateTo) {
        this.search = search;
        this.dateFrom = dateFrom;
        this.dateTo = dateTo;
    }

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
    }

    public LocalDate getDateFrom() {
        return dateFrom;
    }

    public void setDateFrom(LocalDate dateFrom) {
        this.dateFrom = dateFrom;
    }

    public LocalDate getDateTo() {
        return dateTo;
    }

    public void setDateTo(LocalDate dateTo) {
        this.dateTo = dateTo;
    }
}
