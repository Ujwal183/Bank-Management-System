package edu.campus.funds.repo;
import edu.campus.funds.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByUsername(String username);
    boolean existsByUsername(String username);
    List<AppUser> findByClassroomIdOrderByFullName(Long classroomId);
}
