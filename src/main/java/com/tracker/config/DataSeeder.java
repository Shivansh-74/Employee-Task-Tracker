package com.tracker.config;

import com.tracker.entity.User;
import com.tracker.enums.Role;
import com.tracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {
    private static final List<String> INITIAL_USERS = List.of(
            "Vijay", "Ashwin", "Aparna", "Prerna",
            "Shivansh", "Manish", "Bhavesh", "Bhavika");

    private final UserRepository users;
    private final PasswordEncoder encoder;

    @Value("${app.initial-user-password:emp123}")
    private String initialPassword;

    public DataSeeder(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (users.count() > 0) return;

        for (String name : INITIAL_USERS) {
            User user = new User();
            user.setUsername(name);
            user.setPassword(encoder.encode(initialPassword));
            user.setFullName(name);
            user.setRole(Role.EMPLOYEE);
            users.save(user);
        }
    }
}
