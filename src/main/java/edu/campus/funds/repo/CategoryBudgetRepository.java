package edu.campus.funds.repo;
import edu.campus.funds.domain.CategoryBudget;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface CategoryBudgetRepository extends JpaRepository<CategoryBudget, Long> {
    List<CategoryBudget> findByClassroomIdOrderByName(Long classroomId);
    Optional<CategoryBudget> findByIdAndClassroomId(Long id, Long classroomId);
    boolean existsByClassroomIdAndNameIgnoreCase(Long classroomId, String name);
}
