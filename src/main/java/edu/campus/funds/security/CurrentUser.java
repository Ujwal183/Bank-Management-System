package edu.campus.funds.security;

import edu.campus.funds.domain.AppUser;
import edu.campus.funds.repo.AppUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {
    private final AppUserRepository users;
    public CurrentUser(AppUserRepository users) { this.users = users; }
    public AppUser get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName()))
            throw new IllegalStateException("Sign in is required.");
        return users.findByUsername(auth.getName()).orElseThrow(() -> new IllegalStateException("User account is unavailable."));
    }
}
