package uz.pdp.online_university.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateExamSlotRequest {

    @Future(message = "Slot must be in the future")
    private LocalDateTime dateTime;

    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer totalCapacity;
}
