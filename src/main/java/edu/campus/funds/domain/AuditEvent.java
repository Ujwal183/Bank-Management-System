package edu.campus.funds.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "audit_events", indexes = @Index(columnList = "createdAt"))
public class AuditEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne private AppUser actor;
    @Column(nullable = false, length = 60) private String action;
    @Column(nullable = false, length = 80) private String entityType;
    @Column(length = 80) private String entityId;
    @Column(nullable = false, length = 1000) private String details;
    @Column(nullable = false, updatable = false) private Instant createdAt = Instant.now();
    protected AuditEvent() {}
    public AuditEvent(AppUser actor, String action, String entityType, String entityId, String details) {
        this.actor = actor; this.action = action; this.entityType = entityType; this.entityId = entityId; this.details = details;
    }
    public Long getId() { return id; }
    public AppUser getActor() { return actor; }
    public String getAction() { return action; }
    public String getEntityType() { return entityType; }
    public String getEntityId() { return entityId; }
    public String getDetails() { return details; }
    public Instant getCreatedAt() { return createdAt; }
}
