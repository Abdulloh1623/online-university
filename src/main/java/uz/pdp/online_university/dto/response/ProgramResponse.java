package uz.pdp.online_university.dto.response;

import lombok.Builder;
import lombok.Getter;
import uz.pdp.online_university.enums.ProgramStatus;

@Getter
@Builder
public class ProgramResponse {
    private Long id;
    private String name;
    private String description;
    private String language;
    private Integer durationMonths;
    private Integer creditsRequired;
    private ProgramStatus status;
}
