package egovframework.admin.admin900.domain;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Admin901ExcelDTO {
    private Long emlTmpltOid;              // 템플릿번호
    private String emlTmpltTtl;                      // 제목
    private LocalDateTime regDt;               // 등록일시
    private LocalDateTime mdfcnDt;               // 수정일시
    private String useYn;                      // 사용여부 (Y/N)
}
