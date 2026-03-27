package uz.pdp.online_university.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqadChecklistDto {
    private boolean learningOutcomesDefined;
    private boolean assessmentAlignedWithOutcomes;
    private boolean materialsUploaded;
    private boolean gradingWeightsDefined;
    private boolean attendancePolicyDefined;
    private boolean academicIntegrityStatementPresent;
}
