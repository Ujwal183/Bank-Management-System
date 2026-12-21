package edu.campus.funds.service;

import edu.campus.funds.domain.*;
import edu.campus.funds.repo.*;
import edu.campus.funds.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.*;
import java.time.*;
import java.util.*;

@Service
public class FundService {
    private final ClassroomRepository classrooms;
    private final AppUserRepository users;
    private final CategoryBudgetRepository categories;
    private final ExpenseRepository expenses;
    private final LedgerRepository ledger;
    private final AuditEventRepository audit;
    private final CurrentUser current;
    public FundService(ClassroomRepository classrooms, AppUserRepository users, CategoryBudgetRepository categories,
                       ExpenseRepository expenses, LedgerRepository ledger, AuditEventRepository audit, CurrentUser current) {
        this.classrooms=classrooms; this.users=users; this.categories=categories; this.expenses=expenses;
        this.ledger=ledger; this.audit=audit; this.current=current;
    }
    public record CategoryView(CategoryBudget category, BigDecimal spent, BigDecimal remaining) {}
    public record Dashboard(BigDecimal balance, BigDecimal monthSpend, List<CategoryView> categories,
                            List<Expense> expenses, List<LedgerEntry> entries, List<Expense> pending, List<AuditEvent> audit) {}

    public Dashboard dashboard() {
        AppUser actor=current.get(); Classroom room=requireRoom(actor);
        var categoryViews=categories.findByClassroomIdOrderByName(room.getId()).stream().map(c -> {
            BigDecimal spent=ledger.spentInCategory(room.getId(),LedgerType.APPROVED_EXPENSE,c.getId());
            return new CategoryView(c,spent,c.getLimitAmount().subtract(spent));
        }).toList();
        Instant now=Instant.now(); YearMonth month=YearMonth.now(ZoneId.systemDefault());
        Instant from=month.atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant until=month.plusMonths(1).atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant();
        return new Dashboard(ledger.balance(room.getId()),ledger.expensesInPeriod(room.getId(),LedgerType.APPROVED_EXPENSE,from,until),
            categoryViews, expenses.findByClassroomIdOrderByCreatedAtDesc(room.getId()),
            ledger.findByClassroomIdOrderByCreatedAtDesc(room.getId()),
            expenses.findByClassroomIdAndStatusOrderByCreatedAtAsc(room.getId(),ExpenseStatus.PENDING),
            actor.getRole()==Role.ADMIN ? audit.findTop100ByOrderByCreatedAtDesc() : List.of());
    }
    public List<CategoryBudget> categoriesForCurrentClass() {
        return categories.findByClassroomIdOrderByName(requireRoom(current.get()).getId());
    }
    public List<AppUser> usersForCurrentClass() {
        return users.findByClassroomIdOrderByFullName(requireRoom(current.get()).getId());
    }
    public List<Classroom> allClassrooms() { return classrooms.findAll(); }

