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
public class CardNewsAttachVO {
    private Long cnAttachNo;        // 첨부 ID
    private Long cnNo;              // 카드뉴스 ID
    private Integer sortOrd;        // 정렬 순서
    private String orgnlFileNm;  // 원본 파일명
    private String strgFileNm;        // 서버 저장 파일명
    private String strgFilePath;        // 파일 저장 경로
    private Long strgFileCpct;          // 파일 크기
    private String useYn;           // 사용 여부
    private String regId;       // 등록자 ID
    private LocalDateTime regDt;    // 등록일시
    private String mdfcnId;       // 수정자 ID
    private LocalDateTime mdfcnDt;    // 수정일시
}
