package egovframework.portal.main.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@NoArgsConstructor
public class EduResponseDTO {
    private Long eduDataOid;         // 교육자료id
    private String eduDataNm;       // 교육자료명
    private String ctgry;        // 분류
    private String eduDataCn;         // 내용
    private LocalDateTime bgngDt;  // 시작 일시
    private LocalDateTime endDt;    // 종료 일시
    private String upendFixYn;        // 상단고정여부
    private String openYn;          // 공개여부
    private String useYn;           // 사용여부
    private Integer inqCnt;        // 조회수
    private String regId;       // 등록자ID
    private LocalDateTime regDt;    // 등록일시
    private String mdfcnId;       // 수정자ID
    private LocalDateTime mdfcnDt;    // 수정일시
}
