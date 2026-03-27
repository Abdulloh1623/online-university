package uz.pdp.online_university.security.abac;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import uz.pdp.online_university.entity.Lecture;
import uz.pdp.online_university.entity.Module;
import uz.pdp.online_university.exception.ResourceNotFoundException;
import uz.pdp.online_university.repository.LectureRepository;
import uz.pdp.online_university.repository.ModuleRepository;

/**
 * Production implementation of LectureCourseResolver.
 * Resolves Lecture → Module → Course ownership chain.
 *
 * <p>Named "lectureCourseResolverImpl" so that it takes precedence
 * over DefaultLectureCourseResolver which is annotated with
 * {@code @ConditionalOnMissingBean(name = "lectureCourseResolverImpl")}.
 */
@Component("lectureCourseResolverImpl")
@RequiredArgsConstructor
public class LectureCourseResolverImpl implements LectureCourseResolver {

    private final LectureRepository lectureRepository;
    private final ModuleRepository moduleRepository;

    @Override
    public Long getCourseIdByLectureId(Long lectureId) {
        Lecture lecture = lectureRepository.findById(lectureId)
                .orElseThrow(() -> new ResourceNotFoundException("Lecture", "id", lectureId));

        Module module = moduleRepository.findByIdNotDeleted(lecture.getModuleId())
                .orElseThrow(() -> new ResourceNotFoundException("Module", "id", lecture.getModuleId()));

        return module.getCourseId();
    }
}
