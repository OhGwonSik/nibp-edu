package egovframework.portal.main.domain;

import egovframework.common.file.domain.FileDTO;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@ToString
@NoArgsConstructor
public class NoticeResponseDTO {
    private Long ntcOid;		           // 공지id
    private String ntcNm;		       // 공지명
    private String ntcCn;			       // 내용
    private LocalDateTime regDt;	       // 등록일시
    private String firstFileAltText;       // 첫 번째 파일 대체 텍스트

    private List<FileDTO> attachments;     // 썸네일 파일
}