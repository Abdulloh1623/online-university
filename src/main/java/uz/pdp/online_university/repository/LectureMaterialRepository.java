package uz.pdp.online_university.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uz.pdp.online_university.entity.LectureMaterial;

import java.util.List;
import java.util.Optional;

@Repository
public interface LectureMaterialRepository extends JpaRepository<LectureMaterial, Long> {

    @Query("""
            SELECT m FROM LectureMaterial m
            WHERE m.lectureId = :lectureId AND m.active = true
            ORDER BY m.createdAt ASC
            """)
    List<LectureMaterial> findActiveByLectureId(@Param("lectureId") Long lectureId);

    @Query("""
            SELECT m FROM LectureMaterial m
            WHERE m.id = :id AND m.active = true
            """)
    Optional<LectureMaterial> findActiveById(@Param("id") Long id);
}
