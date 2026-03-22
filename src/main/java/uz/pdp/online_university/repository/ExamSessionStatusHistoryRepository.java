package uz.pdp.online_university.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uz.pdp.online_university.entity.ExamSessionStatusHistory;

import java.util.List;

@Repository
public interface ExamSessionStatusHistoryRepository extends JpaRepository<ExamSessionStatusHistory, Long> {
    List<ExamSessionStatusHistory> findByExamSessionIdOrderByTimestampDesc(Long examSessionId);
}
