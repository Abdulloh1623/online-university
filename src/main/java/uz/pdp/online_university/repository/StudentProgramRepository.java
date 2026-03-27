package uz.pdp.online_university.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uz.pdp.online_university.entity.StudentProgram;
import uz.pdp.online_university.enums.StudentProgramStatus;

import java.util.Optional;

@Repository
public interface StudentProgramRepository extends JpaRepository<StudentProgram, Long> {
    Optional<StudentProgram> findFirstByStudentIdAndStatusOrderByCreatedAtDesc(Long studentId, StudentProgramStatus status);
}
