package uz.pdp.online_university.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.pdp.online_university.dto.request.ChangeProgramRequest;
import uz.pdp.online_university.dto.response.ProgramResponse;
import uz.pdp.online_university.service.StudentProgramService;
import uz.pdp.online_university.service.UserService;
import uz.pdp.online_university.annotation.Auditable;
import uz.pdp.online_university.enums.AuditAction;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Student Program Management", description = "APIs for viewing and managing student academic programs")
public class StudentProgramController {

    private final StudentProgramService studentProgramService;
    private final UserService userService;

    @Operation(summary = "Get current student's academic program (Student)")
    @GetMapping("/student/me/program")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ProgramResponse> getMyProgram() {
        Long studentId = userService.getCurrentUser().getId();
        return ResponseEntity.ok(studentProgramService.getStudentProgram(studentId));
    }

    @Operation(summary = "Change a student's academic program (Academic Dept)")
    @PutMapping("/academic-dept/student/{studentId}/program")
    @PreAuthorize("hasRole('ACADEMIC_DEPARTMENT')")
    @Auditable(entityType = "StudentProgram", action = AuditAction.UPDATE, entityIdExpression = "#studentId")
    public ResponseEntity<Void> changeStudentProgram(
            @PathVariable Long studentId,
            @Valid @RequestBody ChangeProgramRequest request) {
        studentProgramService.changeProgram(studentId, request);
        return ResponseEntity.ok().build();
    }
}
