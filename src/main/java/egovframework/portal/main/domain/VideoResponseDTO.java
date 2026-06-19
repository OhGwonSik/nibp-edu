package egovframework.portal.main.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@NoArgsConstructor
public class VideoResponseDTO {
    private Long vdoOid;           // 동영상 ID
    private String vdoTtl;         // 동영상 제목
    private String vdoExpln;     // 동영상 설명 (이미지 alt 속성으로 사용)
    private String vdoUrl;        // 동영상 링크
    private String thmbPath;   // 썸네일 이미지 경로
    private Integer inqCnt;         // 조회수

    private String openYn;          // 공개 여부
    private String useYn;           // 사용 여부

    private String regId;       // 등록자 ID
    private LocalDateTime regDt;    // 등록일시
    private String mdfcnId;       // 수정자 ID
    private LocalDateTime mdfcnDt;    // 수정일시
}
