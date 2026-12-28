package com.tracker.service;
import com.tracker.dto.*;
import com.tracker.entity.*;
import com.tracker.enums.*;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatsService {

    private static long count(Collection<Task> l, TaskStatus s) { return l.stream().filter(t -> t.getStatus() == s).count(); }

    public Kpi kpi(List<Task> all) {
        long done = count(all, TaskStatus.COMMIT_DONE), hold = count(all, TaskStatus.ON_HOLD);
        return new Kpi(all.size(), all.size() - done - hold, done, hold, all.stream().filter(Task::isOverdue).count());
    }

    public List<ProjectStat> projectStats(Collection<Project> ps, List<Task> all) {
        Map<Long, List<Task>> by = all.stream().collect(Collectors.groupingBy(t -> t.getProject().getId()));
        List<ProjectStat> out = new ArrayList<>();
        for (Project p : ps) {
            List<Task> l = by.getOrDefault(p.getId(), List.of());
            long done = count(l, TaskStatus.COMMIT_DONE), hold = count(l, TaskStatus.ON_HOLD);
            out.add(new ProjectStat(p.getId(), p.getName(), p.getCode(), l.size(),
                    count(l, TaskStatus.ASSIGNED), count(l, TaskStatus.IN_PROGRESS), count(l, TaskStatus.TASK_DONE),
                    count(l, TaskStatus.TESTING_DONE), done, hold, l.size() - done - hold,
                    l.isEmpty() ? 0 : Math.round(done * 100.0 / l.size())));
        }
        return out;
    }

    public List<EmployeeStat> employeeStats(List<Task> all, List<User> employees) {
        List<EmployeeStat> out = new ArrayList<>();
        for (User e : employees) {
            List<Task> mine = all.stream()
                    .filter(t -> t.getAssignedTo() != null && t.getAssignedTo().getId().equals(e.getId())).toList();
            List<Task> done = mine.stream().filter(t -> t.getStatus() == TaskStatus.COMMIT_DONE).toList();
            long hold = count(mine, TaskStatus.ON_HOLD);
            long onTime = done.stream().filter(t -> !t.isCompletedLate()).count();
            long delayed = (done.size() - onTime) + mine.stream().filter(Task::isOverdue).count();
            double avg = done.isEmpty() ? 0 : done.stream().mapToLong(Task::getAgingMinutes).average().orElse(0) / 1440.0;
            long pct = mine.isEmpty() ? 0 : Math.round(done.size() * 100.0 / mine.size());
            long otPct = done.isEmpty() ? 0 : Math.round(onTime * 100.0 / done.size());
            long score = mine.isEmpty() ? 0 : Math.round(pct * 0.6 + otPct * 0.4);
            out.add(new EmployeeStat(e.getId(), e.getFullName(), mine.size(), done.size(),
                    mine.size() - done.size() - hold, hold, pct, Math.round(avg * 10) / 10.0, onTime, delayed, score));
        }
        return out;
    }

    public Map<String, Long> statusCounts(List<Task> all) {
        Map<String, Long> m = new LinkedHashMap<>();
        for (TaskStatus s : TaskStatus.values()) m.put(s.getLabel(), count(all, s));
        return m;
    }

    public Map<String, Long> priorityCounts(List<Task> all) {
        Map<String, Long> m = new LinkedHashMap<>();
        for (Priority p : Priority.values()) m.put(p.getLabel(), all.stream().filter(t -> t.getPriority() == p).count());
        return m;
    }

    /** Aging buckets of all OPEN tasks. */
    public Map<String, Long> agingCounts(List<Task> all) {
        Map<String, Long> m = new LinkedHashMap<>();
        for (String b : List.of("0-3 days", "4-7 days", "8-15 days", "15+ days")) m.put(b, 0L);
        all.stream().filter(Task::isOpen).forEach(t -> m.merge(t.getAgingBucket(), 1L, Long::sum));
        return m;
    }
}
