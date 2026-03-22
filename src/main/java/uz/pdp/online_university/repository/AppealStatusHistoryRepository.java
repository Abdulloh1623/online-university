package uz.pdp.online_university.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uz.pdp.online_university.entity.AppealStatusHistory;

import java.util.List;

@Repository
public interface AppealStatusHistoryRepository extends JpaRepository<AppealStatusHistory, Long> {
    List<AppealStatusHistory> findByAppealIdOrderByChangedAtDesc(Long appealId);
}
