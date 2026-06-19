package egovframework.admin.admin100.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * admin101 수료증 업로드에서 사용하는 간단한 파일 메타 DTO
 * - 청크 업로드 응답 값을 그대로 실어 서버로 보낼 때 사용된다.
 */
@Getter
@Setter
@ToString
public class Admin101FileDto {
    private String originalFileName; // 사용자가 올린 파일명
    private String storedFileName;   // 서버에 임시 저장된 랜덤 파일명
    private String filePath;         // 임시 저장 경로 (temp-chunks/...)
    private Long fileSize;           // 바이트 단위 용량
    private String fileExt;          // 확장자
    private String fileType;         // default ATTACHMENT (FileService에서 기본값 처리)
}
