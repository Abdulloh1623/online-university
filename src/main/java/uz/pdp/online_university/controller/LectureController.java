package uz.pdp.online_university.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.pdp.online_university.dto.request.CreateLectureRequest;
import uz.pdp.online_university.dto.request.UpdateLectureRequest;
import uz.pdp.online_university.dto.response.LectureResponse;
import uz.pdp.online_university.dto.response.PagedResponse;
import uz.pdp.online_university.security.abac.CheckCourseAccess;
import uz.pdp.online_university.service.LectureService;

import java.util.List;

@RestController
@RequestMapping("/api/courses/{courseId}/modules/{moduleId}/lectures")
@RequiredArgsConstructor
public class LectureController {

    private final LectureService lectureService;

    @PostMapping
    @PreAuthorize("hasAuthority('lecture.create')")
    @CheckCourseAccess(paramName = "courseId")
    public ResponseEntity<LectureResponse> create(
            @PathVariable Long courseId,
            @PathVariable Long moduleId,
            @Valid @RequestBody CreateLectureRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(lectureService.create(courseId, moduleId, request));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('lecture.read')")
    @CheckCourseAccess(paramName = "courseId")
    public ResponseEntity<List<LectureResponse>> getAll(
            @PathVariable Long courseId,
            @PathVariable Long moduleId) {

        return ResponseEntity.ok(lectureService.getAllByModuleId(courseId, moduleId));
    }

    @GetMapping("/paged")
    @PreAuthorize("hasAuthority('lecture.read')")
    @CheckCourseAccess(paramName = "courseId")
    public ResponseEntity<PagedResponse<LectureResponse>> getAllPaged(
            @PathVariable Long courseId,
            @PathVariable Long moduleId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "orderIndex") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return ResponseEntity.ok(lectureService.getAllByModuleIdPaged(courseId, moduleId, pageable));
    }

    @GetMapping("/{lectureId}")
    @PreAuthorize("hasAuthority('lecture.read')")
    @CheckCourseAccess(paramName = "courseId")
    public ResponseEntity<LectureResponse> getById(
            @PathVariable Long courseId,
            @PathVariable Long moduleId,
            @PathVariable Long lectureId) {

        return ResponseEntity.ok(lectureService.getById(courseId, moduleId, lectureId));
    }

    @PatchMapping("/{lectureId}")
    @PreAuthorize("hasAuthority('lecture.update')")
    @CheckCourseAccess(paramName = "courseId")
    public ResponseEntity<LectureResponse> update(
            @PathVariable Long courseId,
            @PathVariable Long moduleId,
            @PathVariable Long lectureId,
            @Valid @RequestBody UpdateLectureRequest request) {

        return ResponseEntity.ok(lectureService.update(courseId, moduleId, lectureId, request));
    }

    @DeleteMapping("/{lectureId}")
    @PreAuthorize("hasAuthority('lecture.delete')")
    @CheckCourseAccess(paramName = "courseId")
    public ResponseEntity<Void> delete(
            @PathVariable Long courseId,
            @PathVariable Long moduleId,
            @PathVariable Long lectureId) {

        lectureService.delete(courseId, moduleId, lectureId);
        return ResponseEntity.noContent().build();
    }
}
