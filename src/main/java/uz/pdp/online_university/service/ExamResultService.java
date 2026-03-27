package uz.pdp.online_university.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.online_university.entity.ExamResult;
import uz.pdp.online_university.entity.ExamSession;
import uz.pdp.online_university.entity.StudentGrade;
import uz.pdp.online_university.enums.ExamResultStatus;
import uz.pdp.online_university.enums.GradeStatus;
import uz.pdp.online_university.enums.PolicyKey;
import uz.pdp.online_university.repository.ExamResultRepository;
import uz.pdp.online_university.repository.StudentGradeRepository;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExamResultService {

    private final ExamResultRepository resultRepository;
    private final StudentGradeRepository gradeRepository;
    private final PolicyService policyService;

    @Transactional
    public ExamResult processResult(ExamSession session, Integer score, Integer maxScore) {
        String thresholdStr = policyService.getLatest(PolicyKey.EXAM_PASS_THRESHOLD).getValueJson();
        int threshold = Integer.parseInt(thresholdStr);

        ExamResultStatus status = (score * 100 / maxScore >= threshold) ? ExamResultStatus.PASSED : ExamResultStatus.FAILED;

        ExamResult result = ExamResult.builder()
                .examSession(session)
                .studentId(session.getUser().getId())
                .courseId(session.getCourseId())
                .score(score)
                .maxScore(maxScore)
                .passThreshold(threshold)
                .attemptNumber(session.getAttemptNumber())
                .status(status)
                .resultDate(LocalDateTime.now())
                .isFinal(true)
                .build();

        result = resultRepository.save(result);
        log.info("Exam result processed: sessionId={}, score={}, status={}", session.getExamSessionId(), score, status);

        updateGradebook(result);

        return result;
    }

    private void updateGradebook(ExamResult result) {
        if (result.getCourseId() == null) return; // Admission exams might not have courseId yet

        StudentGrade grade = gradeRepository.findByStudentIdAndCourseId(result.getStudentId(), result.getCourseId())
                .orElse(StudentGrade.builder()
                        .studentId(result.getStudentId())
                        .courseId(result.getCourseId())
                        .status(GradeStatus.IN_PROGRESS)
                        .build());

        // Simple logic: if new score is better or first attempt, update grade
        if (grade.getFinalScore() == null || result.getScore() > grade.getFinalScore()) {
            grade.setFinalScore(result.getScore());
            grade.setGradeLetter(calculateGradeLetter(result.getScore(), result.getMaxScore()));
            if (result.getStatus() == ExamResultStatus.PASSED) {
                grade.setStatus(GradeStatus.COMPLETED);
            }
            gradeRepository.save(grade);
        }
    }

    private String calculateGradeLetter(int score, int maxScore) {
        double percentage = (double) score * 100 / maxScore;
        if (percentage >= 90) return "A";
        if (percentage >= 80) return "B";
        if (percentage >= 70) return "C";
        if (percentage >= 60) return "D";
        return "F";
    }
}
