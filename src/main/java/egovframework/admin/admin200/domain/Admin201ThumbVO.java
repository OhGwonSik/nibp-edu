package egovframework.admin.admin200.domain;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * admin201 : 교육과정 썸네일 VO
 */
@Getter
@Setter
@ToString
public class Admin201ThumbVO {
    private Long courseThumbNo;        // 교육과정 썸네일 번호 (PK)
    private Long crclmOid;             // 교육과정 번호 (FK)
    private String fileNm;             // 서버 저장 파일명
    private String fileOriginNm;       // 원본 파일명
    private String strgFilePath;           // 파일 저장 경로
    private Long strgFileCpct;             // 파일 크기
    private String fileTypeNm;            // 파일 확장자
    private String useYn;              // 사용여부 (Y: 사용, N: 미사용)
    private String regId;          // 등록자 ID
    private LocalDateTime regDt;       // 등록일시
}