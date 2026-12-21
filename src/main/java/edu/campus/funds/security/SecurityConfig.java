package edu.campus.funds.security;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(a -> a
            .requestMatchers("/login", "/css/**", "/health").permitAll()
            .requestMatchers("/admin/**").hasRole("ADMIN")
            .requestMatchers("/expenses/new", "/expenses").hasAnyRole("CLASS_REP", "ADMIN")
            .requestMatchers("/contributions", "/budgets/categories").hasAnyRole("CLASS_REP", "ADVISOR", "ADMIN")
            .requestMatchers("/expenses/*/review").hasAnyRole("CLASS_REP", "ADVISOR", "ADMIN")
            .anyRequest().authenticated())
            .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
            .logout(l -> l.logoutSuccessUrl("/login?logout"))
            .build();
    }
}
