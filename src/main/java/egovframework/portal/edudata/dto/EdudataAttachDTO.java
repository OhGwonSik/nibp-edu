package egovframework.portal.edudata.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

import egovframework.common.dto.BaseAttachDTO;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class EdudataAttachDTO extends BaseAttachDTO{

    private Long eduDataAttachNo; // 교육자료 첨부 id
    private Long eduDataNo; // 공지 id (FK)
    private Long strgFileCpct; // 파일 크기 (Byte 단위 권장)
    private String regId; // 등록자ID
    private LocalDateTime regDt; // 등록일시
    private String mdfcnId; // 수정자ID
    private LocalDateTime mdfcnDt; // 수정일시
}
