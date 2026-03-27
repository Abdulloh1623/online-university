package uz.pdp.online_university.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uz.pdp.online_university.entity.ExamSession;
import uz.pdp.online_university.enums.ExamSessionStatus;
import uz.pdp.online_university.enums.ExamType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExamSessionRepository extends JpaRepository<ExamSession, Long> {
    
    Optional<ExamSession> findByUserIdAndStatus(Long userId, ExamSessionStatus status);

    Optional<ExamSession> findByExamSessionId(UUID examSessionId);

    List<ExamSession> findByUserId(Long userId);

    long countByUserIdAndCourseIdAndExamType(Long userId, Long courseId, ExamType examType);

    boolean existsBySlotId(Long slotId);
}