    @Transactional
    public Expense submitExpense(Long categoryId, BigDecimal amount, String reason, String receiptPath) {
        AppUser actor=current.get(); requireRole(actor,Role.CLASS_REP,Role.ADMIN);
        Classroom room=requireRoom(actor);
        validateAmount(amount);
        String cleaned=requireText(reason,"Reason",500);
        CategoryBudget category=categories.findByIdAndClassroomId(categoryId,room.getId())
            .orElseThrow(() -> new IllegalArgumentException("Choose a budget category belonging to your class."));
        Expense saved=expenses.save(new Expense(room,category,amount,cleaned,receiptPath,actor));
        record(actor,"EXPENSE_SUBMITTED","Expense",saved.getId().toString(),amount+" "+category.getName());
        return saved;
    }
    @Transactional
    public void review(Long expenseId, ExpenseStatus decision, String note) {
        AppUser reviewer=current.get(); requireRole(reviewer,Role.CLASS_REP,Role.ADVISOR,Role.ADMIN);
        Classroom room=requireRoom(reviewer);
        Expense expense=expenses.lockByIdAndClassroom(expenseId,room.getId())
            .orElseThrow(() -> new IllegalArgumentException("Expense request not found for your class."));
        // Serialize balance/category checks across different requests in the same class.
        classrooms.lockById(room.getId()).orElseThrow(() -> new IllegalArgumentException("Class fund no longer exists."));
        if (expense.getSubmittedBy().getId().equals(reviewer.getId()))
            throw new IllegalArgumentException("You cannot approve or reject your own request.");
        if (decision==ExpenseStatus.APPROVED) {
            BigDecimal balance=ledger.balance(room.getId());
            BigDecimal spent=ledger.spentInCategory(room.getId(),LedgerType.APPROVED_EXPENSE,expense.getCategory().getId());
            if (balance.compareTo(expense.getAmount())<0) throw new IllegalArgumentException("Approval would make the class fund negative.");
            if (spent.add(expense.getAmount()).compareTo(expense.getCategory().getLimitAmount())>0)
                throw new IllegalArgumentException("Approval would exceed this category's budget.");
        }
        expense.review(decision,reviewer,optionalText(note,500));
        if (decision==ExpenseStatus.APPROVED) {
            ledger.save(new LedgerEntry(room,LedgerType.APPROVED_EXPENSE,expense.getAmount().negate(),
                "Approved expense #"+expense.getId()+": "+expense.getReason(),reviewer,expense));
        }
        record(reviewer,"EXPENSE_"+decision.name(),"Expense",expense.getId().toString(),
            "submittedBy="+expense.getSubmittedBy().getUsername()+"; amount="+expense.getAmount()+"; note="+optionalText(note,500));
    }
    @Transactional
    public void recordContribution(BigDecimal amount,String source,String note) {
        AppUser actor=current.get(); requireRole(actor,Role.CLASS_REP,Role.ADVISOR,Role.ADMIN);
        validateAmount(amount); Classroom room=requireRoom(actor);
        String description="Contribution from "+requireText(source,"Contributor/source",120)
            +(optionalText(note,300).isBlank()?"":" — "+optionalText(note,300));
        ledger.save(new LedgerEntry(room,LedgerType.CONTRIBUTION,amount,description,actor,null));
        record(actor,"CONTRIBUTION_RECORDED","LedgerEntry","",description+"; amount="+amount);
    }
    @Transactional
    public CategoryBudget addCategory(String name,BigDecimal limit) {
        AppUser actor=current.get(); requireRole(actor,Role.CLASS_REP,Role.ADVISOR,Role.ADMIN);
        Classroom room=requireRoom(actor); String clean=requireText(name,"Category",60); validateAmount(limit);
        if(categories.existsByClassroomIdAndNameIgnoreCase(room.getId(),clean)) throw new IllegalArgumentException("That category already exists.");
        CategoryBudget saved=categories.save(new CategoryBudget(room,clean,limit));
        record(actor,"BUDGET_CATEGORY_CREATED","CategoryBudget",saved.getId().toString(),clean+" limit="+limit);
        return saved;
    }
    private void record(AppUser actor,String action,String type,String id,String details) {
        audit.save(new AuditEvent(actor,action,type,id,details));
    }
    private static Classroom requireRoom(AppUser actor) {
        if(actor.getRole()==Role.ADMIN && actor.getClassroom()==null)
            throw new IllegalArgumentException("The admin account must be assigned to a demo class before using class-specific actions.");
        if(actor.getClassroom()==null) throw new IllegalArgumentException("Your account is not assigned to a class.");
        return actor.getClassroom();
    }
    private static void requireRole(AppUser user,Role... roles) {
        if(Arrays.stream(roles).noneMatch(r -> r==user.getRole())) throw new IllegalArgumentException("Your role cannot perform this action.");
    }
    private static void validateAmount(BigDecimal amount) {
        if(amount==null||amount.scale()>2||amount.compareTo(BigDecimal.ZERO)<=0) throw new IllegalArgumentException("Amount must be greater than zero with at most two decimal places.");
    }
    private static String requireText(String value,String label,int max) {
        String v=optionalText(value,max);
        if(v.isBlank()) throw new IllegalArgumentException(label+" is required.");
        return v;
    }
    private static String optionalText(String value,int max) {
        if(value==null) return "";
        String cleaned=value.trim();
        if(cleaned.length()>max) throw new IllegalArgumentException("Text must be "+max+" characters or fewer.");
        return cleaned;
    }
}
