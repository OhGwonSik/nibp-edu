package egovframework.admin.admin600.domain;

import egovframework.common.file.domain.FileDTO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@ToString
public class Admin602DetailDTO {
    // ====== edu_data ======
    private Long eduDataOid;		    		// 공지id
    private String eduDataNm;				// 공지명
    private String eduDataCn;					// 내용
    private String ctgry;				// 카테고리

    private LocalDateTime bgngDt;			// 게시 시작 일시
    private LocalDateTime endDt;			// 게시 종료 일시

    private String upendFixYn;				// 상단 고정 여부
    private LocalDateTime upendFixBgngDt;	// 상단 고정 시작 일시
    private LocalDateTime upendFixEndDt;		// 상단 고정 종료 일시
    private String openYn;					// 공개 여부
    private String useYn;					// 사용 여부
    private Integer inqCnt;				// 조회수

    private String regId;		        // 등록자 ID
    private LocalDateTime regDt;	        // 등록일시
    private String mdfcnId;		        // 수정자 ID
    private LocalDateTime mdfcnDt;	        // 수정일시

    private List<FileDTO> attachList;       // 첨부파일 목록 (ATTACHMENT 타입)
    private List<FileDTO> inlineList;       // CKEditor 인라인 이미지 목록 (INLINE 타입)
}
