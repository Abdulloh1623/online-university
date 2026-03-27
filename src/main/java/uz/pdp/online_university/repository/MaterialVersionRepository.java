package uz.pdp.online_university.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uz.pdp.online_university.entity.MaterialVersion;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaterialVersionRepository extends JpaRepository<MaterialVersion, Long> {

    @Query("""
            SELECT mv FROM MaterialVersion mv
            WHERE mv.materialId = :materialId
            ORDER BY mv.versionNumber DESC
            """)
    List<MaterialVersion> findByMaterialIdOrderByVersionDesc(@Param("materialId") Long materialId);

    @Query("""
            SELECT MAX(mv.versionNumber) FROM MaterialVersion mv
            WHERE mv.materialId = :materialId
            """)
    Integer findMaxVersionNumberByMaterialId(@Param("materialId") Long materialId);

    @Query("""
            SELECT mv FROM MaterialVersion mv
            WHERE mv.materialId = :materialId
            AND mv.versionNumber = (
                SELECT MAX(mv2.versionNumber) FROM MaterialVersion mv2
                WHERE mv2.materialId = :materialId
            )
            """)
    Optional<MaterialVersion> findLatestByMaterialId(@Param("materialId") Long materialId);
}
