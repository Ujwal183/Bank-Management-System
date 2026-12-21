package edu.campus.funds.service;

import edu.campus.funds.domain.*;
import edu.campus.funds.repo.*;
import edu.campus.funds.security.CurrentUser;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service
public class AdminService {
    private final ClassroomRepository classrooms; private final AppUserRepository users;
    private final LedgerRepository ledger; private final AuditEventRepository audit; private final CategoryBudgetRepository categories;
    private final PasswordEncoder encoder; private final CurrentUser current;
    public AdminService(ClassroomRepository classrooms,AppUserRepository users,LedgerRepository ledger,
                        AuditEventRepository audit,CategoryBudgetRepository categories,PasswordEncoder encoder,CurrentUser current) {
        this.classrooms=classrooms;this.users=users;this.ledger=ledger;this.audit=audit;this.categories=categories;this.encoder=encoder;this.current=current;
    }
    @Transactional
    public Classroom createClass(String name,String code,BigDecimal openingBudget) {
        AppUser admin=requireAdmin(); validAmount(openingBudget);
        Classroom room=classrooms.save(new Classroom(clean(name,120),clean(code,30).toUpperCase(),openingBudget));
        ledger.save(new LedgerEntry(room,LedgerType.STARTING_BUDGET,openingBudget,"Opening class budget",admin,null));
        categories.save(new CategoryBudget(room,"Events",new BigDecimal("20000.00")));
        categories.save(new CategoryBudget(room,"Supplies",new BigDecimal("10000.00")));
        categories.save(new CategoryBudget(room,"Trips",new BigDecimal("15000.00")));
        audit.save(new AuditEvent(admin,"CLASS_CREATED","Classroom",room.getId().toString(),room.getCode()+"; opening="+openingBudget));
        return room;
    }
    @Transactional
    public AppUser createUser(String username,String name,String password,Role role,Long classId) {
        AppUser admin=requireAdmin();
        String login=clean(username,60).toLowerCase();
        if(!login.matches("[a-z0-9._-]{3,60}")) throw new IllegalArgumentException("Username: use 3–60 letters, digits, dots, underscores, or hyphens.");
        if(users.existsByUsername(login)) throw new IllegalArgumentException("That username is already in use.");
        if(password==null||password.length()<10) throw new IllegalArgumentException("Set a temporary password with at least 10 characters.");
        if(role==null||role==Role.ADMIN) throw new IllegalArgumentException("Create a student, representative, or advisor account.");
        Classroom room=classrooms.findById(classId).orElseThrow(()->new IllegalArgumentException("Select a class."));
        AppUser saved=users.save(new AppUser(login,encoder.encode(password),clean(name,120),role,room));
        audit.save(new AuditEvent(admin,"USER_CREATED","AppUser",saved.getId().toString(),login+" role="+role+" class="+room.getCode()));
        return saved;
    }
    private AppUser requireAdmin() {
        AppUser u=current.get(); if(u.getRole()!=Role.ADMIN) throw new IllegalArgumentException("Administrator access is required."); return u;
    }
    private static String clean(String value,int max) {
        if(value==null||value.trim().isEmpty()||value.trim().length()>max) throw new IllegalArgumentException("Required text is missing or too long.");
        return value.trim();
    }
    private static void validAmount(BigDecimal a) {
        if(a==null||a.compareTo(BigDecimal.ZERO)<0||a.scale()>2) throw new IllegalArgumentException("Budget must be zero or more with at most two decimals.");
    }
}
