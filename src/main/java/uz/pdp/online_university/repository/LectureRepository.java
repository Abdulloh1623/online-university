package uz.pdp.online_university.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uz.pdp.online_university.entity.Lecture;

import java.util.List;
import java.util.Optional;

@Repository
public interface LectureRepository extends JpaRepository<Lecture, Long> {

    @Query("""
            SELECT l FROM Lecture l
            WHERE l.moduleId = :moduleId
            ORDER BY l.orderIndex ASC
            """)
    List<Lecture> findByModuleIdOrderByIndex(@Param("moduleId") Long moduleId);

    @Query("""
            SELECT l FROM Lecture l
            WHERE l.moduleId = :moduleId
            ORDER BY l.orderIndex ASC
            """)
    Page<Lecture> findByModuleIdPagedOrderByIndex(
            @Param("moduleId") Long moduleId,
            Pageable pageable
    );

    @Query("""
            SELECT l FROM Lecture l
            WHERE l.id = :id AND l.moduleId = :moduleId
            """)
    Optional<Lecture> findByIdAndModuleId(
            @Param("id") Long id,
            @Param("moduleId") Long moduleId
    );

    @Query("""
            SELECT COALESCE(MAX(l.orderIndex), 0) FROM Lecture l
            WHERE l.moduleId = :moduleId
            """)
    Integer findMaxOrderIndexByModuleId(@Param("moduleId") Long moduleId);
}
