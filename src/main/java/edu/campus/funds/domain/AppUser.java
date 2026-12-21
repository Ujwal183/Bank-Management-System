package edu.campus.funds.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "app_users")
public class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 60) private String username;
    @Column(nullable = false, length = 255) private String passwordHash;
    @Column(nullable = false, length = 120) private String fullName;
    @Column(nullable = false, length = 30) @Enumerated(EnumType.STRING) private Role role;
    @ManyToOne @JoinColumn(name = "classroom_id") private Classroom classroom;
    @Column(nullable = false) private boolean active = true;
    @Column(nullable = false, updatable = false) private Instant createdAt = Instant.now();
    protected AppUser() {}
    public AppUser(String username, String passwordHash, String fullName, Role role, Classroom classroom) {
        this.username = username; this.passwordHash = passwordHash; this.fullName = fullName;
        this.role = role; this.classroom = classroom;
    }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public Role getRole() { return role; }
    public Classroom getClassroom() { return classroom; }
    public boolean isActive() { return active; }
}
