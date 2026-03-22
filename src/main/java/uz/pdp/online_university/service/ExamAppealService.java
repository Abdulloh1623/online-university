package uz.pdp.online_university.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.online_university.dto.request.ReviewAppealRequest;
import uz.pdp.online_university.dto.request.SubmitAppealRequest;
import uz.pdp.online_university.dto.response.AppealResponse;
import uz.pdp.online_university.entity.*;
import uz.pdp.online_university.enums.AppealStatus;
import uz.pdp.online_university.enums.ExamResultStatus;
import uz.pdp.online_university.enums.ExamSessionStatus;
import uz.pdp.online_university.enums.PolicyKey;
import uz.pdp.online_university.exception.ResourceNotFoundException;
import uz.pdp.online_university.repository.AppealStatusHistoryRepository;
import uz.pdp.online_university.repository.ExamAppealRepository;
import uz.pdp.online_university.repository.ExamResultRepository;
import uz.pdp.online_university.repository.ExamSessionRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExamAppealService {

    private final ExamAppealRepository appealRepository;
    private final AppealStatusHistoryRepository historyRepository;
    private final ExamSessionRepository sessionRepository;
    private final ExamResultRepository resultRepository;
    private final PolicyService policyService;
    private final UserService userService;
    private final uz.pdp.online_university.service.NotificationService notificationService;

    @Transactional
    public AppealResponse submitAppeal(SubmitAppealRequest request) {
        User student = userService.getCurrentUserEntity();
        ExamSession session = sessionRepository.findByExamSessionId(request.getExamSessionId())
                .orElseThrow(() -> new ResourceNotFoundException("ExamSession", "examSessionId", request.getExamSessionId()));

        if (!session.getUser().getId().equals(student.getId())) {
            throw new IllegalArgumentException("You can only appeal your own exams");
        }

        ExamResult result = resultRepository.findByExamSessionId(session.getId())
                .orElseThrow(() -> new IllegalArgumentException("No result found for this exam session"));

        if (result.getStatus() != ExamResultStatus.FAILED && session.getStatus() != ExamSessionStatus.INVALIDATED) {
            throw new IllegalArgumentException("You can only appeal FAILED or INVALIDATED exams");
        }

        // Window check
        String windowStr = policyService.getLatest(PolicyKey.APPEAL_WINDOW_DAYS).getValueJson();
        int windowDays = Integer.parseInt(windowStr);
        if (result.getResultDate().plusDays(windowDays).isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Appeal window of " + windowDays + " days has expired");
        }

        // Duplicate check
        if (appealRepository.existsByExamSessionExamSessionIdAndStatusIn(session.getExamSessionId(), List.of(AppealStatus.SUBMITTED, AppealStatus.IN_REVIEW))) {
            throw new IllegalArgumentException("An active appeal already exists for this exam session");
        }

        ExamAppeal appeal = ExamAppeal.builder()
                .examSession(session)
                .studentId(student.getId())
                .reasonText(request.getReasonText())
                .status(AppealStatus.SUBMITTED)
                .attachmentUrl(request.getAttachmentUrl())
                .build();

        appeal = appealRepository.save(appeal);
        logStatusChange(appeal, null, AppealStatus.SUBMITTED, "Initial submission", student);

        // Notify student
        notificationService.sendNotification(student, uz.pdp.online_university.enums.NotificationTemplateKey.APPEAL_SUBMITTED,
                java.util.Map.of(
                        "examType", session.getExamType().name(),
                        "sessionId", session.getExamSessionId().toString()
                ));

        log.info("Appeal submitted: appealId={}, studentId={}, sessionId={}", appeal.getId(), student.getId(), session.getExamSessionId());
        return mapToResponse(appeal);
    }

    @Transactional
    public AppealResponse reviewAppeal(Long appealId, ReviewAppealRequest request) {
        ExamAppeal appeal = appealRepository.findById(appealId)
                .orElseThrow(() -> new ResourceNotFoundException("ExamAppeal", "id", appealId));

        User reviewer = userService.getCurrentUserEntity();
        AppealStatus oldStatus = appeal.getStatus();
        AppealStatus newStatus = request.getStatus();

        appeal.setStatus(newStatus);
        appeal.setDecisionReason(request.getDecisionReason());
        appeal.setReviewer(reviewer);
        appeal.setReviewedAt(LocalDateTime.now());

        appeal = appealRepository.save(appeal);
        logStatusChange(appeal, oldStatus, newStatus, request.getDecisionReason(), reviewer);

        // Notify student
        User student = userService.findById(appeal.getStudentId());
        notificationService.sendNotification(student, uz.pdp.online_university.enums.NotificationTemplateKey.APPEAL_DECISION,
                java.util.Map.of(
                        "examType", appeal.getExamSession().getExamType().name(),
                        "status", newStatus.name(),
                        "reason", request.getDecisionReason()
                ));

        log.info("Appeal reviewed: appealId={}, status={}, reviewerId={}", appealId, newStatus, reviewer.getId());
        return mapToResponse(appeal);
    }

    public List<AppealResponse> getMyAppeals() {
        return appealRepository.findByStudentId(userService.getCurrentUserEntity().getId())
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public List<AppealResponse> getQueue() {
        return appealRepository.findAll().stream()
                .filter(a -> a.getStatus() == AppealStatus.SUBMITTED || a.getStatus() == AppealStatus.IN_REVIEW)
                .map(this::mapToResponse).collect(Collectors.toList());
    }

    private void logStatusChange(ExamAppeal appeal, AppealStatus oldStatus, AppealStatus newStatus, String reason, User actor) {
        AppealStatusHistory history = AppealStatusHistory.builder()
                .appeal(appeal)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .reason(reason)
                .changedBy(actor)
                .changedAt(LocalDateTime.now())
                .build();
        historyRepository.save(history);
    }

    private AppealResponse mapToResponse(ExamAppeal appeal) {
        User reviewer = appeal.getReviewer();
        StringBuilder fullName = new StringBuilder();
        if (reviewer != null) {
            fullName.append(reviewer.getFirstName());
            if (reviewer.getLastName() != null) {
                fullName.append(" ").append(reviewer.getLastName());
            }
        }
        return AppealResponse.builder()
                .id(appeal.getId())
                .examSessionId(appeal.getExamSession().getExamSessionId())
                .studentId(appeal.getStudentId())
                .reasonText(appeal.getReasonText())
                .status(appeal.getStatus())
                .decisionReason(appeal.getDecisionReason())
                .reviewerName(fullName.toString())
                .reviewedAt(appeal.getReviewedAt())
                .attachmentUrl(appeal.getAttachmentUrl())
                .createdAt(appeal.getCreatedAt())
                .build();
    }
}
