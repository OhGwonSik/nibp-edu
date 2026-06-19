package egovframework.admin.admin200.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
// 수강 신청자 상세 정보에서 제출 서류
public class Admin202_3CertificateDTO {
    private Long userCertificateNo;
    private Long userOid;
    private String originFileName;      // 원본 파일명
    private String fileName;            // 서버 저장 파일명
    private String filePath;            // 파일 저장 경로
    private Long fileSize;              // 파일 크기
    private String fileExt;            // 파일 타입
    private String regId;           // 등록자ID
    private LocalDateTime regDt;        // 등록일시
    private String mdfcnId;           // 수정자ID
    private LocalDateTime mdfcnDt;        // 수정일시
}
