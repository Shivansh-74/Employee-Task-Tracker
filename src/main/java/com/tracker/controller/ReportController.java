package com.tracker.controller;
import com.tracker.dto.EmployeeStat;
import com.tracker.entity.*;
import com.tracker.enums.*;
import com.tracker.repository.*;
import com.tracker.service.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/admin/reports")
public class ReportController {
    private final ProjectRepository projects; private final UserRepository users; private final TaskRepository tasks;
    private final StatsService stats; private final ReportService reports; private final ExportService export;

    public ReportController(ProjectRepository p, UserRepository u, TaskRepository t, StatsService s, ReportService r, ExportService e) {
        this.projects = p; this.users = u; this.tasks = t; this.stats = s; this.reports = r; this.export = e;
    }

    /** Report 1 - Productivity (all projects together, or filter one project). */
    @GetMapping("/productivity")
    public String productivity(@RequestParam(required = false) Long projectId, Model m) {
        List<Task> list = reports.filter(null, null, projectId, null, null, null);
        List<Project> allProjects = projects.findAllByOrderByNameAsc();
        List<Project> shownProjects = projectId == null ? allProjects
                : allProjects.stream().filter(p -> p.getId().equals(projectId)).toList();
        List<EmployeeStat> es = stats.employeeStats(list, users.findByRoleOrderByFullName(Role.EMPLOYEE));
        m.addAttribute("empStats", es);
        m.addAttribute("projectStats", stats.projectStats(shownProjects, list));
        m.addAttribute("kpi", stats.kpi(list));
        m.addAttribute("onTime", es.stream().mapToLong(EmployeeStat::onTime).sum());
        m.addAttribute("delayed", es.stream().mapToLong(EmployeeStat::delayed).sum());
        m.addAttribute("projects", allProjects);
        m.addAttribute("projectId", projectId);
        m.addAttribute("active", "productivity");
        return "reports/productivity";
    }

    /** Report 2 - Date-wise task report with aging. */
    @GetMapping("/datewise")
    public String datewise(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                           @RequestParam(required = false) Long projectId, @RequestParam(required = false) Long userId,
                           @RequestParam(required = false) TaskStatus status, Model m) {
        List<Task> list = reports.filter(from, to, projectId, userId, status, null);
        m.addAttribute("tasks", list);
        m.addAttribute("avgAging", list.isEmpty() ? 0 : Math.round(list.stream().mapToLong(Task::getAgingMinutes).average().orElse(0) / 144.0) / 10.0);
        m.addAttribute("overdueCount", list.stream().filter(Task::isOverdue).count());
        m.addAttribute("projects", projects.findAllByOrderByNameAsc());
        m.addAttribute("employees", users.findByRoleOrderByFullName(Role.EMPLOYEE));
        m.addAttribute("statuses", TaskStatus.values());
        m.addAttribute("from", from); m.addAttribute("to", to);
        m.addAttribute("projectId", projectId); m.addAttribute("userId", userId); m.addAttribute("status", status);
        m.addAttribute("active", "datewise");
        return "reports/datewise";
    }

    @GetMapping("/datewise/export")
    public ResponseEntity<byte[]> exportExcel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) Long projectId, @RequestParam(required = false) Long userId,
            @RequestParam(required = false) TaskStatus status) throws IOException {
        byte[] data = export.tasksToExcel(reports.filter(from, to, projectId, userId, status, null));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=task-report.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
    }
}
