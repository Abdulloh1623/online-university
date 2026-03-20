package uz.pdp.online_university.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.online_university.dto.request.NotifyRequest;
import uz.pdp.online_university.dto.request.SubmitExamResultRequest;
import uz.pdp.online_university.dto.response.ExamSlotResponse;
import uz.pdp.online_university.entity.ApplicantProfile;
import uz.pdp.online_university.entity.ExamSession;
import uz.pdp.online_university.entity.ExamSlot;
import uz.pdp.online_university.enums.ApplicantState;
import uz.pdp.online_university.enums.ExamSessionStatus;
import uz.pdp.online_university.enums.NotificationTemplateKey;
import uz.pdp.online_university.exception.ResourceNotFoundException;
import uz.pdp.online_university.repository.ApplicantProfileRepository;
import uz.pdp.online_university.repository.ExamSessionRepository;
import uz.pdp.online_university.repository.ExamSlotRepository;
import uz.pdp.online_university.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExamService {

    private static final int PASSING_SCORE = 70;

    private final ExamSlotRepository slotRepository;
    private final ExamSessionRepository sessionRepository;
    private final ApplicantProfileRepository profileRepository;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public Page<ExamSlotResponse> getAvailableSlots(Pageable pageable) {
        return slotRepository.findAvailableSlots(LocalDateTime.now(), pageable)
                .map(slot -> ExamSlotResponse.builder()
                        .id(slot.getId())
                        .dateTime(slot.getDateTime())
                        .remainingCapacity(slot.getRemainingCapacity())
                        .build());
    }

    @Transactional
    public void bookSlot(Long slotId, Long userId) {
        // 1. Validate Applicant
        ApplicantProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ApplicantProfile", "userId", userId));

        if (profile.getCurrentState() != ApplicantState.VERIFIED) {
            throw new IllegalStateException("Only verified applicants can book an exam slot. Current state: " + profile.getCurrentState());
        }

        // 2. Check for active session
        sessionRepository.findByUserIdAndStatus(userId, ExamSessionStatus.SCHEDULED)
                .ifPresent(s -> {
                    throw new IllegalStateException("Applicant already has a scheduled exam session at " + s.getSlot().getDateTime());
                });

        // 3. Find Slot
        ExamSlot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("ExamSlot", "id", slotId));

        if (slot.getRemainingCapacity() <= 0) {
            throw new IllegalStateException("Selected slot is full.");
        }

        if (slot.getDateTime().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Cannot book a slot in the past.");
        }

        // 4. Update Capacity
        slot.setRemainingCapacity(slot.getRemainingCapacity() - 1);
        slotRepository.save(slot);

        // 5. Create Session
        ExamSession session = ExamSession.builder()
                .user(profile.getUser())
                .slot(slot)
                .status(ExamSessionStatus.SCHEDULED)
                .build();
        sessionRepository.save(session);

        // 6. Update Applicant State
        profile.setCurrentState(ApplicantState.EXAM_SCHEDULED);
        profileRepository.save(profile);

        // 7. Notify
        notificationService.send(NotifyRequest.builder()
                .userId(userId)
                .templateKey(NotificationTemplateKey.EXAM_BOOKED)
                .variables(Map.of(
                        "dateTime", slot.getDateTime().toString()
                ))
                .build());

        log.info("Exam slot booked: userId={}, slotId={}, dateTime={}", userId, slotId, slot.getDateTime());
    }

    @Transactional
    public void submitResult(Long sessionId, SubmitExamResultRequest request) {
        ExamSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("ExamSession", "id", sessionId));

        if (session.getStatus() != ExamSessionStatus.SCHEDULED) {
            throw new IllegalStateException("Cannot submit result for a session that is not in SCHEDULED status.");
        }

        // 1. Update Session
        session.setScore(request.getScore());
        session.setSuspicious(request.isSuspicious());
        session.setRemarks(request.getRemarks());
        session.setStatus(ExamSessionStatus.COMPLETED);
        sessionRepository.save(session);

        // 2. Determine Outcome
        ApplicantProfile profile = profileRepository.findByUserId(session.getUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("ApplicantProfile", "userId", session.getUser().getId()));

        ApplicantState newState;
        if (request.isSuspicious()) {
            newState = ApplicantState.UNDER_REVIEW;
        } else if (request.getScore() >= PASSING_SCORE) {
            newState = ApplicantState.PASSED;
        } else {
            newState = ApplicantState.FAILED;
        }

        profile.setCurrentState(newState);
        profileRepository.save(profile);

        // 3. Notify
        notificationService.send(NotifyRequest.builder()
                .userId(session.getUser().getId())
                .templateKey(NotificationTemplateKey.EXAM_RESULT_PUBLISHED)
                .variables(Map.of(
                        "score", String.valueOf(request.getScore()),
                        "status", newState.name()
                ))
                .build());

        log.info("Exam result submitted: sessionId={}, userId={}, score={}, outcome={}", 
                sessionId, session.getUser().getId(), request.getScore(), newState);
    }
}
