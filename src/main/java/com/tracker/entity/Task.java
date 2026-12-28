package com.tracker.entity;
import com.tracker.enums.Priority;
import com.tracker.enums.TaskStatus;
import jakarta.persistence.*;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity @Table(name = "tasks")
public class Task {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 200) private String title;
    @Column(length = 2000) private String description;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "project_id") private Project project;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "assigned_to") private User assignedTo;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "created_by") private User createdBy;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private Priority priority = Priority.MEDIUM;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private TaskStatus status = TaskStatus.ASSIGNED;
    @Enumerated(EnumType.STRING) @Column(length = 20) private TaskStatus statusBeforeHold;
    private LocalDate dueDate;
    private LocalDateTime assignedAt;
    private LocalDateTime startedAt;
    private LocalDateTime taskDoneAt;
    private LocalDateTime testingDoneAt;
    private LocalDateTime commitDoneAt;
    private LocalDateTime holdSince;
    @Column(length = 500) private String holdReason;
    private long totalHoldMinutes;
    private boolean selfCreated;

    @PrePersist void prePersist() { if (assignedAt == null) assignedAt = LocalDateTime.now(); }

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; } public void setTitle(String v) { this.title = v; }
    public String getDescription() { return description; } public void setDescription(String v) { this.description = v; }
    public Project getProject() { return project; } public void setProject(Project v) { this.project = v; }
    public User getAssignedTo() { return assignedTo; } public void setAssignedTo(User v) { this.assignedTo = v; }
    public User getCreatedBy() { return createdBy; } public void setCreatedBy(User v) { this.createdBy = v; }
    public Priority getPriority() { return priority; } public void setPriority(Priority v) { this.priority = v; }
    public TaskStatus getStatus() { return status; } public void setStatus(TaskStatus v) { this.status = v; }
    public TaskStatus getStatusBeforeHold() { return statusBeforeHold; } public void setStatusBeforeHold(TaskStatus v) { this.statusBeforeHold = v; }
    public LocalDate getDueDate() { return dueDate; } public void setDueDate(LocalDate v) { this.dueDate = v; }
    public LocalDateTime getAssignedAt() { return assignedAt; } public void setAssignedAt(LocalDateTime v) { this.assignedAt = v; }
    public LocalDateTime getStartedAt() { return startedAt; } public void setStartedAt(LocalDateTime v) { this.startedAt = v; }
    public LocalDateTime getTaskDoneAt() { return taskDoneAt; } public void setTaskDoneAt(LocalDateTime v) { this.taskDoneAt = v; }
    public LocalDateTime getTestingDoneAt() { return testingDoneAt; } public void setTestingDoneAt(LocalDateTime v) { this.testingDoneAt = v; }
    public LocalDateTime getCommitDoneAt() { return commitDoneAt; } public void setCommitDoneAt(LocalDateTime v) { this.commitDoneAt = v; }
    public LocalDateTime getHoldSince() { return holdSince; } public void setHoldSince(LocalDateTime v) { this.holdSince = v; }
    public String getHoldReason() { return holdReason; } public void setHoldReason(String v) { this.holdReason = v; }
    public long getTotalHoldMinutes() { return totalHoldMinutes; } public void setTotalHoldMinutes(long v) { this.totalHoldMinutes = v; }
    public boolean isSelfCreated() { return selfCreated; } public void setSelfCreated(boolean v) { this.selfCreated = v; }

    // ---------- derived values (aging excludes time spent on hold) ----------
    public long getAgingMinutes() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end = commitDoneAt != null ? commitDoneAt : now;
        long m = Duration.between(assignedAt, end).toMinutes() - totalHoldMinutes;
        if (status == TaskStatus.ON_HOLD && holdSince != null) m -= Duration.between(holdSince, now).toMinutes();
        return Math.max(0, m);
    }
    public long getAgingDays() { return getAgingMinutes() / 1440; }
    public String getAgingBucket() {
        long d = getAgingDays();
        return d <= 3 ? "0-3 days" : d <= 7 ? "4-7 days" : d <= 15 ? "8-15 days" : "15+ days";
    }
    public String getAgingClass() {
        long d = getAgingDays();
        return d <= 3 ? "age-ok" : d <= 7 ? "age-warn" : d <= 15 ? "age-high" : "age-crit";
    }
    public boolean isOpen() { return status != TaskStatus.COMMIT_DONE; }
    public boolean isOverdue() { return isOpen() && dueDate != null && dueDate.isBefore(LocalDate.now()); }
    public boolean isCompletedLate() {
        return commitDoneAt != null && dueDate != null && commitDoneAt.toLocalDate().isAfter(dueDate);
    }
}
