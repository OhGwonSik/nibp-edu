package egovframework.admin.admin200.domain;

import java.time.LocalDateTime;

import egovframework.common.annotation.Encrypted;
import egovframework.common.annotation.Masked;
import egovframework.common.enums.MaskingType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * admin202-1 : 수강상세정보 엑셀 다운로드용 DTO
 */
@Getter
@Setter
@ToString
public class Admin202ExcelDTO {
    private Long crclmAplyOid;              // 번호
    @Encrypted
    @Masked(type = MaskingType.USER_ID)
    private String userId;             // 아이디
    @Encrypted
    @Masked(type = MaskingType.NAME_KR)
    private String userNm;             // 신청자명
    private String instNm;              // 소속기관
    @Encrypted
    @Masked(type = MaskingType.PHONE_MIDDLE)
    private String mpno;               // 휴대폰
    @Encrypted
    @Masked(type = MaskingType.EMAIL_LOCAL)
    private String email;              // 이메일
    private String sbmsnDcmntYn;        // 제출서류 (Y/N)
    private LocalDateTime aplyDt;     // 신청일
    private String aplyStts;        // 승인상태
    private String fnshYn;       // 수료여부 (Y/N)
    private String asmtSbmsnYn;     // 제출과제 (Y/N)
    
    
}