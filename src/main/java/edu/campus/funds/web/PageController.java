package edu.campus.funds.web;

import edu.campus.funds.domain.*;
import edu.campus.funds.repo.*;
import edu.campus.funds.security.CurrentUser;
import edu.campus.funds.service.*;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.io.*;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.io.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.ZoneId;

@Controller
public class PageController {
    private final FundService funds; private final AdminService admin; private final CurrentUser current;
    private final ReceiptStorage receipts; private final AppUserRepository users;
    private final ClassroomRepository classrooms; private final LedgerRepository ledger; private final ExpenseRepository expenses;
    public PageController(FundService funds,AdminService admin,CurrentUser current,ReceiptStorage receipts,
                          AppUserRepository users,ClassroomRepository classrooms,LedgerRepository ledger,ExpenseRepository expenses) {
        this.funds=funds;this.admin=admin;this.current=current;this.receipts=receipts;
        this.users=users;this.classrooms=classrooms;this.ledger=ledger;this.expenses=expenses;
    }
    @GetMapping("/health") @ResponseBody String health() { return "OK"; }
    @GetMapping("/login") String login() { return "login"; }
    @GetMapping("/") String dashboard(Model model) {
        model.addAttribute("dashboard",funds.dashboard());
        model.addAttribute("user",current.get());
        return "dashboard";
    }
    @GetMapping("/expenses/new") String newExpense(Model model) {
        model.addAttribute("categories",funds.categoriesForCurrentClass());
        return "expense-form";
    }
    @PostMapping("/expenses") String submitExpense(@RequestParam Long categoryId,@RequestParam BigDecimal amount,
        @RequestParam String reason,@RequestParam(required=false) MultipartFile receipt,RedirectAttributes flash) {
        return action(flash,()->funds.submitExpense(categoryId,amount,reason,receipts.save(receipt)),"Expense request submitted for review.");
    }
    @PostMapping("/expenses/{id}/review") String review(@PathVariable Long id,@RequestParam String decision,
        @RequestParam(required=false) String note,RedirectAttributes flash) {
        return action(flash,()->funds.review(id,ExpenseStatus.valueOf(decision),note),
            "Expense "+decision.toLowerCase()+" and recorded.");
    }
    @PostMapping("/contributions") String contribution(@RequestParam BigDecimal amount,@RequestParam String source,
        @RequestParam(required=false) String note,RedirectAttributes flash) {
        return action(flash,()->funds.recordContribution(amount,source,note),"Contribution recorded in the class ledger.");
    }
    @PostMapping("/budgets/categories") String category(@RequestParam String name,@RequestParam BigDecimal limit,
        RedirectAttributes flash) {
        return action(flash,()->funds.addCategory(name,limit),"Budget category added.");
    }
    @GetMapping("/admin") String adminPage(Model model) {
        if(current.get().getRole()!=Role.ADMIN) throw new IllegalArgumentException("Administrator access is required.");
        model.addAttribute("classes",funds.allClassrooms());
        model.addAttribute("users",funds.usersForCurrentClass());
        model.addAttribute("roles",new Role[]{Role.STUDENT,Role.CLASS_REP,Role.ADVISOR});
        return "admin";
    }
    @PostMapping("/admin/classes") String createClass(@RequestParam String name,@RequestParam String code,
        @RequestParam BigDecimal openingBudget,RedirectAttributes flash) {
        return action(flash,()->admin.createClass(name,code,openingBudget),"Class fund created with its opening budget ledger entry.");
    }
    @PostMapping("/admin/users") String createUser(@RequestParam String username,@RequestParam String fullName,
        @RequestParam String password,@RequestParam Role role,@RequestParam Long classId,RedirectAttributes flash) {
        return action(flash,()->admin.createUser(username,fullName,password,role,classId),"User account created.");
    }
    @GetMapping("/reports/monthly.csv") ResponseEntity<byte[]> monthlyCsv() {
        var user=current.get(); var room=user.getClassroom();
        if(room==null) throw new IllegalArgumentException("Your account is not assigned to a class.");
        StringBuilder csv=new StringBuilder("date,type,amount,description,recorded_by\r\n");
        var month=java.time.YearMonth.now();
        for(var entry:ledger.findByClassroomIdOrderByCreatedAtDesc(room.getId())) {
            var entryMonth=java.time.YearMonth.from(entry.getCreatedAt().atZone(ZoneId.systemDefault()));
            if(!entryMonth.equals(month)) continue;
            csv.append(csv(entry.getCreatedAt().atZone(ZoneId.systemDefault()).toLocalDate().toString())).append(',')
                .append(csv(entry.getType().name())).append(',').append(entry.getAmount().toPlainString()).append(',')
                .append(csv(entry.getDescription())).append(',').append(csv(entry.getRecordedBy().getFullName())).append("\r\n");
        }
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=class-fund-ledger.csv")
            .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8")).body(csv.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
    @GetMapping("/receipts/{filename:.+}") ResponseEntity<Resource> receipt(@PathVariable String filename) throws IOException {
        var user=current.get();
        if(user.getClassroom()==null||!expenses.existsByReceiptPathAndClassroomId(filename,user.getClassroom().getId()))
            return ResponseEntity.notFound().build();
        Path path=receipts.resolve(filename);
        if(!Files.exists(path)) return ResponseEntity.notFound().build();
        Resource resource=new UrlResource(path.toUri());
        String contentType=Files.probeContentType(path);
        MediaType type=contentType!=null&&contentType.equals("application/pdf")?MediaType.APPLICATION_PDF:
            (contentType!=null&&contentType.equals("image/png")?MediaType.IMAGE_PNG:MediaType.IMAGE_JPEG);
        return ResponseEntity.ok().contentType(type)
            .header(HttpHeaders.CONTENT_DISPOSITION,"inline; filename=\""+path.getFileName()+"\"").body(resource);
    }
    private static String csv(String value) { return "\""+value.replace("\"","\"\"")+"\""; }
    private static String action(RedirectAttributes flash,Runnable operation,String success) {
        try { operation.run(); flash.addFlashAttribute("success",success); }
        catch(IllegalArgumentException|IllegalStateException e) { flash.addFlashAttribute("error",e.getMessage()); }
        return "redirect:/";
    }
}
