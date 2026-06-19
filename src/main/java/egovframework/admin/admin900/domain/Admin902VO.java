package egovframework.admin.admin900.domain;

import egovframework.common.annotation.Encrypted;
import egovframework.common.annotation.Masked;
import egovframework.common.enums.MaskingType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
public class Admin902VO {
    private Long emllSndngHstryOid;   // 발송이력번호
    @Encrypted
    @Masked(type = MaskingType.EMAIL_LOCAL_ONLY)
    private String emlLcal;        // 이메일 로컬
    private String emlDmn;          // 이메일 도메인
    private String userId;          // 사용자ID
    private String userNm;          // 사용자명
    private String emlTmpltTtl;           // 제목
    private String emlTmpltCn;         // 내용 (HTML)
    private LocalDateTime sndngDt;   // 발송일시
    private String sndngRsltCd;    // 전송 결과 코드(SUCCESS, FAIL)
    private String failRsn;      // 전송 실패 사유
}
