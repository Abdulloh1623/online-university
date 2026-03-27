package uz.pdp.online_university.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.pdp.online_university.dto.request.AqadChecklistDto;
import uz.pdp.online_university.enums.ReviewStatus;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqadReviewDto {
    private Long id;
    private Long courseId;
    private String courseTitle;
    private Long reviewerId;
    private String reviewerName;
    private ReviewStatus status;
    private AqadChecklistDto checklist;
    private LocalDateTime createdAt;
    private LocalDateTime closedAt;
    private AqadDecisionDto decision;
}
