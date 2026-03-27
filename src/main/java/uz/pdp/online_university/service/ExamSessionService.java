package uz.pdp.online_university.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.online_university.dto.request.CreateExamSessionRequest;
import uz.pdp.online_university.dto.request.UpdateExamSessionStatusRequest;
import uz.pdp.online_university.dto.response.ExamSessionResponse;
import uz.pdp.online_university.entity.ExamSession;
import uz.pdp.online_university.entity.ExamSessionStatusHistory;
import uz.pdp.online_university.entity.ExamSlot;
import uz.pdp.online_university.entity.User;
import uz.pdp.online_university.enums.ExamSessionStatus;
import uz.pdp.online_university.exception.ResourceNotFoundException;
import uz.pdp.online_university.repository.ExamSessionRepository;
import uz.pdp.online_university.repository.ExamSessionStatusHistoryRepository;
import uz.pdp.online_university.repository.ExamSlotRepository;
import uz.pdp.online_university.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExamSessionService {

    private final ExamSessionRepository sessionRepository;
    private final ExamSessionStatusHistoryRepository historyRepository;
    private final UserRepository userRepository;
    private final ExamSlotRepository slotRepository;
    private final UserService userService;
    private final ExamResultService resultService;

    private static final Map<ExamSessionStatus, Set<ExamSessionStatus>> VALID_TRANSITIONS = new EnumMap<>(ExamSessionStatus.class);

    static {
        VALID_TRANSITIONS.put(ExamSessionStatus.SCHEDULED, EnumSet.of(ExamSessionStatus.READY, ExamSessionStatus.CANCELLED));
        VALID_TRANSITIONS.put(ExamSessionStatus.READY, EnumSet.of(ExamSessionStatus.IN_PROGRESS, ExamSessionStatus.CANCELLED));
        VALID_TRANSITIONS.put(ExamSessionStatus.IN_PROGRESS, EnumSet.of(ExamSessionStatus.COMPLETED, ExamSessionStatus.SUBMITTED));
        VALID_TRANSITIONS.put(ExamSessionStatus.COMPLETED, EnumSet.of(ExamSessionStatus.SUBMITTED, ExamSessionStatus.UNDER_REVIEW));
        VALID_TRANSITIONS.put(ExamSessionStatus.SUBMITTED, EnumSet.of(ExamSessionStatus.UNDER_REVIEW, ExamSessionStatus.GRADED, ExamSessionStatus.INVALIDATED));
        VALID_TRANSITIONS.put(ExamSessionStatus.UNDER_REVIEW, EnumSet.of(ExamSessionStatus.GRADED, ExamSessionStatus.INVALIDATED));
    }

    @Transactional
    public ExamSessionResponse createSession(CreateExamSessionRequest request) {
        User student = userRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getStudentId()));

        User actor = userService.getCurrentUserEntity();

        ExamSlot slot = null;
        if (request.getSlotId() != null) {
            slot = slotRepository.findById(request.getSlotId())
                    .orElseThrow(() -> new ResourceNotFoundException("ExamSlot", "id", request.getSlotId()));
        }

        long attempts = sessionRepository.countByUserIdAndCourseIdAndExamType(
                student.getId(), request.getCourseId(), request.getExamType());

        ExamSession session = ExamSession.builder()
                .user(student)
                .courseId(request.getCourseId())
                .examType(request.getExamType())
                .slot(slot)
                .status(ExamSessionStatus.SCHEDULED)
                .scheduledStart(request.getScheduledStart())
                .scheduledEnd(request.getScheduledEnd())
                .proctoringProvider(request.getProctoringProvider())
                .attemptNumber((int) attempts + 1)
                .creator(actor)
                .build();

        session = sessionRepository.save(session);
        logStatusChange(session, null, ExamSessionStatus.SCHEDULED, "Initial creation", actor);

        return mapToResponse(session);
    }

    @Transactional
    public ExamSessionResponse startSession(UUID examSessionId) {
        ExamSession session = sessionRepository.findByExamSessionId(examSessionId)
                .orElseThrow(() -> new ResourceNotFoundException("ExamSession", "examSessionId", examSessionId));

        validateEligibility(session);

        updateStatus(session, ExamSessionStatus.IN_PROGRESS, "Exam started by student", userService.getCurrentUserEntity());
        session.setActualStart(LocalDateTime.now());
        sessionRepository.save(session);

        return mapToResponse(session);
    }

    @Transactional
    public ExamSessionResponse updateStatus(UUID examSessionId, UpdateExamSessionStatusRequest request) {
        ExamSession session = sessionRepository.findByExamSessionId(examSessionId)
                .orElseThrow(() -> new ResourceNotFoundException("ExamSession", "examSessionId", examSessionId));

        if (request.getScore() != null) session.setScore(request.getScore());
        if (request.getMaxScore() != null) session.setMaxScore(request.getMaxScore());

        updateStatus(session, request.getStatus(), request.getReason(), userService.getCurrentUserEntity());
        return mapToResponse(session);
    }

    private void updateStatus(ExamSession session, ExamSessionStatus newStatus, String reason, User actor) {
        ExamSessionStatus oldStatus = session.getStatus();
        if (oldStatus == newStatus) return;

        validateTransition(oldStatus, newStatus);

        session.setStatus(newStatus);
        sessionRepository.save(session);
        logStatusChange(session, oldStatus, newStatus, reason, actor);

        if (newStatus == ExamSessionStatus.GRADED) {
            resultService.processResult(session, session.getScore(), session.getMaxScore());
        }
    }

    private void validateTransition(ExamSessionStatus oldStatus, ExamSessionStatus newStatus) {
        Set<ExamSessionStatus> allowed = VALID_TRANSITIONS.get(oldStatus);
        if (allowed == null || !allowed.contains(newStatus)) {
            throw new IllegalArgumentException("Invalid status transition from " + oldStatus + " to " + newStatus);
        }
    }

    private void logStatusChange(ExamSession session, ExamSessionStatus oldStatus, ExamSessionStatus newStatus, String reason, User actor) {
        ExamSessionStatusHistory history = ExamSessionStatusHistory.builder()
                .examSession(session)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .changeReason(reason)
                .changedBy(actor)
                .build();
        historyRepository.save(history);
    }

    private void validateEligibility(ExamSession session) {
        // Placeholder for policy engine check
        // In a real scenario, this would call PolicyService
        if (session.getStatus() != ExamSessionStatus.SCHEDULED && session.getStatus() != ExamSessionStatus.READY) {
            throw new IllegalStateException("Session is not in a state to be started: " + session.getStatus());
        }
        
        if (session.getScheduledStart() != null && LocalDateTime.now().isBefore(session.getScheduledStart().minusMinutes(15))) {
            throw new IllegalStateException("Exam session cannot be started yet. Scheduled start: " + session.getScheduledStart());
        }
    }

    @Transactional(readOnly = true)
    public List<ExamSessionResponse> getSessionsByStudent(Long studentId) {
        return sessionRepository.findByUserId(studentId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ExamSessionResponse getSession(UUID examSessionId) {
        return sessionRepository.findByExamSessionId(examSessionId)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException("ExamSession", "examSessionId", examSessionId));
    }

    private ExamSessionResponse mapToResponse(ExamSession session) {
        return ExamSessionResponse.builder()
                .id(session.getId())
                .examSessionId(session.getExamSessionId())
                .studentId(session.getUser().getId())
                .studentName(session.getUser().getFirstName() + " " + session.getUser().getLastName())
                .courseId(session.getCourseId())
                .examType(session.getExamType())
                .status(session.getStatus())
                .scheduledStart(session.getScheduledStart())
                .scheduledEnd(session.getScheduledEnd())
                .actualStart(session.getActualStart())
                .actualEnd(session.getActualEnd())
                .attemptNumber(session.getAttemptNumber())
                .score(session.getScore())
                .isSuspicious(session.isSuspicious())
                .remarks(session.getRemarks())
                .build();
    }
}
