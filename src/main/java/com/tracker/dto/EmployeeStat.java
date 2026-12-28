package com.tracker.dto;
public record EmployeeStat(Long id, String name, long assigned, long completed, long pending, long onHold,
                           long completionPct, double avgDays, long onTime, long delayed, long score) {}
