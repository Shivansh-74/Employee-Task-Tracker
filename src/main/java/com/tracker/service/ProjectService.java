package com.tracker.service;
import com.tracker.entity.Project;
import com.tracker.entity.User;
import com.tracker.repository.ProjectRepository;
import com.tracker.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @Transactional
public class ProjectService {
    private final ProjectRepository projects; private final UserRepository users;
    public ProjectService(ProjectRepository p, UserRepository u) { this.projects = p; this.users = u; }

    public Project create(String name, String code, String description) {
        if (name == null || name.isBlank() || code == null || code.isBlank())
            throw new IllegalArgumentException("Project name and code are required");
        String c = code.trim().toUpperCase();
        if (projects.existsByCode(c)) throw new IllegalArgumentException("Project code already exists");
        Project p = new Project();
        p.setName(name.trim()); p.setCode(c); p.setDescription(description);
        return projects.save(p);
    }

    public void addMember(Long projectId, Long userId) {
        Project p = projects.findById(projectId).orElseThrow();
        User u = users.findById(userId).orElseThrow();
        p.getMembers().add(u);
    }

    public void removeMember(Long projectId, Long userId) {
        Project p = projects.findById(projectId).orElseThrow();
        p.getMembers().removeIf(u -> u.getId().equals(userId));
    }
}
