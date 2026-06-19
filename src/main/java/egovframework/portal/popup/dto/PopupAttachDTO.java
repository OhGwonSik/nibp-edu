package egovframework.portal.popup.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PopupAttachDTO {
    private Long popupAttachNo;			// 팝업 첨부 ID
    private Long popupNo;				// 팝업 ID
    private String orgnlFileNm;		// 원본 파일명
    private String strgFileNm;			// 서버 저장 파일명
    private String strgFilePath;			// 파일 저장 경로
    private Long strgFileCpct;				// 파일 크기(Byte)
    private String fileType;			// 파일 타입 (ATTACHMENT: 첨부파일, INLINE: CKEditor 이미지)
    private Integer atchFileSeq;		// 첨부 순서
    private String useYn;				// 사용여부
    private String regId;			// 등록자 ID
    private LocalDateTime regDt;	    // 등록일시
    private String mdfcnId;			// 수정자 ID
    private LocalDateTime mdfcnDt;	    // 수정일시
}
