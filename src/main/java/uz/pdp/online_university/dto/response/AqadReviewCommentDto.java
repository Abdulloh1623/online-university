package uz.pdp.online_university.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.pdp.online_university.enums.CommentVisibility;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqadReviewCommentDto {
    private Long id;
    private Long reviewId;
    private Long authorId;
    private String authorName;
    private Long lectureId;
    private String commentText;
    private CommentVisibility visibility;
    private LocalDateTime createdAt;
}
