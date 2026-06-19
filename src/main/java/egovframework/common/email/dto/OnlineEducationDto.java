package egovframework.common.email.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OnlineEducationDto {
    private String courseName;
    private String ednstBgngDt;
    private String eduOrgStartTm;
    private String eduOrgEndTm;
    private Integer countCourseProgram;
    private String srvyBgngDt;
    private String srvyEndDt;
}
