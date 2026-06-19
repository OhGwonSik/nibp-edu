package egovframework.admin.admin900.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
public class Admin902ExcelDTO {
    private Long emllSndngHstryOid;   // 발송이력번호
    private String email;           // 이메일
    private String userId;          // 사용자ID
    private String userNm;          // 사용자명
    private String emlTmpltTtl;           // 제목
    private LocalDateTime sndngDt;   // 발송일시
    private String sndngRsltCd;    // 전송 결과 코드(SUCCESS, FAIL)
}
