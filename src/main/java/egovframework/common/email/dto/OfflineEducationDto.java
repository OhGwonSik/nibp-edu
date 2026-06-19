package egovframework.common.email.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OfflineEducationDto {
    private String courseName;
    private String eduOrgStartDt;
    private String eduOrgStartTm;
    private String eduOrgEndTm;
    private String courseLoc;
    private Integer countCourseProgram;
    private String eduOrgEndDt;
    private String extraMsg;
}
