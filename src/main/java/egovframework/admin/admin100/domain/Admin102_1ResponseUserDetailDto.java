package egovframework.admin.admin100.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Admin102_1ResponseUserDetailDto {
    private String userOid;
    private String userId;
    private String userNmKorn;
    private String userNmEng;
    private String brdt;
    private String mpnoPfx;
    private String mpnoMid;
    private String mpnoSfx;
    private String emlLcal;
    private String emlDmn;
    private String emlInpTyp;
    private Long instOid;
    private String instNm;
    private String deptNm;
    private String jbpsNm;
    private String useYn;
    private String emlRcptnAgreYn;
}
