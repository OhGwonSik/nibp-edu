package egovframework.admin.admin200.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
public class Admin202_3AssignmentDTO {
    private Long assignAttachNo;        // 과제 첨부 id
    private Long crclmAplyOid;               // 수강신청 id
    private Long crclmOid;              // 교육과정번호
    private Long userOid;                // 사용자번호
    private String originFileName;      // 원본 파일명
    private String fileName;            // 서버 저장 파일명
    private String filePath;            // 파일 저장 경로 (웹 경로 또는 URL)
    private Long fileSize;              // 파일 크기 (Byte 단위)
    private String fileExt;             // 파일확장자
    private String fileType;            // 파일 타입 (첨부 파일 or ckeditor)
    private Integer downloadCnt;        // 다운로드수
    private Integer attachOrder;        // 첨부파일순서
    private String useYn;               // 사용여부 (Y: 삭제, N: 사용)
    private String regId;           // 등록자ID
    private LocalDateTime regDt;        // 등록일시
    private String mdfcnId;           // 수정자ID
    private LocalDateTime mdfcnDt;        // 수정일시
}
