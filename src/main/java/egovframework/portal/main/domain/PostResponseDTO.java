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
public class PostResponseDTO {
    private Long bbsPstOid;                  // 게시글번호
    private Long bbsOid;                 // 게시판번호
    private Long userOid;                  // 사용자번호
    private String bbsPstTtl;             // 게시글제목
    private String bbsPstCn;           // 게시글내용
    private LocalDateTime regDt;          // 등록일시
    private String thumbnailPath;         // 썸네일경로
}
