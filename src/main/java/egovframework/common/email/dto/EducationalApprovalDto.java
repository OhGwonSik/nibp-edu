package egovframework.common.email.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EducationalApprovalDto {
    private String couresName; // Typo is intentional to match template
    private String eduOrgStartDt;
}
