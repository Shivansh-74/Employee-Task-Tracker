package com.tracker.entity;
import com.tracker.enums.TaskStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name = "task_history")
public class TaskHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "task_id") private Task task;
    @Enumerated(EnumType.STRING) @Column(length = 20) private TaskStatus oldStatus;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private TaskStatus newStatus;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "changed_by") private User changedBy;
    @Column(length = 500) private String remark;
    private LocalDateTime changedAt = LocalDateTime.now();

    public Long getId() { return id; }
    public Task getTask() { return task; } public void setTask(Task v) { this.task = v; }
    public TaskStatus getOldStatus() { return oldStatus; } public void setOldStatus(TaskStatus v) { this.oldStatus = v; }
    public TaskStatus getNewStatus() { return newStatus; } public void setNewStatus(TaskStatus v) { this.newStatus = v; }
    public User getChangedBy() { return changedBy; } public void setChangedBy(User v) { this.changedBy = v; }
    public String getRemark() { return remark; } public void setRemark(String v) { this.remark = v; }
    public LocalDateTime getChangedAt() { return changedAt; } public void setChangedAt(LocalDateTime v) { this.changedAt = v; }
}
