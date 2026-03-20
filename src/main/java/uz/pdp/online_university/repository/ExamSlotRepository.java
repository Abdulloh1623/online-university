package uz.pdp.online_university.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import uz.pdp.online_university.entity.ExamSlot;

import java.time.LocalDateTime;

@Repository
public interface ExamSlotRepository extends JpaRepository<ExamSlot, Long> {
    
    @Query("SELECT s FROM ExamSlot s WHERE s.remainingCapacity > 0 AND s.dateTime > :now")
    Page<ExamSlot> findAvailableSlots(LocalDateTime now, Pageable pageable);
}
