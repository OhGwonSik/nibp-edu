package egovframework.portal.main.domain;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@NoArgsConstructor
public class CourseResponseDTO {
    private Long crclmOid;                // 교육과정번호 (PK)
    private String crclmNm;              // 교육명
    private String eduMthdCd;             // 교육방법
    private String eduMthdNm;             // 교육방법명
    private String hstInstNm;             // 주최기관명
    private LocalDate hstInstBgngDt;     // 주최기관시작일
    private LocalDate hstInstEndDt;       // 주최기관종료일
    private String eduPlc;             // 교육장소
    private String ednstNm;              // 교육기관명
    private LocalDate ednstBgngDt;         // 교육기관시작일
    private LocalDate ednstEndDt;           // 교육기관종료일
    private Integer lrnHrVl;         // 학습시간값
    private String lrnHrUnit;         // 학습시간단위 ('분', '시간' 등)
    private Integer eduPscpVl;    // 교육정원값
    private String eduPscpUnit;    // 교육정원단위 ('명' 등)
    private String progressStatus;        // 진행상태
    private LocalDate rcptBgngDt;        // 접수시작일
    private LocalDate rcptEndDt;          // 접수종료일
    private String eduTrgtCd;           // 교육대상코드
    private String eduTrgtNm;           // 교육대상명

    private String aplyDt;               // 신청일시
    private String fnshYn;          // 완료여부
}
