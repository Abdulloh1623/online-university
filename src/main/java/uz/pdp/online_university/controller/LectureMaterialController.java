package uz.pdp.online_university.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.pdp.online_university.annotation.Auditable;
import uz.pdp.online_university.dto.request.CreateMaterialRequest;
import uz.pdp.online_university.dto.request.ReplaceMaterialRequest;
import uz.pdp.online_university.dto.request.UpdateMaterialRequest;
import uz.pdp.online_university.dto.response.LectureMaterialResponse;
import uz.pdp.online_university.dto.response.MaterialVersionResponse;
import uz.pdp.online_university.enums.AuditAction;
import uz.pdp.online_university.security.abac.CheckLectureAccess;
import uz.pdp.online_university.service.LectureMaterialService;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class LectureMaterialController {

    private final LectureMaterialService materialService;

    @PostMapping("/lectures/{lectureId}/materials")
    @PreAuthorize("hasAuthority('material.upload')")
    @CheckLectureAccess(paramName = "lectureId")
    @Auditable(entityType = "LectureMaterial", action = AuditAction.CREATE,
            entityIdExpression = "#result.id")
    public ResponseEntity<LectureMaterialResponse> upload(
            @PathVariable Long lectureId,
            @Valid @RequestBody CreateMaterialRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(materialService.upload(lectureId, request));
    }

    @GetMapping("/lectures/{lectureId}/materials")
    @PreAuthorize("hasAuthority('material.read')")
    @CheckLectureAccess(paramName = "lectureId")
    public ResponseEntity<List<LectureMaterialResponse>> getByLectureId(
            @PathVariable Long lectureId) {

        return ResponseEntity.ok(materialService.getByLectureId(lectureId));
    }

    @PatchMapping("/materials/{id}")
    @PreAuthorize("hasAuthority('material.update')")
    @Auditable(entityType = "LectureMaterial", action = AuditAction.UPDATE,
            entityIdExpression = "#id")
    public ResponseEntity<LectureMaterialResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMaterialRequest request) {

        return ResponseEntity.ok(materialService.update(id, request));
    }

    @PostMapping("/materials/{id}/replace")
    @PreAuthorize("hasAuthority('material.upload')")
    @Auditable(entityType = "LectureMaterial", action = AuditAction.UPDATE,
            entityIdExpression = "#id")
    public ResponseEntity<LectureMaterialResponse> replace(
            @PathVariable Long id,
            @Valid @RequestBody ReplaceMaterialRequest request) {

        return ResponseEntity.ok(materialService.replace(id, request));
    }

    @DeleteMapping("/materials/{id}")
    @PreAuthorize("hasAuthority('material.delete')")
    @Auditable(entityType = "LectureMaterial", action = AuditAction.DELETE,
            entityIdExpression = "#id")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        materialService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/materials/{id}/content")
    @PreAuthorize("hasAuthority('material.read')")
    public ResponseEntity<MaterialVersionResponse> getContent(@PathVariable Long id) {

        return ResponseEntity.ok(materialService.getContentUrl(id));
    }
}
