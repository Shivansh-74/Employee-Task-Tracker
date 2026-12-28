package com.tracker.entity;
import com.tracker.enums.Role;
import jakarta.persistence.*;

@Entity @Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 60) private String username;
    @Column(nullable = false) private String password;
    @Column(nullable = false, length = 100) private String fullName;
    private String email;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private Role role = Role.EMPLOYEE;
    private boolean active = true;

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; } public void setUsername(String v) { this.username = v; }
    public String getPassword() { return password; } public void setPassword(String v) { this.password = v; }
    public String getFullName() { return fullName; } public void setFullName(String v) { this.fullName = v; }
    public String getEmail() { return email; } public void setEmail(String v) { this.email = v; }
    public Role getRole() { return role; } public void setRole(Role v) { this.role = v; }
    public boolean isActive() { return active; } public void setActive(boolean v) { this.active = v; }

    public String getInitials() {
        String[] p = fullName.trim().split("\\s+");
        String s = p[0].substring(0, 1) + (p.length > 1 ? p[1].substring(0, 1) : "");
        return s.toUpperCase();
    }
}
