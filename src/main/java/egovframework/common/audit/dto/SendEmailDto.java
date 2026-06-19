package egovframework.common.audit.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class SendEmailDto {
    private Long emlTmpltOid;              // 템플릿번호
    private String emlTmpltTtl;                      // 제목
    private String emlTmpltCn;                    // 내용 (HTML)
    private String[] emails;
}
