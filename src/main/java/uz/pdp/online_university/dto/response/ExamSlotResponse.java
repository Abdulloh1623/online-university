package uz.pdp.online_university.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamSlotResponse {
    private Long id;
    private LocalDateTime dateTime;
    private Integer totalCapacity;
    private Integer remainingCapacity;
}
