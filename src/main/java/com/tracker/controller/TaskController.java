package com.tracker.controller;
import com.tracker.entity.*;
import com.tracker.enums.*;
import com.tracker.repository.*;
import com.tracker.service.TaskService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.net.URI;
import java.time.LocalDate;
import java.util.*;

/** Task screens shared by Admin and Employee (create, status actions, detail). */
@Controller
public class TaskController {
    private final TaskService taskService; private final TaskRepository tasks; private final TaskHistoryRepository history;
    private final ProjectRepository projects; private final UserRepository users;

    public TaskController(TaskService s, TaskRepository t, TaskHistoryRepository h, ProjectRepository p, UserRepository u) {
        this.taskService = s; this.tasks = t; this.history = h; this.projects = p; this.users = u;
    }

    private User current(Authentication a) { return users.findByUsername(a.getName()).orElseThrow(); }

    @GetMapping("/tasks/new")
    public String form(@RequestParam(required = false) Long projectId, Authentication auth, Model m) {
        User me = current(auth);
        boolean admin = me.getRole() == Role.ADMIN;
        List<Project> ps = admin ? projects.findAllByOrderByNameAsc() : projects.findByMember(me.getId());
        Map<Long, List<Map<String, Object>>> members = new LinkedHashMap<>();
        for (Project p : ps) {
            List<Map<String, Object>> l = new ArrayList<>();
            for (User u : p.getMembers()) {
                if (admin || u.getId().equals(me.getId())) l.add(Map.of("id", u.getId(), "name", u.getFullName()));
            }
            members.put(p.getId(), l);
        }
        m.addAttribute("projects", ps);
        m.addAttribute("membersJson", members);
        m.addAttribute("admin", admin);
        m.addAttribute("preProject", projectId);
        m.addAttribute("priorities", Priority.values());
        m.addAttribute("active", "newtask");
        return "task-form";
    }

    @PostMapping("/tasks")
    public String create(@RequestParam String title, @RequestParam(required = false) String description,
                         @RequestParam Long projectId, @RequestParam(required = false) Long assignedToId,
                         @RequestParam Priority priority,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
                         Authentication auth, RedirectAttributes ra) {
        User me = current(auth);
        boolean admin = me.getRole() == Role.ADMIN;
        try {
            taskService.create(title, description, projectId, assignedToId, priority, dueDate, me);
            ra.addFlashAttribute("success", admin ? "Task assigned successfully" : "Task added");
            return admin ? "redirect:/admin/tasks" : "redirect:/employee/dashboard";
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/tasks/new";
        }
    }

    @PostMapping("/tasks/{id}/action")
    public String action(@PathVariable Long id, @RequestParam TaskAction action,
                         @RequestParam(required = false) String remark,
                         Authentication auth, HttpServletRequest req, RedirectAttributes ra) {
        try {
            Task t = taskService.apply(id, action, remark, current(auth));
            ra.addFlashAttribute("success", "Task moved to: " + t.getStatus().getLabel());
        } catch (IllegalStateException | IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:" + backPath(req, auth);
    }

    @GetMapping("/tasks/{id}")
    public String detail(@PathVariable Long id, Authentication auth, Model m) {
        Task t = tasks.findById(id).orElseThrow();
        if (!taskService.canAccess(t, current(auth))) throw new AccessDeniedException("Not your task");
        m.addAttribute("task", t);
        m.addAttribute("history", history.findByTaskIdOrderByChangedAtDesc(id));
        m.addAttribute("active", "tasks");
        return "task-detail";
    }

    /** Go back to the page the user came from (same site only). */
    private String backPath(HttpServletRequest req, Authentication auth) {
        String ref = req.getHeader("Referer");
        if (ref != null) {
            try {
                URI u = URI.create(ref);
                if (u.getPath() != null && u.getPath().startsWith("/") && req.getServerName().equals(u.getHost()))
                    return u.getPath() + (u.getQuery() != null ? "?" + u.getQuery() : "");
            } catch (IllegalArgumentException ignored) { }
        }
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return admin ? "/admin/tasks" : "/employee/dashboard";
    }
}
