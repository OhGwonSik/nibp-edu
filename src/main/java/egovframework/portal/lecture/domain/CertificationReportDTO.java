package egovframework.portal.lecture.domain;

import groovy.transform.ToString;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ToString
public class CertificationReportDTO {
    private String prdocNo;
    private String crclmNm;
    private String userNm;
    private String eduInstNm;
    private String issueDtKr;
    private String currentYear;
}