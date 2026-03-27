package uz.pdp.online_university.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.online_university.dto.request.AddAqadCommentRequest;
import uz.pdp.online_university.dto.request.AqadChecklistDto;
import uz.pdp.online_university.dto.request.SubmitDecisionRequest;
import uz.pdp.online_university.dto.response.AqadDecisionDto;
import uz.pdp.online_university.dto.response.AqadReviewCommentDto;
import uz.pdp.online_university.dto.response.AqadReviewDto;
import uz.pdp.online_university.entity.AqadDecision;
import uz.pdp.online_university.entity.AqadReview;
import uz.pdp.online_university.entity.AqadReviewComment;
import uz.pdp.online_university.entity.Course;
import uz.pdp.online_university.entity.Module;
import uz.pdp.online_university.entity.User;
import uz.pdp.online_university.enums.CommentVisibility;
import uz.pdp.online_university.enums.CourseStatus;
import uz.pdp.online_university.enums.DecisionType;
import uz.pdp.online_university.enums.ReviewStatus;
import uz.pdp.online_university.enums.RoleName;
import uz.pdp.online_university.repository.AqadDecisionRepository;
import uz.pdp.online_university.repository.AqadReviewCommentRepository;
import uz.pdp.online_university.repository.AqadReviewRepository;
import uz.pdp.online_university.repository.CourseRepository;
import uz.pdp.online_university.repository.ModuleRepository;
import uz.pdp.online_university.service.AqadReviewService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AqadReviewServiceImpl implements AqadReviewService {

    private final AqadReviewRepository aqadReviewRepository;
    private final AqadReviewCommentRepository aqadReviewCommentRepository;
    private final AqadDecisionRepository aqadDecisionRepository;
    private final CourseRepository courseRepository;
    private final ModuleRepository moduleRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public AqadReviewDto startReview(Long courseId, User teacher) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));

        if (!course.getOwnerTeacherId().equals(teacher.getId())) {
            throw new IllegalArgumentException("Only course owner can submit for review");
        }

        if (course.getStatus() != CourseStatus.DRAFT) {
            throw new IllegalArgumentException("Only courses in DRAFT status can be submitted for review");
        }

        // Check if there's already an OPEN review for this course
        if (aqadReviewRepository.findByCourseIdAndStatus(courseId, ReviewStatus.OPEN).isPresent()) {
            throw new IllegalArgumentException("This course is already under review");
        }

        course.setStatus(CourseStatus.IN_REVIEW);
        courseRepository.save(course);

        AqadReview review = AqadReview.builder()
                .course(course)
                .status(ReviewStatus.OPEN)
                .build();

        AqadReview savedReview = aqadReviewRepository.save(review);
        log.info("Started review process for course id {}", courseId);

        return toDto(savedReview);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AqadReviewDto> getReviewQueue(Pageable pageable) {
        return aqadReviewRepository.findAllByStatus(ReviewStatus.OPEN, pageable)
                .map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public AqadReviewDto getReview(Long reviewId, User user) {
        AqadReview review = getAqadReview(reviewId);
        validateAccess(review, user);
        return toDto(review);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AqadReviewCommentDto> getReviewComments(Long reviewId, User user) {
        AqadReview review = getAqadReview(reviewId);
        validateAccess(review, user);

        List<AqadReviewComment> comments;
        if (isTeacher(user)) {
            comments = aqadReviewCommentRepository.findAllByReviewIdAndVisibilityOrderByCreatedAtAsc(reviewId, CommentVisibility.TEACHER_VISIBLE);
        } else {
            comments = aqadReviewCommentRepository.findAllByReviewIdOrderByCreatedAtAsc(reviewId);
        }

        return comments.stream().map(this::toCommentDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AqadReviewCommentDto addComment(Long reviewId, AddAqadCommentRequest request, User author) {
        AqadReview review = getAqadReview(reviewId);
        validateAccess(review, author);

        if (review.getStatus() == ReviewStatus.CLOSED) {
            throw new IllegalArgumentException("Cannot add comment to a closed review");
        }

        if (isTeacher(author) && request.getVisibility() == CommentVisibility.INTERNAL) {
            throw new IllegalArgumentException("Teachers cannot add internal comments");
        }

        Module lecture = null;
        if (request.getLectureId() != null) {
            lecture = moduleRepository.findById(request.getLectureId())
                    .orElseThrow(() -> new IllegalArgumentException("Lecture not found"));
        }

        AqadReviewComment comment = AqadReviewComment.builder()
                .review(review)
                .author(author)
                .lecture(lecture)
                .commentText(request.getCommentText())
                .visibility(request.getVisibility())
                .build();

        AqadReviewComment savedComment = aqadReviewCommentRepository.save(comment);

        return toCommentDto(savedComment);
    }

    @Override
    @Transactional
    public AqadReviewDto submitDecision(Long reviewId, SubmitDecisionRequest request, User reviewer) {
        AqadReview review = getAqadReview(reviewId);

        if (review.getStatus() == ReviewStatus.CLOSED) {
            throw new IllegalArgumentException("Review is already closed");
        }

        boolean isAdmin = reviewer.getRoles().stream().anyMatch(r -> r.getName() == RoleName.ADMIN);
        boolean isAqad = reviewer.getRoles().stream().anyMatch(r -> r.getName() == RoleName.AQAD);

        if (!isAdmin && !isAqad) {
            throw new IllegalArgumentException("Only AQAD or ADMIN can make decisions");
        }

        if (isAdmin && !isAqad && (request.getReasonCode() == null || request.getReasonCode().isBlank())) {
            throw new IllegalArgumentException("Admin override requires a reason code");
        }

        if (request.getDecisionType() == DecisionType.CONDITIONALLY_APPROVED) {
            if (request.getConditions() == null || request.getConditions().isEmpty()) {
                throw new IllegalArgumentException("Conditionally Approved decision requires structured conditions list");
            }
            if (request.getDeadline() == null) {
                throw new IllegalArgumentException("Conditionally Approved decision requires a deadline");
            }
        }

        Course course = review.getCourse();
        switch (request.getDecisionType()) {
            case APPROVED -> course.setStatus(CourseStatus.APPROVED);
            case REJECTED -> course.setStatus(CourseStatus.REJECTED);
            case CONDITIONALLY_APPROVED -> course.setStatus(CourseStatus.CONDITIONALLY_APPROVED);
        }
        courseRepository.save(course);

        review.setReviewer(reviewer);
        review.setStatus(ReviewStatus.CLOSED);
        review.setClosedAt(LocalDateTime.now());

        try {
            review.setChecklistSnapshot(objectMapper.writeValueAsString(request.getChecklist()));
        } catch (JsonProcessingException e) {
            log.error("Failed to parse checklist snapshot", e);
            throw new RuntimeException("Failed to save checklist snapshot");
        }

        AqadReview savedReview = aqadReviewRepository.save(review);
        
        String conditionsJson = null;
        if (request.getConditions() != null && !request.getConditions().isEmpty()) {
            try {
                conditionsJson = objectMapper.writeValueAsString(request.getConditions());
            } catch (JsonProcessingException e) {
                log.error("Failed to parse conditions list", e);
                throw new RuntimeException("Failed to save conditions");
            }
        }

        AqadDecision decision = AqadDecision.builder()
                .review(savedReview)
                .decisionType(request.getDecisionType())
                .reasonCode(request.getReasonCode())
                .notes(request.getNotes())
                .conditionsJson(conditionsJson)
                .deadline(request.getDeadline())
                .adminOverride(isAdmin && !isAqad)
                .build();
                
        aqadDecisionRepository.save(decision);

        if (request.getNotes() != null && !request.getNotes().isBlank()) {
            AqadReviewComment systemComment = AqadReviewComment.builder()
                    .review(savedReview)
                    .author(reviewer)
                    .commentText("Review Decision Note: " + request.getNotes())
                    .visibility(CommentVisibility.TEACHER_VISIBLE)
                    .build();
            aqadReviewCommentRepository.save(systemComment);
        }

        log.info("Decision {} made for review {} by user {}", request.getDecisionType(), reviewId, reviewer.getEmail());

        // Notifications would be triggered here

        return toDto(savedReview);
    }

    private AqadReview getAqadReview(Long reviewId) {
        return aqadReviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Review not found"));
    }

    private void validateAccess(AqadReview review, User user) {
        boolean isOwner = review.getCourse().getOwnerTeacherId().equals(user.getId());
        boolean isAqadOrAdmin = user.getRoles().stream()
                .anyMatch(r -> r.getName() == RoleName.AQAD || r.getName() == RoleName.ADMIN);
        if (!isOwner && !isAqadOrAdmin) {
            throw new IllegalArgumentException("You don't have access to this review");
        }
    }

    private boolean isTeacher(User user) {
        return user.getRoles().stream().anyMatch(r -> r.getName() == RoleName.TEACHER);
    }

    private AqadReviewDto toDto(AqadReview review) {
        AqadChecklistDto checklist = null;
        if (review.getChecklistSnapshot() != null) {
            try {
                checklist = objectMapper.readValue(review.getChecklistSnapshot(), AqadChecklistDto.class);
            } catch (JsonProcessingException e) {
                log.warn("Failed to read checklist snapshot for review {}", review.getId());
            }
        }

        AqadDecisionDto decisionDto = null;
        if (review.getStatus() == ReviewStatus.CLOSED) {
            java.util.Optional<AqadDecision> dOpt = aqadDecisionRepository.findByReviewId(review.getId());
            if (dOpt.isPresent()) {
                AqadDecision d = dOpt.get();
                List<String> cond = null;
                if (d.getConditionsJson() != null) {
                    try {
                        cond = objectMapper.readValue(d.getConditionsJson(), objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
                    } catch (JsonProcessingException e) {
                        log.warn("Failed to read conditions snapshot for decision {}", d.getId());
                    }
                }
                
                decisionDto = new AqadDecisionDto();
                decisionDto.setId(d.getId());
                decisionDto.setDecisionType(d.getDecisionType());
                decisionDto.setReasonCode(d.getReasonCode());
                decisionDto.setNotes(d.getNotes());
                decisionDto.setConditions(cond);
                decisionDto.setDeadline(d.getDeadline());
                decisionDto.setAdminOverride(d.isAdminOverride());
                decisionDto.setCreatedAt(d.getCreatedAt());
            }
        }

        return AqadReviewDto.builder()
                .id(review.getId())
                .courseId(review.getCourse().getId())
                .courseTitle(review.getCourse().getTitle())
                .reviewerId(review.getReviewer() != null ? review.getReviewer().getId() : null)
                .reviewerName(review.getReviewer() != null ? review.getReviewer().getFirstName() + " " + review.getReviewer().getLastName() : null)
                .status(review.getStatus())
                .checklist(checklist)
                .decision(decisionDto)
                .createdAt(review.getCreatedAt())
                .closedAt(review.getClosedAt())
                .build();
    }

    private AqadReviewCommentDto toCommentDto(AqadReviewComment comment) {
        return AqadReviewCommentDto.builder()
                .id(comment.getId())
                .reviewId(comment.getReview().getId())
                .authorId(comment.getAuthor().getId())
                .authorName(comment.getAuthor().getFirstName() + " " + comment.getAuthor().getLastName())
                .lectureId(comment.getLecture() != null ? comment.getLecture().getId() : null)
                .commentText(comment.getCommentText())
                .visibility(comment.getVisibility())
                .createdAt(comment.getCreatedAt())
                .build();
    }
}
