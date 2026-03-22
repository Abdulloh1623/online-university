package uz.pdp.online_university.service;

import uz.pdp.online_university.dto.request.ChangeProgramRequest;
import uz.pdp.online_university.dto.response.ProgramResponse;

public interface StudentProgramService {
    ProgramResponse getStudentProgram(Long studentId);
    void changeProgram(Long studentId, ChangeProgramRequest request);
}
