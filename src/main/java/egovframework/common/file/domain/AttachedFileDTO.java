package egovframework.common.file.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AttachedFileDTO {
    // temp에 임시 업로드 할 때 응답으로 받은 것 저장하는 용도
    private String originalStrgFileNm; // 사용자가 올린 파일명
    private String storedStrgFileNm;   // 서버에 임시 저장된 랜덤 파일명
    private String strgFilePath;         // 임시 저장 경로 (temp-chunks/...)
    private Long strgFileCpct;           // 바이트 단위 용량
    private String fileTypeNm;          // 확장자
    private String fileType;         // default ATTACHMENT (FileService에서 기본값 처리)
}
