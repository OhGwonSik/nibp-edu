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
public class CardResponseDTO {
    private Long cardNewsOid;                 // 카드뉴스 ID
    private String cardNewsNm;               // 제목
    private String smry;            // 요약
    private String thmbPath;      // 썸네일 경로
    private String thumbnailImgSbstTxtCn;   // 썸네일 대체 텍스트
    private Integer inqCnt;            // 조회수
    private String openYn;             // 공개 여부
    private String useYn;              // 사용 여부

    private String regId;          // 등록자 ID
    private LocalDateTime regDt;       // 등록일시
    private String mdfcnId;          // 수정자 ID
    private LocalDateTime mdfcnDt;       // 수정일시
}
