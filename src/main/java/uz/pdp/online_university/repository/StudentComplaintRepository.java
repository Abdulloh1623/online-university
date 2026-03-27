package uz.pdp.online_university.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uz.pdp.online_university.entity.StudentComplaint;

import java.time.LocalDateTime;

@Repository
public interface StudentComplaintRepository extends JpaRepository<StudentComplaint, Long> {

    Page<StudentComplaint> findByStudentId(Long studentId, Pageable pageable);

    @Query("SELECT COUNT(c) FROM StudentComplaint c WHERE c.student.id = :studentId AND c.createdAt >= :time")
    long countByStudentIdAndCreatedAtAfter(@Param("studentId") Long studentId, @Param("time") LocalDateTime time);
}
