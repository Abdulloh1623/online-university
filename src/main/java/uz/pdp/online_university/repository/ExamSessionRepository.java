package uz.pdp.online_university.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uz.pdp.online_university.entity.ExamSession;
import uz.pdp.online_university.enums.ExamSessionStatus;

import java.util.Optional;

@Repository
public interface ExamSessionRepository extends JpaRepository<ExamSession, Long> {
    
    Optional<ExamSession> findByUserIdAndStatus(Long userId, ExamSessionStatus status);
}
