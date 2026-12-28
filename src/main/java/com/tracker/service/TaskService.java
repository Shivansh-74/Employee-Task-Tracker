package com.tracker.service;
import com.tracker.entity.*;
import com.tracker.enums.*;
import com.tracker.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service @Transactional
public class TaskService {
    private final TaskRepository tasks; private final TaskHistoryRepository history;
    private final ProjectRepository projects; private final UserRepository users;

    public TaskService(TaskRepository t, TaskHistoryRepository h, ProjectRepository p, UserRepository u) {
        this.tasks = t; this.history = h; this.projects = p; this.users = u;
    }

    /** Admin assigns to any project member; an employee can only add to himself in his own projects. */
    public Task create(String title, String desc, Long projectId, Long assigneeId, Priority priority,
                       LocalDate due, User creator) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Task title is required");
        if (projectId == null) throw new IllegalArgumentException("Please select a project");
        Project project = projects.findById(projectId).orElseThrow(() -> new IllegalArgumentException("Project not found"));
        boolean admin = creator.getRole() == Role.ADMIN;
        User assignee;
        if (admin) {
            if (assigneeId == null) throw new IllegalArgumentException("Please select an employee");
            assignee = users.findById(assigneeId).orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        } else assignee = creator;
        if (!project.hasMember(assignee.getId()))
            throw new IllegalArgumentException(assignee.getFullName() + " is not a member of " + project.getName());

        Task t = new Task();
        t.setTitle(title.trim()); t.setDescription(desc); t.setProject(project); t.setAssignedTo(assignee);
        t.setCreatedBy(creator); t.setPriority(priority == null ? Priority.MEDIUM : priority);
        t.setDueDate(due); t.setSelfCreated(!admin); t.setAssignedAt(LocalDateTime.now());
        tasks.save(t);
        log(t, null, TaskStatus.ASSIGNED, creator, admin ? "Assigned by admin" : "Added by employee");
        return t;
    }

    public Task apply(Long taskId, TaskAction action, String remark, User actor) {
        Task t = tasks.findById(taskId).orElseThrow(() -> new IllegalArgumentException("Task not found"));
        if (!canAccess(t, actor)) throw new AccessDeniedException("Not your task");
        TaskStatus old = t.getStatus();
        LocalDateTime now = LocalDateTime.now();
        switch (action) {
            case START -> {
                require(old == TaskStatus.ASSIGNED, "Only an assigned task can be started");
                t.setStatus(TaskStatus.IN_PROGRESS); t.setStartedAt(now);
            }
            case TASK_DONE -> {
                require(old == TaskStatus.ASSIGNED || old == TaskStatus.IN_PROGRESS, "Task cannot be marked done from " + old.getLabel());
                if (t.getStartedAt() == null) t.setStartedAt(now);
                t.setStatus(TaskStatus.TASK_DONE); t.setTaskDoneAt(now);
            }
            case TESTING_DONE -> {
                require(old == TaskStatus.TASK_DONE, "Mark Task Done before Testing Done");
                t.setStatus(TaskStatus.TESTING_DONE); t.setTestingDoneAt(now);
            }
            case COMMIT_DONE -> {
                require(old == TaskStatus.TESTING_DONE, "Mark Testing Done before Commit Done");
                t.setStatus(TaskStatus.COMMIT_DONE); t.setCommitDoneAt(now);
            }
            case HOLD -> {
                require(old != TaskStatus.ON_HOLD && old != TaskStatus.COMMIT_DONE, "This task cannot be put on hold");
                require(remark != null && !remark.isBlank(), "Hold reason is required");
                t.setStatusBeforeHold(old); t.setStatus(TaskStatus.ON_HOLD);
                t.setHoldSince(now); t.setHoldReason(remark.trim());
            }
            case RESUME -> {
                require(old == TaskStatus.ON_HOLD, "Task is not on hold");
                if (t.getHoldSince() != null)
                    t.setTotalHoldMinutes(t.getTotalHoldMinutes() + Duration.between(t.getHoldSince(), now).toMinutes());
                t.setStatus(t.getStatusBeforeHold() == null ? TaskStatus.ASSIGNED : t.getStatusBeforeHold());
                t.setHoldSince(null); t.setHoldReason(null); t.setStatusBeforeHold(null);
            }
        }
        log(t, old, t.getStatus(), actor, remark);
        return t;
    }

    public boolean canAccess(Task t, User u) {
        return u.getRole() == Role.ADMIN || (t.getAssignedTo() != null && t.getAssignedTo().getId().equals(u.getId()));
    }

    private void require(boolean ok, String msg) { if (!ok) throw new IllegalStateException(msg); }

    private void log(Task t, TaskStatus oldS, TaskStatus newS, User by, String remark) {
        TaskHistory h = new TaskHistory();
        h.setTask(t); h.setOldStatus(oldS); h.setNewStatus(newS); h.setChangedBy(by); h.setRemark(remark);
        history.save(h);
    }
}
