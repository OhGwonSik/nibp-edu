package egovframework.admin.admin600.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@ToString
public class Admin602VO {
    private Integer eduDataOid;				// 교육자료id
    private String eduDataNm;				// 교육자료명
    private String eduDataCn;					// 내용
    private String ctgry;
    private LocalDateTime bgngDt;			// 게시 시작 일시
    private LocalDateTime endDt;			// 게시 종료 일시
    private String upendFixYn;				// 상단 고정 여부
    private LocalDateTime upendFixBgngDt;	// 상단 고정 시작 일시
    private LocalDateTime upendFixEndDt;		// 상단 고정 종료 일시
    private String openYn;					// 공개 여부
    private String useYn;					// 사용 여부
    private Integer inqCnt;
    private String regId;				// 등록자 ID
    private LocalDateTime regDt;			// 등록일시
    private String mdfcnId;				// 수정자 ID
    private LocalDateTime mdfcnDt;			// 수정일시

    private LocalDate regDtFrom;	        // 등록일 시작일 (등록일 시작일 검색)
    private LocalDate regDtTo;		        // 등록일 종료일 (등록일 종료일 검색)
    private Integer pageNum;
    private Integer pageSize;
    private String keyword;			        // 교육명 검색
}
