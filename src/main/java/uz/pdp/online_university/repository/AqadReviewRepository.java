package uz.pdp.online_university.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uz.pdp.online_university.entity.AqadReview;
import uz.pdp.online_university.enums.ReviewStatus;

import java.util.Optional;

@Repository
public interface AqadReviewRepository extends JpaRepository<AqadReview, Long> {

    Page<AqadReview> findAllByStatus(ReviewStatus status, Pageable pageable);

    Optional<AqadReview> findByCourseIdAndStatus(Long courseId, ReviewStatus status);
}
