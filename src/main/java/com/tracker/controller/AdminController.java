package com.tracker.controller;
import com.tracker.entity.*;
import com.tracker.enums.*;
import com.tracker.repository.*;
import com.tracker.service.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;
import java.util.*;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final ProjectRepository projects; private final UserRepository users; private final TaskRepository tasks;
    private final StatsService stats; private final ReportService reports; private final ProjectService projectService;
    private final PasswordEncoder encoder;

    public AdminController(ProjectRepository p, UserRepository u, TaskRepository t, StatsService s,
                           ReportService r, ProjectService ps, PasswordEncoder e) {
        this.projects = p; this.users = u; this.tasks = t; this.stats = s; this.reports = r; this.projectService = ps; this.encoder = e;
    }

    // ---------- Dashboard ----------
    @GetMapping("/dashboard")
    public String dashboard(Model m) {
        List<Task> all = tasks.findAllFull();
        m.addAttribute("kpi", stats.kpi(all));
        m.addAttribute("projectStats", stats.projectStats(projects.findAllByOrderByNameAsc(), all));
        m.addAttribute("workload", stats.employeeStats(all, users.findByRoleOrderByFullName(Role.EMPLOYEE)));
        m.addAttribute("priorityCounts", stats.priorityCounts(all));
        m.addAttribute("agingCounts", stats.agingCounts(all));
        m.addAttribute("recent", all.stream().limit(8).toList());
        m.addAttribute("active", "dashboard");
        return "admin/dashboard";
    }

    // ---------- Projects ----------
    @GetMapping("/projects")
    public String projectList(Model m) {
        m.addAttribute("projectStats", stats.projectStats(projects.findAllByOrderByNameAsc(), tasks.findAllFull()));
        m.addAttribute("active", "projects");
        return "admin/projects";
    }

    @PostMapping("/projects")
    public String createProject(@RequestParam String name, @RequestParam String code,
                                @RequestParam(required = false) String description, RedirectAttributes ra) {
        try { projectService.create(name, code, description); ra.addFlashAttribute("success", "Project created"); }
        catch (IllegalArgumentException ex) { ra.addFlashAttribute("error", ex.getMessage()); }
        return "redirect:/admin/projects";
    }

    @GetMapping("/projects/{id}")
    public String projectDetail(@PathVariable Long id, Model m) {
        Project p = projects.findById(id).orElseThrow();
        List<Task> pt = tasks.findByProject(id);
        List<User> members = new ArrayList<>(p.getMembers());
        members.sort(Comparator.comparing(User::getFullName));
        List<User> others = users.findByRoleOrderByFullName(Role.EMPLOYEE).stream()
                .filter(u -> !p.hasMember(u.getId())).toList();
        m.addAttribute("project", p);
        m.addAttribute("pstat", stats.projectStats(List.of(p), pt).get(0));
        m.addAttribute("tasks", pt);
        m.addAttribute("members", members);
        m.addAttribute("others", others);
        m.addAttribute("empStats", stats.employeeStats(pt, members));
        m.addAttribute("priorityCounts", stats.priorityCounts(pt));
        m.addAttribute("agingCounts", stats.agingCounts(pt));
        m.addAttribute("active", "projects");
        return "admin/project-detail";
    }

    @PostMapping("/projects/{id}/members")
    public String addMember(@PathVariable Long id, @RequestParam Long userId, RedirectAttributes ra) {
        projectService.addMember(id, userId);
        ra.addFlashAttribute("success", "Member added");
        return "redirect:/admin/projects/" + id;
    }

    @PostMapping("/projects/{id}/members/{uid}/remove")
    public String removeMember(@PathVariable Long id, @PathVariable Long uid, RedirectAttributes ra) {
        projectService.removeMember(id, uid);
        ra.addFlashAttribute("success", "Member removed");
        return "redirect:/admin/projects/" + id;
    }

    // ---------- Users ----------
    @GetMapping("/users")
    public String userList(Model m) {
        m.addAttribute("userList", users.findAllByOrderByFullName());
        m.addAttribute("active", "users");
        return "admin/users";
    }

    @PostMapping("/users")
    public String createUser(@RequestParam String username, @RequestParam String password, @RequestParam String fullName,
                             @RequestParam(required = false) String email, @RequestParam Role role, RedirectAttributes ra) {
        String un = username.trim();
        if (un.isEmpty() || fullName.isBlank()) ra.addFlashAttribute("error", "Username and full name are required");
        else if (password.length() < 6) ra.addFlashAttribute("error", "Password must be at least 6 characters");
        else if (users.existsByUsername(un)) ra.addFlashAttribute("error", "Username already exists");
        else {
            User u = new User();
            u.setUsername(un); u.setPassword(encoder.encode(password)); u.setFullName(fullName.trim());
            u.setEmail(email); u.setRole(role);
            users.save(u);
            ra.addFlashAttribute("success", "User created");
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        User u = users.findById(id).orElseThrow();
        if (u.getUsername().equals(principal.getName())) { ra.addFlashAttribute("error", "You cannot deactivate yourself"); }
        else { u.setActive(!u.isActive()); users.save(u); ra.addFlashAttribute("success", "User updated"); }
        return "redirect:/admin/users";
    }

    // ---------- All tasks ----------
    @GetMapping("/tasks")
    public String taskList(@RequestParam(required = false) Long projectId, @RequestParam(required = false) Long userId,
                           @RequestParam(required = false) TaskStatus status, @RequestParam(required = false) Priority priority,
                           Model m) {
        m.addAttribute("tasks", reports.filter(null, null, projectId, userId, status, priority));
        m.addAttribute("projects", projects.findAllByOrderByNameAsc());
        m.addAttribute("employees", users.findByRoleOrderByFullName(Role.EMPLOYEE));
        m.addAttribute("statuses", TaskStatus.values());
        m.addAttribute("priorities", Priority.values());
        m.addAttribute("projectId", projectId); m.addAttribute("userId", userId);
        m.addAttribute("status", status); m.addAttribute("priority", priority);
        m.addAttribute("active", "tasks");
        return "admin/tasks";
    }
}
