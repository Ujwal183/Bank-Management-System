package edu.campus.funds.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "classrooms")
public class Classroom {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120) private String name;
    @Column(nullable = false, unique = true, length = 30) private String code;
    @Column(nullable = false, precision = 13, scale = 2) private BigDecimal startingBudget = BigDecimal.ZERO;
    @Column(nullable = false, updatable = false) private Instant createdAt = Instant.now();

    protected Classroom() {}
    public Classroom(String name, String code, BigDecimal startingBudget) {
        this.name = name; this.code = code; this.startingBudget = startingBudget;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCode() { return code; }
    public BigDecimal getStartingBudget() { return startingBudget; }
    public Instant getCreatedAt() { return createdAt; }
}
