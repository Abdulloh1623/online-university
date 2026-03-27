package uz.pdp.online_university.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.online_university.dto.request.CreateMaterialRequest;
import uz.pdp.online_university.dto.request.ReplaceMaterialRequest;
import uz.pdp.online_university.dto.request.UpdateMaterialRequest;
import uz.pdp.online_university.dto.response.LectureMaterialResponse;
import uz.pdp.online_university.dto.response.MaterialVersionResponse;
import uz.pdp.online_university.entity.*;
import uz.pdp.online_university.enums.AccessState;
import uz.pdp.online_university.enums.CourseStatus;
import uz.pdp.online_university.enums.RoleName;
import uz.pdp.online_university.exception.InvalidOperationException;
import uz.pdp.online_university.exception.ResourceNotFoundException;
import uz.pdp.online_university.repository.*;
import uz.pdp.online_university.security.AccessContext;
import uz.pdp.online_university.security.CurrentUser;
import uz.pdp.online_university.security.CustomUserDetails;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LectureMaterialServiceImpl implements LectureMaterialService {

    private final LectureMaterialRepository materialRepository;
    private final MaterialVersionRepository versionRepository;
    private final LectureRepository lectureRepository;
    private final ModuleRepository moduleRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final AccessContext accessContext;

    // ---- Upload (Major Change) ----

    @Override
    @Transactional
    public LectureMaterialResponse upload(Long lectureId, CreateMaterialRequest request) {
        CurrentUser currentUser = getCurrentUser();

        Lecture lecture = findLectureOrThrow(lectureId);
        Long courseId = getCourseIdByLecture(lecture);
        validateCourseAccess(courseId);

        LectureMaterial material = LectureMaterial.builder()
                .lectureId(lectureId)
                .type(request.getType())
                .title(request.getTitle().trim())
                .description(request.getDescription())
                .build();

        material = materialRepository.save(material);

        // First version is always a major change
        MaterialVersion version = MaterialVersion.builder()
                .materialId(material.getId())
                .storageKeyOrUrl(request.getStorageKeyOrUrl())
                .versionNumber(1)
                .majorChange(true)
                .uploadedBy(currentUser.getId())
                .uploadedAt(LocalDateTime.now())
                .build();

        version = versionRepository.save(version);

        // Adding new material is a major change — trigger reapproval if needed
        triggerCourseReapprovalIfNeeded(courseId);

        log.info("Material uploaded: '{}' (id={}, lectureId={}, type={}) by user {}",
                material.getTitle(), material.getId(), lectureId,
                material.getType(), currentUser.getEmail());

        return toResponse(material, version);
    }

    // ---- List by Lecture ----

    @Override
    @Transactional(readOnly = true)
    public List<LectureMaterialResponse> getByLectureId(Long lectureId) {
        Lecture lecture = findLectureOrThrow(lectureId);
        Long courseId = getCourseIdByLecture(lecture);
        validateCourseAccess(courseId);

        return materialRepository.findActiveByLectureId(lectureId)
                .stream()
                .map(m -> {
                    MaterialVersion latest = versionRepository
                            .findLatestByMaterialId(m.getId()).orElse(null);
                    return toResponse(m, latest);
                })
                .toList();
    }

    // ---- Minor Update (title/description only — NO course status impact) ----

    @Override
    @Transactional
    public LectureMaterialResponse update(Long materialId, UpdateMaterialRequest request) {
        CurrentUser currentUser = getCurrentUser();

        LectureMaterial material = findActiveMaterialOrThrow(materialId);
        Long courseId = getCourseIdByMaterial(material);
        validateCourseAccess(courseId);
        validateVersion(material, request.getVersion());

        if (request.getTitle() != null) {
            material.setTitle(request.getTitle().trim());
        }
        if (request.getDescription() != null) {
            material.setDescription(request.getDescription());
        }

        try {
            material = materialRepository.save(material);
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new InvalidOperationException(
                    "Material was updated by another user. Please refresh and try again.");
        }

        MaterialVersion latest = versionRepository
                .findLatestByMaterialId(materialId).orElse(null);

        log.info("Material updated (minor): '{}' (id={}) by user {}",
                material.getTitle(), materialId, currentUser.getEmail());

        return toResponse(material, latest);
    }

    // ---- Major Update — File Replacement ----

    @Override
    @Transactional
    public LectureMaterialResponse replace(Long materialId, ReplaceMaterialRequest request) {
        CurrentUser currentUser = getCurrentUser();

        LectureMaterial material = findActiveMaterialOrThrow(materialId);
        Long courseId = getCourseIdByMaterial(material);
        validateCourseAccess(courseId);
        validateVersion(material, request.getVersion());

        Integer maxVersion = versionRepository.findMaxVersionNumberByMaterialId(materialId);
        int nextVersion = (maxVersion == null ? 0 : maxVersion) + 1;

        // New version — always marked as major change
        MaterialVersion version = MaterialVersion.builder()
                .materialId(materialId)
                .storageKeyOrUrl(request.getStorageKeyOrUrl())
                .versionNumber(nextVersion)
                .majorChange(true)
                .uploadedBy(currentUser.getId())
                .uploadedAt(LocalDateTime.now())
                .build();

        version = versionRepository.save(version);

        // File replacement is a major change — trigger reapproval
        triggerCourseReapprovalIfNeeded(courseId);

        log.info("Material replaced (major): '{}' (id={}, newVersion={}) by user {}",
                material.getTitle(), materialId, nextVersion, currentUser.getEmail());

        return toResponse(material, version);
    }

    // ---- Soft Delete ----

    @Override
    @Transactional
    public void delete(Long materialId) {
        CurrentUser currentUser = getCurrentUser();

        LectureMaterial material = findActiveMaterialOrThrow(materialId);
        Long courseId = getCourseIdByMaterial(material);
        validateCourseAccess(courseId);

        material.setActive(false);
        materialRepository.save(material);

        log.info("Material soft-deleted: '{}' (id={}) by user {}",
                material.getTitle(), materialId, currentUser.getEmail());
    }

    // ---- Get Content URL (Debt Policy Enforced) ----

    @Override
    @Transactional(readOnly = true)
    public MaterialVersionResponse getContentUrl(Long materialId) {
        CurrentUser currentUser = getCurrentUser();

        LectureMaterial material = findActiveMaterialOrThrow(materialId);
        Long courseId = getCourseIdByMaterial(material);
        validateCourseAccess(courseId);

        // Debt policy: students blocked by debt can view the list but NOT download
        if (currentUser.hasRole(RoleName.STUDENT)) {
            User user = userRepository.findById(currentUser.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));

            if (user.getAccessState() == AccessState.BLOCKED_BY_DEBT) {
                throw new InvalidOperationException(
                        "Your access to material downloads is restricted due to outstanding debt. "
                                + "Please contact the finance department.");
            }
        }

        MaterialVersion latest = versionRepository.findLatestByMaterialId(materialId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "MaterialVersion", "materialId", materialId));

        log.debug("Content URL accessed for material {} (version {}) by user {}",
                materialId, latest.getVersionNumber(), currentUser.getEmail());

        return toVersionResponse(latest);
    }

    // =========================================================================
    // Course Reapproval Logic
    // =========================================================================

    private void triggerCourseReapprovalIfNeeded(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course", "id", courseId));

        if (course.getStatus() == CourseStatus.APPROVED
                || course.getStatus() == CourseStatus.PUBLISHED) {

            course.setStatus(CourseStatus.REAPPROVAL_REQUIRED);
            courseRepository.save(course);

            log.info("Course '{}' (id={}) status changed to REAPPROVAL_REQUIRED "
                            + "due to major material change",
                    course.getTitle(), course.getId());
        }
    }

    // =========================================================================
    // Navigation Helpers (Material → Lecture → Module → Course)
    // =========================================================================

    private Long getCourseIdByLecture(Lecture lecture) {
        return moduleRepository.findByIdNotDeleted(lecture.getModuleId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Module", "id", lecture.getModuleId()))
                .getCourseId();
    }

    private Long getCourseIdByMaterial(LectureMaterial material) {
        Lecture lecture = findLectureOrThrow(material.getLectureId());
        return getCourseIdByLecture(lecture);
    }

    // =========================================================================
    // Validation Helpers
    // =========================================================================

    private Lecture findLectureOrThrow(Long lectureId) {
        return lectureRepository.findById(lectureId)
                .orElseThrow(() -> new ResourceNotFoundException("Lecture", "id", lectureId));
    }

    private LectureMaterial findActiveMaterialOrThrow(Long id) {
        return materialRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LectureMaterial", "id", id));
    }

    private void validateCourseAccess(Long courseId) {
        if (!accessContext.canAccessCourse(courseId)) {
            throw new InvalidOperationException("You do not have access to this course");
        }
    }

    private void validateVersion(LectureMaterial material, Long requestVersion) {
        if (requestVersion != null && !requestVersion.equals(material.getVersion())) {
            throw new InvalidOperationException(
                    "Material was updated by another user. Please refresh and try again.");
        }
    }

    private CurrentUser getCurrentUser() {
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
        return new CurrentUser(userDetails);
    }

    // =========================================================================
    // Mapping Helpers
    // =========================================================================

    private LectureMaterialResponse toResponse(LectureMaterial material,
                                                MaterialVersion latestVersion) {
        return LectureMaterialResponse.builder()
                .id(material.getId())
                .lectureId(material.getLectureId())
                .type(material.getType())
                .title(material.getTitle())
                .description(material.getDescription())
                .active(material.isActive())
                .version(material.getVersion())
                .latestVersion(latestVersion != null ? toVersionResponse(latestVersion) : null)
                .createdAt(material.getCreatedAt())
                .updatedAt(material.getUpdatedAt())
                .build();
    }

    private MaterialVersionResponse toVersionResponse(MaterialVersion version) {
        return MaterialVersionResponse.builder()
                .id(version.getId())
                .materialId(version.getMaterialId())
                .storageKeyOrUrl(version.getStorageKeyOrUrl())
                .versionNumber(version.getVersionNumber())
                .majorChange(version.isMajorChange())
                .uploadedBy(version.getUploadedBy())
                .uploadedAt(version.getUploadedAt())
                .build();
    }
}
