package egovframework.common.audit.domain;

import egovframework.common.annotation.Encrypted;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;

@Getter
@Setter
@ToString
public class EmailSendLog {
    private Long emllSndngHstryOid;   // 발송이력번호

    @NotBlank(message = "이메일 로컬은 필수 입력값입니다.")
    @Size(max = 255, message = "이메일 로컬은 최대 255자까지 입력 가능합니다.")
    @Encrypted
    private String emlLcal;        // 이메일 로컬

    @NotBlank(message = "이메일 도메인은 필수 입력값입니다.")
    @Size(max = 255, message = "이메일 도메인은 최대 255자까지 입력 가능합니다.")
    private String emlDmn;          // 이메일 도메인

    @Size(max = 20, message = "사용자ID는 최대 20자까지 입력 가능합니다.")
    private String userId;          // 사용자ID

    @Size(max = 50, message = "사용자명은 최대 50자까지 입력 가능합니다.")
    private String userNm;          // 사용자명

    @NotBlank(message = "이메일 템플릿 번호는 필수 입력값입니다.")
    private Long emlTmpltOid;   // 이메일 템플릿 번호

    private LocalDateTime sndngDt;   // 발송일시

    @NotBlank(message = "전송 결과 코드는 필수 입력값입니다.")
    private String sndngRsltCd;    // 전송 결과 코드(SUCCESS, FAIL)

    private String failRsn;      // 전송 실패 사유
}
