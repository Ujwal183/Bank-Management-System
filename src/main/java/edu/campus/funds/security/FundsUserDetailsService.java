package edu.campus.funds.security;

import edu.campus.funds.repo.AppUserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class FundsUserDetailsService implements UserDetailsService {
    private final AppUserRepository users;
    public FundsUserDetailsService(AppUserRepository users) { this.users = users; }
    @Override public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var user = users.findByUsername(username).filter(u -> u.isActive())
            .orElseThrow(() -> new UsernameNotFoundException("Account not found"));
        return User.withUsername(user.getUsername()).password(user.getPasswordHash())
            .roles(user.getRole().name()).build();
    }
}
