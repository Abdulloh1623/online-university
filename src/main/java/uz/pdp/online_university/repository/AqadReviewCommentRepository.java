package uz.pdp.online_university.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uz.pdp.online_university.entity.AqadReviewComment;
import uz.pdp.online_university.enums.CommentVisibility;

import java.util.List;

@Repository
public interface AqadReviewCommentRepository extends JpaRepository<AqadReviewComment, Long> {

    List<AqadReviewComment> findAllByReviewIdOrderByCreatedAtAsc(Long reviewId);

    List<AqadReviewComment> findAllByReviewIdAndVisibilityOrderByCreatedAtAsc(Long reviewId, CommentVisibility visibility);
}
