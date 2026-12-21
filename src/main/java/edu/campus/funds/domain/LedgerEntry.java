package edu.campus.funds.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "ledger_entries", indexes = @Index(columnList = "classroom_id, created_at"),
       uniqueConstraints = @UniqueConstraint(columnNames = "expense_id"))
public class LedgerEntry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) private Classroom classroom;
    @Column(nullable = false, length = 30) @Enumerated(EnumType.STRING) private LedgerType type;
    @Column(nullable = false, precision = 13, scale = 2) private BigDecimal amount;
    @Column(nullable = false, length = 500) private String description;
    @ManyToOne(optional = false) private AppUser recordedBy;
    @ManyToOne private Expense expense;
    @Column(nullable = false, updatable = false) private Instant createdAt = Instant.now();
    protected LedgerEntry() {}
    public LedgerEntry(Classroom classroom, LedgerType type, BigDecimal amount, String description, AppUser recordedBy, Expense expense) {
        this.classroom = classroom; this.type = type; this.amount = amount;
        this.description = description; this.recordedBy = recordedBy; this.expense = expense;
    }
    public Long getId() { return id; }
    public Classroom getClassroom() { return classroom; }
    public LedgerType getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }
    public AppUser getRecordedBy() { return recordedBy; }
    public Expense getExpense() { return expense; }
    public Instant getCreatedAt() { return createdAt; }
}
