package uz.pdp.online_university.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uz.pdp.online_university.entity.AqadDecision;

import java.util.Optional;

@Repository
public interface AqadDecisionRepository extends JpaRepository<AqadDecision, Long> {

    Optional<AqadDecision> findByReviewId(Long reviewId);
}
