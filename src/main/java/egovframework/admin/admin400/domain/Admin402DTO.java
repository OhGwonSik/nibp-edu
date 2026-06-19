package egovframework.admin.admin400.domain;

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
public class Admin402DTO {
    // grid
	private Integer crclmAplyOid;
	private Integer userOid;
	private String userId;
	private String brdt;
    @Masked(type = MaskingType.PHONE_MIDDLE)
    private String mpno;
    private String eduMthdCd;
    private String eduMthdNm;
	private Integer crclmOid;
    private String crclmBgngDt;
    private String crclmEndDt;
    private String issuDt;
    private String userType;
    private String prdocNo;
    @Masked(type = MaskingType.EMAIL_LOCAL)
    private String email;

    // search condition
	private String userNm;
    private String hstInstNm;
    private String regDt;
    @Masked(type = MaskingType.EMAIL_LOCAL_ONLY)
    private String emlLcal;
    private String emlDmn;
    private String mpnoPfx;
    private String mpnoMid;
    private String mpnoSfx;
	private String crclmNm;
    private Integer crclmPrdocOid;
}
