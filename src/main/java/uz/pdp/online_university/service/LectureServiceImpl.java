package uz.pdp.online_university.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.online_university.dto.request.CreateLectureRequest;
import uz.pdp.online_university.dto.request.UpdateLectureRequest;
import uz.pdp.online_university.dto.response.LectureResponse;
import uz.pdp.online_university.dto.response.PagedResponse;
import uz.pdp.online_university.entity.Lecture;
import uz.pdp.online_university.exception.InvalidOperationException;
import uz.pdp.online_university.exception.ResourceNotFoundException;
import uz.pdp.online_university.repository.LectureRepository;
import uz.pdp.online_university.repository.ModuleRepository;
import uz.pdp.online_university.security.AccessContext;
import uz.pdp.online_university.security.CurrentUser;
import uz.pdp.online_university.security.CustomUserDetails;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LectureServiceImpl implements LectureService {

    private final LectureRepository lectureRepository;
    private final ModuleRepository moduleRepository;
    private final AccessContext accessContext;

    // ---- Create ----

    @Override
    @Transactional
    public LectureResponse create(Long courseId, Long moduleId, CreateLectureRequest request) {
        CurrentUser currentUser = getCurrentUser();
        validateCourseAccess(courseId);
        validateModuleBelongsToCourse(moduleId, courseId);

        Integer maxOrder = lectureRepository.findMaxOrderIndexByModuleId(moduleId);
        Integer nextOrder = (maxOrder == null ? 0 : maxOrder) + 1;

        Lecture lecture = Lecture.builder()
                .moduleId(moduleId)
                .title(request.getTitle().trim())
                .description(request.getDescription())
                .orderIndex(nextOrder)
                .build();

        lecture = lectureRepository.save(lecture);

        log.info("Lecture created: '{}' (id={}, moduleId={}, order={}) by user {}",
                lecture.getTitle(), lecture.getId(), moduleId, nextOrder, currentUser.getEmail());

        return toResponse(lecture);
    }

    // ---- Get All (list) ----

    @Override
    @Transactional(readOnly = true)
    public List<LectureResponse> getAllByModuleId(Long courseId, Long moduleId) {
        validateCourseAccess(courseId);
        validateModuleBelongsToCourse(moduleId, courseId);

        return lectureRepository.findByModuleIdOrderByIndex(moduleId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ---- Get All (paged) ----

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<LectureResponse> getAllByModuleIdPaged(Long courseId, Long moduleId, Pageable pageable) {
        validateCourseAccess(courseId);
        validateModuleBelongsToCourse(moduleId, courseId);

        Page<LectureResponse> page = lectureRepository.findByModuleIdPagedOrderByIndex(moduleId, pageable)
                .map(this::toResponse);

        return PagedResponse.of(page);
    }

    // ---- Get By ID ----

    @Override
    @Transactional(readOnly = true)
    public LectureResponse getById(Long courseId, Long moduleId, Long lectureId) {
        validateCourseAccess(courseId);
        validateModuleBelongsToCourse(moduleId, courseId);

        Lecture lecture = lectureRepository.findByIdAndModuleId(lectureId, moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Lecture", "id", lectureId));

        return toResponse(lecture);
    }

    // ---- Update ----

    @Override
    @Transactional
    public LectureResponse update(Long courseId, Long moduleId, Long lectureId, UpdateLectureRequest request) {
        CurrentUser currentUser = getCurrentUser();
        validateCourseAccess(courseId);
        validateModuleBelongsToCourse(moduleId, courseId);

        Lecture lecture = lectureRepository.findByIdAndModuleId(lectureId, moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Lecture", "id", lectureId));

        validateVersion(lecture, request.getVersion());

        if (request.getTitle() != null) {
            lecture.setTitle(request.getTitle().trim());
        }
        if (request.getDescription() != null) {
            lecture.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            lecture.setStatus(request.getStatus());
        }

        try {
            lecture = lectureRepository.save(lecture);
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new InvalidOperationException(
                    "Lecture was updated by another user. Please refresh and try again.");
        }

        log.info("Lecture updated: '{}' (id={}, moduleId={}) by user {}",
                lecture.getTitle(), lecture.getId(), moduleId, currentUser.getEmail());

        return toResponse(lecture);
    }

    // ---- Delete ----

    @Override
    @Transactional
    public void delete(Long courseId, Long moduleId, Long lectureId) {
        CurrentUser currentUser = getCurrentUser();
        validateCourseAccess(courseId);
        validateModuleBelongsToCourse(moduleId, courseId);

        Lecture lecture = lectureRepository.findByIdAndModuleId(lectureId, moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Lecture", "id", lectureId));

        lectureRepository.delete(lecture);

        log.info("Lecture deleted: '{}' (id={}, moduleId={}) by user {}",
                lecture.getTitle(), lecture.getId(), moduleId, currentUser.getEmail());
    }

    // =========================================================================
    // Validation + Helper Methods
    // =========================================================================

    private void validateCourseAccess(Long courseId) {
        if (!accessContext.canAccessCourse(courseId)) {
            throw new InvalidOperationException("You do not have access to this course");
        }
    }

    private void validateModuleBelongsToCourse(Long moduleId, Long courseId) {
        moduleRepository.findByIdAndCourseIdNotDeleted(moduleId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Module", "id", moduleId));
    }

    private void validateVersion(Lecture lecture, Long requestVersion) {
        if (requestVersion != null && !requestVersion.equals(lecture.getVersion())) {
            throw new InvalidOperationException(
                    "Lecture was updated by another user. Please refresh and try again.");
        }
    }

    private CurrentUser getCurrentUser() {
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
        return new CurrentUser(userDetails);
    }

    private LectureResponse toResponse(Lecture lecture) {
        return LectureResponse.builder()
                .id(lecture.getId())
                .moduleId(lecture.getModuleId())
                .title(lecture.getTitle())
                .description(lecture.getDescription())
                .orderIndex(lecture.getOrderIndex())
                .status(lecture.getStatus())
                .version(lecture.getVersion())
                .createdAt(lecture.getCreatedAt())
                .updatedAt(lecture.getUpdatedAt())
                .build();
    }
}
