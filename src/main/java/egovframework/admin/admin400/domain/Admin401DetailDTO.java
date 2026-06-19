package egovframework.admin.admin400.domain;

import lombok.*;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Admin401DetailDTO {
    private Long   crclmAplyOid;     // 신청번호
    private String eduMthdCd;   // OFFLINE / ONLINE
    private String eduMthdNm; // 교육방법명
    private Long   crclmOid;    // 과정번호
    private String crclmNm;    // 과정명
    private String hostOrg;     // 주최기관명
    private String fnshYn;  // Y / N
    private String completeYnNm; // 수료여부명
    private String completeDt;  // yyyy-MM-dd
}