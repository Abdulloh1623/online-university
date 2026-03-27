package uz.pdp.online_university.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.pdp.online_university.enums.CommentVisibility;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddAqadCommentRequest {
    
    @NotBlank(message = "Comment text is required")
    private String commentText;
    
    private Long lectureId;
    
    @NotNull(message = "Visibility is required")
    private CommentVisibility visibility;
}
