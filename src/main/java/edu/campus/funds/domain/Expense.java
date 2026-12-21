package edu.campus.funds.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "expenses")
public class Expense {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) private Classroom classroom;
    @ManyToOne(optional = false) private CategoryBudget category;
    @Column(nullable = false, precision = 13, scale = 2) private BigDecimal amount;
    @Column(nullable = false, length = 500) private String reason;
    @Column(length = 255) private String receiptPath;
    @Column(nullable = false, length = 20) @Enumerated(EnumType.STRING) private ExpenseStatus status = ExpenseStatus.PENDING;
    @ManyToOne(optional = false) @JoinColumn(name = "submitted_by_id") private AppUser submittedBy;
    @ManyToOne @JoinColumn(name = "reviewed_by_id") private AppUser reviewedBy;
    @Column(length = 500) private String reviewNote;
    @Column(nullable = false, updatable = false) private Instant createdAt = Instant.now();
    private Instant reviewedAt;
    protected Expense() {}
    public Expense(Classroom classroom, CategoryBudget category, BigDecimal amount, String reason, String receiptPath, AppUser submittedBy) {
        this.classroom = classroom; this.category = category; this.amount = amount;
        this.reason = reason; this.receiptPath = receiptPath; this.submittedBy = submittedBy;
    }
    public void review(ExpenseStatus decision, AppUser reviewer, String note) {
        if (status != ExpenseStatus.PENDING) throw new IllegalStateException("This request has already been reviewed.");
        if (decision == ExpenseStatus.PENDING) throw new IllegalArgumentException("Choose approve or reject.");
        status = decision; reviewedBy = reviewer; reviewNote = note; reviewedAt = Instant.now();
    }
    public Long getId() { return id; }
    public Classroom getClassroom() { return classroom; }
    public CategoryBudget getCategory() { return category; }
    public BigDecimal getAmount() { return amount; }
    public String getReason() { return reason; }
    public String getReceiptPath() { return receiptPath; }
    public ExpenseStatus getStatus() { return status; }
    public AppUser getSubmittedBy() { return submittedBy; }
    public AppUser getReviewedBy() { return reviewedBy; }
    public String getReviewNote() { return reviewNote; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getReviewedAt() { return reviewedAt; }
}
