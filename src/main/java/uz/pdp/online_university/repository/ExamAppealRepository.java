package uz.pdp.online_university.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uz.pdp.online_university.entity.ExamAppeal;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExamAppealRepository extends JpaRepository<ExamAppeal, Long> {
    List<ExamAppeal> findByStudentId(Long studentId);
    Optional<ExamAppeal> findByExamSessionExamSessionId(UUID examSessionId);
    boolean existsByExamSessionExamSessionIdAndStatusIn(UUID examSessionId, List<uz.pdp.online_university.enums.AppealStatus> statuses);
}
