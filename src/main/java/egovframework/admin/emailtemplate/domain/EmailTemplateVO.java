package egovframework.admin.emailtemplate.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
public class EmailTemplateVO {
    private Long emlTmpltOid;              // 템플릿번호
    private String emlTmpltTtl;                      // 제목
    private String emlTmpltCn;                    // 내용 (HTML)
    private String emlTmpltCnTxt;                // 내용 텍스트 (태그 제거)
    private String emlTmpltExpln;                // 설명
    private String useYn;                      // 사용여부 (Y/N)
    private String regId;                  // 등록자ID
    private String mdfcnId;                  // 수정자ID
    private LocalDateTime regDt;               // 등록일시
    private LocalDateTime mdfcnDt;               // 수정일시
}