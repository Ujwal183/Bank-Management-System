package edu.campus.funds.service;

import edu.campus.funds.domain.*;
import edu.campus.funds.repo.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;

@Configuration
public class BootstrapData {
    @Bean CommandLineRunner seed(AppUserRepository users, ClassroomRepository rooms, CategoryBudgetRepository categories,
                                 LedgerRepository ledger, PasswordEncoder encoder,
                                 @Value("${app.bootstrap.admin-username}") String adminUser,
                                 @Value("${app.bootstrap.admin-password}") String adminPassword,
                                 @Value("${app.bootstrap.admin-name}") String adminName,
                                 @Value("${app.bootstrap.class-name}") String className,
                                 @Value("${app.bootstrap.class-code}") String classCode,
                                 @Value("${app.bootstrap.starting-budget}") BigDecimal opening,
                                 @Value("${app.bootstrap.demo-users:true}") boolean demoUsers) {
        return args -> {
            if(users.count()>0) return;
            Classroom room=rooms.save(new Classroom(className,classCode,opening));
            AppUser admin=users.save(new AppUser(adminUser,encoder.encode(adminPassword),adminName,Role.ADMIN,room));
            ledger.save(new LedgerEntry(room,LedgerType.STARTING_BUDGET,opening,"Initial demo class budget",admin,null));
            categories.save(new CategoryBudget(room,"Events",new BigDecimal("20000.00")));
            categories.save(new CategoryBudget(room,"Supplies",new BigDecimal("10000.00")));
            categories.save(new CategoryBudget(room,"Trips",new BigDecimal("15000.00")));
            if(demoUsers) {
                users.save(new AppUser("demo_rep",encoder.encode("DemoRep123!"),"Demo Class Representative",Role.CLASS_REP,room));
                users.save(new AppUser("demo_advisor",encoder.encode("DemoAdvisor123!"),"Demo Faculty Advisor",Role.ADVISOR,room));
                users.save(new AppUser("demo_student",encoder.encode("DemoStudent123!"),"Demo Student",Role.STUDENT,room));
            }
        };
    }
}
