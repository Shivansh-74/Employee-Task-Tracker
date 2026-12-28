package com.tracker.config;
import com.tracker.entity.User;
import com.tracker.repository.UserRepository;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import java.security.Principal;

@ControllerAdvice
public class GlobalAdvice {
    private final UserRepository users;
    public GlobalAdvice(UserRepository users) { this.users = users; }

    @ModelAttribute("me")
    public User me(Principal principal) {
        return principal == null ? null : users.findByUsername(principal.getName()).orElse(null);
    }
}
