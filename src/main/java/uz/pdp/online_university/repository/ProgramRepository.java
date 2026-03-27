package uz.pdp.online_university.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uz.pdp.online_university.entity.Program;

@Repository
public interface ProgramRepository extends JpaRepository<Program, Long> {
}
