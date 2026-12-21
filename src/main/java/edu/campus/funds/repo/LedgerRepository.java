package edu.campus.funds.repo;
import edu.campus.funds.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.*;
public interface LedgerRepository extends JpaRepository<LedgerEntry, Long> {
    List<LedgerEntry> findByClassroomIdOrderByCreatedAtDesc(Long classroomId);
    @Query("select coalesce(sum(l.amount),0) from LedgerEntry l where l.classroom.id=:id")
    BigDecimal balance(@Param("id") Long classroomId);
    @Query("select coalesce(sum(-l.amount),0) from LedgerEntry l where l.classroom.id=:id and l.type=:type and l.createdAt >= :from and l.createdAt < :until")
    BigDecimal expensesInPeriod(@Param("id") Long classroomId, @Param("type") LedgerType type,
                                @Param("from") java.time.Instant from, @Param("until") java.time.Instant until);
    @Query("select coalesce(sum(-l.amount),0) from LedgerEntry l where l.classroom.id=:classId and l.type=:type and l.expense.category.id=:categoryId")
    BigDecimal spentInCategory(@Param("classId") Long classroomId, @Param("type") LedgerType type,
                               @Param("categoryId") Long categoryId);
}
