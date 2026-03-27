package uz.pdp.online_university.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.online_university.entity.AqadDecision;
import uz.pdp.online_university.entity.Course;
import uz.pdp.online_university.enums.CourseStatus;
import uz.pdp.online_university.repository.AqadDecisionRepository;
import uz.pdp.online_university.repository.CourseRepository;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AqadDecisionScheduler {

    private final CourseRepository courseRepository;
    private final AqadDecisionRepository aqadDecisionRepository;

    /**
     * Runs daily at midnight to check for conditionally approved courses
     * whose deadline has passed without publishing/fixing.
     * Transitions them to REAPPROVAL_REQUIRED.
     */
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void processExpiredConditionalApprovals() {
        log.info("Running scheduled check for expired conditional approvals...");

        // Note: For a large dataset, a custom query in repository is better,
        // but for now we fetch courses by status and check decision deadline.
        List<Course> conditionalCourses = courseRepository.findAll().stream()
                .filter(c -> c.getStatus() == CourseStatus.CONDITIONALLY_APPROVED)
                .toList();
        
        int updatedCount = 0;
        for (Course course : conditionalCourses) {
            // Find the most recent decision
            aqadDecisionRepository.findAll().stream()
                    .filter(d -> d.getReview().getCourse().getId().equals(course.getId()))
                    .max((d1, d2) -> d1.getCreatedAt().compareTo(d2.getCreatedAt()))
                    .ifPresent(latestDecision -> {
                        if (latestDecision.getDeadline() != null && latestDecision.getDeadline().isBefore(LocalDateTime.now())) {
                            log.info("Course '{}' (id={}) missed condition deadline. Marking REAPPROVAL_REQUIRED.", course.getTitle(), course.getId());
                            course.setStatus(CourseStatus.REAPPROVAL_REQUIRED);
                            courseRepository.save(course);
                        }
                    });
            updatedCount++;
        }

        log.info("Finished checking expired conditional approvals. Processed {} courses.", updatedCount);
    }
}
