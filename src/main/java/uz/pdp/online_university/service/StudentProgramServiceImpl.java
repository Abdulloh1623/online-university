package uz.pdp.online_university.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.online_university.dto.request.ChangeProgramRequest;
import uz.pdp.online_university.dto.response.ProgramResponse;
import uz.pdp.online_university.entity.AuditLog;
import uz.pdp.online_university.entity.Program;
import uz.pdp.online_university.entity.StudentProgram;
import uz.pdp.online_university.enums.AuditAction;
import uz.pdp.online_university.enums.AuditSource;
import uz.pdp.online_university.enums.StudentProgramStatus;
import uz.pdp.online_university.exception.ResourceNotFoundException;
import uz.pdp.online_university.repository.AuditLogRepository;
import uz.pdp.online_university.repository.ProgramRepository;
import uz.pdp.online_university.repository.StudentProgramRepository;
import uz.pdp.online_university.security.CurrentUser;

import java.time.Instant;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentProgramServiceImpl implements StudentProgramService {

    private final ProgramRepository programRepository;
    private final StudentProgramRepository studentProgramRepository;
    private final AuditLogRepository auditLogRepository;
    private final UserService userService;

    @Override
    @Transactional(readOnly = true)
    public ProgramResponse getStudentProgram(Long studentId) {
        StudentProgram studentProgram = studentProgramRepository
                .findFirstByStudentIdAndStatusOrderByCreatedAtDesc(studentId, StudentProgramStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("StudentProgram", "studentId", studentId));

        Program program = programRepository.findById(studentProgram.getProgramId())
                .orElseThrow(() -> new ResourceNotFoundException("Program", "id", studentProgram.getProgramId()));

        return mapToResponse(program);
    }

    @Override
    @Transactional
    public void changeProgram(Long studentId, ChangeProgramRequest request) {
        CurrentUser currentUser = userService.getCurrentUser();

        // 1. Verify new program exists
        programRepository.findById(request.getNewProgramId())
                .orElseThrow(() -> new ResourceNotFoundException("Program", "id", request.getNewProgramId()));

        // 2. Deactivate current program if exists
        Optional<StudentProgram> currentActive = studentProgramRepository
                .findFirstByStudentIdAndStatusOrderByCreatedAtDesc(studentId, StudentProgramStatus.ACTIVE);

        String beforeSnapshot = null;
        if (currentActive.isPresent()) {
            StudentProgram current = currentActive.get();
            beforeSnapshot = String.format("{\"programId\":%d, \"status\":\"%s\"}", current.getProgramId(), current.getStatus());
            current.setStatus(StudentProgramStatus.CHANGED);
            studentProgramRepository.save(current);
        }

        // 3. Create new student program binding
        StudentProgram newBinding = StudentProgram.builder()
                .studentId(studentId)
                .programId(request.getNewProgramId())
                .status(StudentProgramStatus.ACTIVE)
                .joinedAt(Instant.now())
                .changedBy(currentUser.getId())
                .changeReason(request.getReason())
                .build();

        studentProgramRepository.save(newBinding);

        // 4. Audit Log
        String afterSnapshot = String.format("{\"programId\":%d, \"status\":\"%s\", \"reason\":\"%s\"}",
                newBinding.getProgramId(), newBinding.getStatus(), request.getReason());

        AuditLog auditLog = AuditLog.builder()
                .actorId(currentUser.getId())
                .actorRoles(String.join(",", currentUser.getRoles().stream().map(Enum::name).toList()))
                .entityType("StudentProgram")
                .entityId(studentId.toString())
                .action(AuditAction.UPDATE)
                .beforeSnapshot(beforeSnapshot)
                .afterSnapshot(afterSnapshot)
                .source(AuditSource.API)
                .timestamp(Instant.now())
                .build();

        auditLogRepository.save(auditLog);

        log.info("Student {} program changed to {} by user {}. Reason: {}",
                studentId, request.getNewProgramId(), currentUser.getId(), request.getReason());
    }

    private ProgramResponse mapToResponse(Program program) {
        return ProgramResponse.builder()
                .id(program.getId())
                .name(program.getName())
                .description(program.getDescription())
                .language(program.getLanguage())
                .durationMonths(program.getDurationMonths())
                .creditsRequired(program.getCreditsRequired())
                .status(program.getStatus())
                .build();
    }
}
