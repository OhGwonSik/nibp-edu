package egovframework.admin.admin400.domain;

import java.time.LocalDate;

import egovframework.common.annotation.Masked;
import egovframework.common.enums.MaskingType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * admin402 : 이수증
 */

@Getter
@Setter
@ToString
public class Admin402KdcaExcelDTO {
    private Long listNo;
    private String instNm;
    private String workTypeNm;
    private String userNm;
    private String brdt;
    private String tel;
    @Masked(type = MaskingType.PHONE_MIDDLE)
    private String mpno;
    private String ednstNm;
    private String eduMthdNm;
    private String crclmNm;
    private LocalDate ednstBgngDt;
    private LocalDate ednstEndDt;
    private String prdocNo;
    private LocalDate issuDt;
    private String ccpsYn;
    private String ccpsTaskExpln;
    private String eduTrgtCd;
    
    private String orgNm;
    private String hostOrgNm;
    private String eduMethodNm;
    private String courseNm;
    private LocalDate eduOrgStartDt;
    private LocalDate eduOrgEndDt;
    private String certId;
    private LocalDate issueDt;
    private String dualYn;
    private String dualJobDesc;
    private String eduTargetCd;

}
