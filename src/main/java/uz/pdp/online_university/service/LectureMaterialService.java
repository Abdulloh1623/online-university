package uz.pdp.online_university.service;

import uz.pdp.online_university.dto.request.CreateMaterialRequest;
import uz.pdp.online_university.dto.request.ReplaceMaterialRequest;
import uz.pdp.online_university.dto.request.UpdateMaterialRequest;
import uz.pdp.online_university.dto.response.LectureMaterialResponse;
import uz.pdp.online_university.dto.response.MaterialVersionResponse;

import java.util.List;

public interface LectureMaterialService {

    LectureMaterialResponse upload(Long lectureId, CreateMaterialRequest request);

    List<LectureMaterialResponse> getByLectureId(Long lectureId);

    LectureMaterialResponse update(Long materialId, UpdateMaterialRequest request);

    LectureMaterialResponse replace(Long materialId, ReplaceMaterialRequest request);

    void delete(Long materialId);

    MaterialVersionResponse getContentUrl(Long materialId);
}
