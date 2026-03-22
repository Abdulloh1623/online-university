package uz.pdp.online_university.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.online_university.dto.request.CreateExamSlotRequest;
import uz.pdp.online_university.dto.request.UpdateExamSlotRequest;
import uz.pdp.online_university.dto.response.ExamSlotResponse;
import uz.pdp.online_university.entity.ExamSlot;
import uz.pdp.online_university.exception.ResourceNotFoundException;
import uz.pdp.online_university.repository.ExamSessionRepository;
import uz.pdp.online_university.repository.ExamSlotRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExamSlotService {

    private final ExamSlotRepository slotRepository;
    private final ExamSessionRepository sessionRepository;

    @Transactional
    public ExamSlotResponse createSlot(CreateExamSlotRequest request) {
        ExamSlot slot = ExamSlot.builder()
                .dateTime(request.getDateTime())
                .totalCapacity(request.getTotalCapacity())
                .remainingCapacity(request.getTotalCapacity())
                .build();

        slot = slotRepository.save(slot);
        log.info("Created exam slot: id={}, dateTime={}, capacity={}", slot.getId(), slot.getDateTime(), slot.getTotalCapacity());
        return mapToResponse(slot);
    }

    @Transactional(readOnly = true)
    public List<ExamSlotResponse> getAllSlots() {
        return slotRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<ExamSlotResponse> getAvailableSlots(Pageable pageable) {
        return slotRepository.findAvailableSlots(LocalDateTime.now(), pageable)
                .map(this::mapToResponse);
    }

    @Transactional
    public ExamSlotResponse updateSlot(Long id, UpdateExamSlotRequest request) {
        ExamSlot slot = slotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ExamSlot", "id", id));

        if (request.getDateTime() != null) {
            slot.setDateTime(request.getDateTime());
        }

        if (request.getTotalCapacity() != null) {
            int usedCapacity = slot.getTotalCapacity() - slot.getRemainingCapacity();
            if (request.getTotalCapacity() < usedCapacity) {
                throw new IllegalArgumentException("New capacity cannot be less than already booked sessions (" + usedCapacity + ")");
            }
            slot.setTotalCapacity(request.getTotalCapacity());
            slot.setRemainingCapacity(request.getTotalCapacity() - usedCapacity);
        }

        slot = slotRepository.save(slot);
        log.info("Updated exam slot: id={}", id);
        return mapToResponse(slot);
    }

    @Transactional
    public void deleteSlot(Long id) {
        if (sessionRepository.existsBySlotId(id)) {
            throw new IllegalStateException("Cannot delete slot with existing exam sessions");
        }
        slotRepository.deleteById(id);
        log.info("Deleted exam slot: id={}", id);
    }

    private ExamSlotResponse mapToResponse(ExamSlot slot) {
        return ExamSlotResponse.builder()
                .id(slot.getId())
                .dateTime(slot.getDateTime())
                .totalCapacity(slot.getTotalCapacity())
                .remainingCapacity(slot.getRemainingCapacity())
                .build();
    }
}
