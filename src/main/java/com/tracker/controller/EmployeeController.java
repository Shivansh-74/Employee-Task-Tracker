package com.tracker.controller;
import com.tracker.entity.*;
import com.tracker.repository.*;
import com.tracker.service.StatsService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@Controller
public class EmployeeController {
    private final UserRepository users; private final TaskRepository tasks;
    private final ProjectRepository projects; private final StatsService stats;

    public EmployeeController(UserRepository u, TaskRepository t, ProjectRepository p, StatsService s) {
        this.users = u; this.tasks = t; this.projects = p; this.stats = s;
    }

    @GetMapping("/employee/dashboard")
    public String dashboard(@RequestParam(required = false) Long projectId, Authentication auth, Model m) {
        User me = users.findByUsername(auth.getName()).orElseThrow();
        List<Task> mine = tasks.findByUser(me.getId());
        List<Project> myProjects = projects.findByMember(me.getId());

        List<Task> shown = mine.stream()
                .filter(t -> projectId == null || t.getProject().getId().equals(projectId))
                .sorted(Comparator.comparing((Task t) -> !t.isOpen())
                        .thenComparingInt(t -> t.getPriority().getRank())
                        .thenComparing(t -> t.getDueDate() == null ? java.time.LocalDate.MAX : t.getDueDate()))
                .toList();

        m.addAttribute("kpi", stats.kpi(mine));
        m.addAttribute("projectStats", stats.projectStats(myProjects, mine));
        m.addAttribute("statusCounts", stats.statusCounts(mine));
        m.addAttribute("priorityCounts", stats.priorityCounts(mine.stream().filter(Task::isOpen).toList()));
        m.addAttribute("agingCounts", stats.agingCounts(mine));
        m.addAttribute("tasks", shown);
        m.addAttribute("myProjects", myProjects);
        m.addAttribute("selectedProject", projectId);
        m.addAttribute("active", "dashboard");
        return "employee/dashboard";
    }
}
