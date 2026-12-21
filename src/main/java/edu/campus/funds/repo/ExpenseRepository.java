package edu.campus.funds.repo;
import edu.campus.funds.domain.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByClassroomIdOrderByCreatedAtDesc(Long classroomId);
    List<Expense> findByClassroomIdAndStatusOrderByCreatedAtAsc(Long classroomId, ExpenseStatus status);
    boolean existsByReceiptPathAndClassroomId(String receiptPath, Long classroomId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Expense e where e.id=:id and e.classroom.id=:classId")
    Optional<Expense> lockByIdAndClassroom(@Param("id") Long id, @Param("classId") Long classId);
}
