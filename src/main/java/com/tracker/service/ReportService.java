package com.tracker.service;
import com.tracker.entity.Task;
import com.tracker.enums.Priority;
import com.tracker.enums.TaskStatus;
import com.tracker.repository.TaskRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReportService {
    private final TaskRepository tasks;
    public ReportService(TaskRepository tasks) { this.tasks = tasks; }

    public List<Task> filter(LocalDate from, LocalDate to, Long projectId, Long userId, TaskStatus status, Priority priority) {
        return tasks.findAllFull().stream()
                .filter(t -> projectId == null || t.getProject().getId().equals(projectId))
                .filter(t -> userId == null || (t.getAssignedTo() != null && t.getAssignedTo().getId().equals(userId)))
                .filter(t -> status == null || t.getStatus() == status)
                .filter(t -> priority == null || t.getPriority() == priority)
                .filter(t -> from == null || !t.getAssignedAt().toLocalDate().isBefore(from))
                .filter(t -> to == null || !t.getAssignedAt().toLocalDate().isAfter(to))
                .toList();
    }
}
