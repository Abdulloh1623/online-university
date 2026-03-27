package uz.pdp.online_university.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import uz.pdp.online_university.dto.request.AddAqadCommentRequest;
import uz.pdp.online_university.dto.request.SubmitDecisionRequest;
import uz.pdp.online_university.dto.response.AqadReviewCommentDto;
import uz.pdp.online_university.dto.response.AqadReviewDto;
import uz.pdp.online_university.entity.User;

import java.util.List;

public interface AqadReviewService {

    AqadReviewDto startReview(Long courseId, User teacher);

    Page<AqadReviewDto> getReviewQueue(Pageable pageable);

    AqadReviewDto getReview(Long reviewId, User user);

    List<AqadReviewCommentDto> getReviewComments(Long reviewId, User user);

    AqadReviewCommentDto addComment(Long reviewId, AddAqadCommentRequest request, User author);

    AqadReviewDto submitDecision(Long reviewId, SubmitDecisionRequest request, User reviewer);
}
