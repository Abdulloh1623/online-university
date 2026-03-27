package uz.pdp.online_university.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.pdp.online_university.entity.ExamResult;
import uz.pdp.online_university.repository.ExamResultRepository;

import java.util.List;

@RestController
@RequestMapping("/api/v1/exams/results")
@RequiredArgsConstructor
@Tag(name = "Exam Result Management", description = "Endpoints for retrieving and auditing student exam results.")
public class ExamResultController {

    private final ExamResultRepository resultRepository;

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ACADEMIC_DEPARTMENT', 'TEACHER') or #studentId == principal.id")
    @Operation(summary = "Get student exam results", description = "Retrieves all processed exam results for a specific student.")
    public ResponseEntity<List<ExamResult>> getStudentResults(@PathVariable Long studentId) {
        return ResponseEntity.ok(resultRepository.findByStudentId(studentId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ACADEMIC_DEPARTMENT', 'TEACHER')")
    @Operation(summary = "Get exam result details", description = "Retrieves detailed information about a specific exam result.")
    public ResponseEntity<ExamResult> getResult(@PathVariable Long id) {
        return resultRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
