package edu.campus.funds.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "category_budgets", uniqueConstraints = @UniqueConstraint(columnNames = {"classroom_id", "name"}))
public class CategoryBudget {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) private Classroom classroom;
    @Column(nullable = false, length = 60) private String name;
    @Column(nullable = false, precision = 13, scale = 2) private BigDecimal limitAmount;
    protected CategoryBudget() {}
    public CategoryBudget(Classroom classroom, String name, BigDecimal limitAmount) {
        this.classroom = classroom; this.name = name; this.limitAmount = limitAmount;
    }
    public Long getId() { return id; }
    public Classroom getClassroom() { return classroom; }
    public String getName() { return name; }
    public BigDecimal getLimitAmount() { return limitAmount; }
}
