package uz.pdp.online_university.service;

import org.springframework.data.domain.Pageable;
import uz.pdp.online_university.dto.request.CreateLectureRequest;
import uz.pdp.online_university.dto.request.UpdateLectureRequest;
import uz.pdp.online_university.dto.response.LectureResponse;
import uz.pdp.online_university.dto.response.PagedResponse;

import java.util.List;

public interface LectureService {

    LectureResponse create(Long courseId, Long moduleId, CreateLectureRequest request);

    List<LectureResponse> getAllByModuleId(Long courseId, Long moduleId);

    PagedResponse<LectureResponse> getAllByModuleIdPaged(Long courseId, Long moduleId, Pageable pageable);

    LectureResponse getById(Long courseId, Long moduleId, Long lectureId);

    LectureResponse update(Long courseId, Long moduleId, Long lectureId, UpdateLectureRequest request);

    void delete(Long courseId, Long moduleId, Long lectureId);
}
