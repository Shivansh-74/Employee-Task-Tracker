package com.tracker.dto;
public record ProjectStat(Long id, String name, String code, long total, long assigned, long inProgress,
                          long taskDone, long testingDone, long commitDone, long onHold, long pending, long completion) {}
