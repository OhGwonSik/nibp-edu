package egovframework.admin.admin400.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * admin402 : 수료증 출력
 */
@Getter
@Setter
@ToString
public class Admin402ReportDTO {
    private String certId;
    private String courseNm;
    private String userNm;
    private String eduOrgNm;
    private String issueDtKr;
    private String currentYear;

}
