package egovframework.admin.emailtemplate.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class EmailTemplateDTO {
    private Long emlTmpltOid;              // 템플릿번호
    private String emlTmpltTtl;                      // 제목
    private String emlTmpltCn;                    // 내용 (HTML)
    private String email;                      // 이메일
    private String[] emails;                   // 이메일 배열
    private String[] userIds;                  // 사용자 ID 배열
}