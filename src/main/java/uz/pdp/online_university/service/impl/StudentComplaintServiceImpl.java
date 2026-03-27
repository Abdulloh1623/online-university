package uz.pdp.online_university.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.online_university.dto.request.CreateComplaintRequest;
import uz.pdp.online_university.dto.request.UpdateComplaintStatusRequest;
import uz.pdp.online_university.dto.response.ComplaintDto;
import uz.pdp.online_university.dto.response.PagedResponse;
import uz.pdp.online_university.entity.ComplaintHistory;
import uz.pdp.online_university.entity.Course;
import uz.pdp.online_university.entity.StudentComplaint;
import uz.pdp.online_university.entity.User;
import uz.pdp.online_university.enums.ComplaintStatus;
import uz.pdp.online_university.exception.ResourceNotFoundException;
import uz.pdp.online_university.repository.ComplaintHistoryRepository;
import uz.pdp.online_university.repository.CourseRepository;
import uz.pdp.online_university.repository.StudentComplaintRepository;
import uz.pdp.online_university.security.AccessContext;
import uz.pdp.online_university.service.StudentComplaintService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentComplaintServiceImpl implements StudentComplaintService {

    private final StudentComplaintRepository studentComplaintRepository;
    private final ComplaintHistoryRepository complaintHistoryRepository;
    private final CourseRepository courseRepository;
    private final AccessContext accessContext;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public ComplaintDto createComplaint(CreateComplaintRequest request, User student) {
        // Validation: Requires enrollment
        Set<Long> enrolledCourseIds = accessContext.getAccessibleCourseIds();
        if (enrolledCourseIds == null || !enrolledCourseIds.contains(request.getCourseId())) {
            throw new IllegalArgumentException("Student is not enrolled in this course");
        }

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course", "id", request.getCourseId()));

        // Rate limiting: max 5 per day
        long recentComplaintsCount = studentComplaintRepository.countByStudentIdAndCreatedAtAfter(
                student.getId(), LocalDateTime.now().minusDays(1));

        if (recentComplaintsCount >= 5) {
            throw new IllegalArgumentException("Rate limit exceeded: Maximum 5 complaints allowed per day");
        }

        String attachmentsJson = null;
        if (request.getAttachments() != null && !request.getAttachments().isEmpty()) {
            try {
                attachmentsJson = objectMapper.writeValueAsString(request.getAttachments());
            } catch (JsonProcessingException e) {
                log.error("Failed to parse attachments", e);
                throw new RuntimeException("Failed to save attachments");
            }
        }

        StudentComplaint complaint = StudentComplaint.builder()
                .student(student)
                .course(course)
                .lectureId(request.getLectureId())
                .category(request.getCategory())
                .description(request.getDescription())
                .status(ComplaintStatus.SUBMITTED)
                .isAnonymous(request.isAnonymous())
                .attachmentsJson(attachmentsJson)
                .build();

        StudentComplaint savedComplaint = studentComplaintRepository.save(complaint);
        log.info("Complaint created (id={}) by student (id={})", savedComplaint.getId(), student.getId());

        return toDto(savedComplaint, false);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ComplaintDto> getMyComplaints(User student, Pageable pageable) {
        Page<ComplaintDto> page = studentComplaintRepository.findByStudentId(student.getId(), pageable)
                .map(c -> toDto(c, false));
        return PagedResponse.of(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ComplaintDto> getAllComplaints(Pageable pageable) {
        Page<ComplaintDto> page = studentComplaintRepository.findAll(pageable)
                .map(c -> toDto(c, true));
        return PagedResponse.of(page);
    }

    @Override
    @Transactional
    public ComplaintDto updateComplaintStatus(Long id, UpdateComplaintStatusRequest request, User reviewer) {
        StudentComplaint complaint = studentComplaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint", "id", id));

        ComplaintStatus oldStatus = complaint.getStatus();
        complaint.setStatus(request.getStatus());

        if (request.getNotes() != null && !request.getNotes().isBlank()) {
            complaint.setResolutionNotes(request.getNotes());
        }

        StudentComplaint savedComplaint = studentComplaintRepository.save(complaint);

        ComplaintHistory history = ComplaintHistory.builder()
                .complaint(savedComplaint)
                .oldStatus(oldStatus)
                .newStatus(request.getStatus())
                .changedBy(reviewer)
                .notes(request.getNotes())
                .build();
        complaintHistoryRepository.save(history);

        log.info("Complaint (id={}) status updated to {} by user (id={})", savedComplaint.getId(), request.getStatus(), reviewer.getId());

        if (request.getStatus() == ComplaintStatus.RESOLVED || request.getStatus() == ComplaintStatus.REJECTED) {
            // Mock Notification
            log.info("NOTIFICATION sent to student (id={}): Complaint (id={}) has been {}", 
                    complaint.getStudent().getId(), complaint.getId(), request.getStatus());
        }

        return toDto(savedComplaint, true);
    }

    private ComplaintDto toDto(StudentComplaint complaint, boolean isAdminOrAqad) {
        List<String> attachments = null;
        if (complaint.getAttachmentsJson() != null) {
            try {
                attachments = objectMapper.readValue(complaint.getAttachmentsJson(), objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
            } catch (JsonProcessingException e) {
                log.warn("Failed to parse attachments for complaint {}", complaint.getId());
            }
        }

        boolean showStudentInfo = !complaint.isAnonymous() || isAdminOrAqad;

        return ComplaintDto.builder()
                .id(complaint.getId())
                .studentId(showStudentInfo ? complaint.getStudent().getId() : null)
                .studentName(showStudentInfo ? complaint.getStudent().getFirstName() + " " + complaint.getStudent().getLastName() : "Anonymous")
                .courseId(complaint.getCourse().getId())
                .courseTitle(complaint.getCourse().getTitle())
                .lectureId(complaint.getLectureId())
                .category(complaint.getCategory())
                .description(complaint.getDescription())
                .status(complaint.getStatus())
                .isAnonymous(complaint.isAnonymous())
                .attachments(attachments)
                .resolutionNotes(complaint.getResolutionNotes())
                .createdAt(complaint.getCreatedAt())
                .updatedAt(complaint.getUpdatedAt())
                .build();
    }
}
