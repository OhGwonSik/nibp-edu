package egovframework.portal.edudata.dto;

import egovframework.common.file.domain.FileDTO;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class EdudataDTO {
    private Long eduDataOid;                         // 교육자료id
    private String eduDataNm;                       // 교육자료명
    private String ctgry;                        // 분류
    private String eduDataCn;                         // 내용
    private LocalDateTime bgngDt;                  // 게시 시작 일시
    private LocalDateTime endDt;                    // 게시 종료 일시
    private String upendFixYn;                        // 상단고정여부
    private LocalDateTime upendFixBgngDt;            // 상단 고정 시작 일시
    private LocalDateTime upendFixEndDt;              // 상단 고정 종료 일시
    private String openYn;                          // 공개여부
    private String useYn;                           // 사용여부
    private Integer inqCnt;                        // 조회수
    private String regId;                       // 등록자ID
    private LocalDateTime regDt;                    // 등록일시
    private String mdfcnId;                       // 수정자ID
    private LocalDateTime mdfcnDt;                    // 수정일시

    private EdudataDTO prevEduData;                 // 이전글
    private EdudataDTO nextEduData;                 // 다음글

    private List<FileDTO> attachments;              // 첨부파일 목록
}