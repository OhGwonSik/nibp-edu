package egovframework.portal.org.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * inst DTO
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class OrgDTO {

    private Long   instOid;      // ORG_NO
    private String instNm;      // ORG_NM
    private String brno;   // BIZ_REG_NO
    private String rprsvNm;      // REP_NM

    private String telnoPfx;     // TEL_PFX
    private String telnoMid;     // TEL_MID
    private String telnoSfx;     // TEL_SFX

    private String faxPfx;     // FAX_PFX
    private String faxMid;     // FAX_MID
    private String faxSfx;     // FAX_SFX

    private String zip;      // ZIP_CD
    private String addr;       // ADDR
    private String daddr;    // ADDR_DTL

    private String regId;  // REG_ID
    private String regDt;      // REG_DT
    private String mdfcnId;  // MDFCN_ID
    private String mdfcnDt;      // MDFCNDT
    private String useYn;      // USE_YN

    private int page = 1;   // 1부터 시작
    private int size  = 5;  // 한 페이지 개수
}
