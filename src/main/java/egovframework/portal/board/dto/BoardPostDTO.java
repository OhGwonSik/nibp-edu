package egovframework.portal.board.dto;

import egovframework.common.file.domain.FileDTO;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class BoardPostDTO {
    private Long bbsPstOid;                            // 게시글번호
    private Long bbsOid;                           // 게시판번호
    private Long userOid;                            // 사용자번호
    private String menuCd;                          // 메뉴코드
    private Long bbsCmntOid;                         // 코멘트 번호
    private String wrtrNm;                        // 작성자명
    private String wrtrPw;                        // 작성자비밀번호
    private String bbsPstTtl;                       // 게시글제목
    private String bbsPstCn;                     // 게시글내용
    private String bbsPstCnTxt;                 // 게시글내용 (태그 제거)
    private String ansCn;                          // faq용 답변 내용 (CKEditor 등 HTML 저장)
    private String ctgry;                        // 분류
    private String ntcYn;                        // 공지여부
    private String prvtPstYn;                        // 비공개글여부
    private Integer inqCnt;                        // 조회수
    private Integer likeCnt;                        // 좋아요수
    private String upendFixYn;                        // 상단 고정여부
    private LocalDate bgngDt;                      // 게시 시작 일시
    private LocalDate endDt;                        // 게시 종료 일시
    private LocalDate upendFixBgngDt;                // 상단 고정 시작 일시
    private LocalDate upendFixEndDt;                  // 상단 고정 종료 일시
    private Integer cmntCnt;                     // 댓글수
    private String thumbnailPath;                   // 썸네일 이미지 파일 경로(갤러리/썸네일용)
    private Integer atchCnt;                      // 첨부파일수
    private String stts;                          // 상태
    private LocalDate ddlnDt;                   // 마감일
    private Long upBbsPstOid;                      // 원글번호
    private Integer replyLv;                     // 답글레벨
    private Integer replySeq;                     // 답글순서
    private String delYn;                           // 삭제여부
    private LocalDateTime delDt;                    // 삭제일시
    private String regId;                       // 등록자ID
    private LocalDateTime regDt;                    // 등록일시
    private String mdfcnId;                       // 수정자ID
    private LocalDateTime mdfcnDt;                    // 수정일시

    private Integer fileCnt;                        // 파일 개수
    private String statusNm;                        // 진행상황

    private BoardPostDTO answers;                   // FAQ, QnA 답변 정보
    private String ansYn;                        // QnA 답변여부

    private List<FileDTO> attachments;              // 게시글 첨부파일 목록
}
