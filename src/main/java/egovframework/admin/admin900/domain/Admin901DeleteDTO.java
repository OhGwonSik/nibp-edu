package egovframework.admin.admin900.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@ToString
public class Admin901DeleteDTO {
    private Long emlTmpltOid;              // 단일 삭제용
    private List<Long> emlTmpltOids;       // 다중 삭제용

    private String useYn;            // 사용 여부
    private String mdfcnId;        // 수정자 ID
    private LocalDateTime mdfcnDt;     // 수정일시
}
