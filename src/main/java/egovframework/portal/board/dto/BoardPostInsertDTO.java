package egovframework.portal.board.dto;

import egovframework.common.annotation.HtmlTextMaxSize;
import egovframework.common.constant.Constants;
import egovframework.common.file.domain.AttachedFileDTO;
import egovframework.common.file.domain.FileDTO;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class BoardPostInsertDTO {
    private Long bbsPstOid;                         // BIGINT(20) 게시글 ID
    private Long bbsOid;                        // BIGINT(20) 게시판 번호
    private Long upBbsPstOid;                   // BIGINT(20) 부모 게시글 ID
    private Long userOid;                         // BIGINT(20) 회원 번호 (비회원 시 NULL)
    private String menuCd;

    private String wrtrNm;                     // VARCHAR(50) 작성자명
    @Pattern(
            regexp = "^$|^(?=.*[A-Za-z])(?=.*\\d)(?=.*[!@#$%^*+=-])[A-Za-z\\d!@#$%^*+=-]{9,14}$",
            message = "비밀번호는 영문, 숫자, 특수문자를 포함해야 합니다."
    )
    private String wrtrPw;                     // VARCHAR(255) 비회원 비밀번호
    @NotBlank(message = "제목은 필수 입력값입니다.")
    @Size(max = 255, message = "제목은 최대 255자까지 입력 가능합니다.")
    private String bbsPstTtl;                    // VARCHAR(255) 제목
    @NotBlank(message = "내용은 필수 입력값입니다.")
    @HtmlTextMaxSize(max = Constants.MAX_TEXT_LENGTH, maxHtml = Constants.MAX_HTML_LENGTH, message = "내용은 최대 " + Constants.MAX_TEXT_LENGTH + "자까지 입력 가능합니다.")
    private String bbsPstCn;                  // TEXT 내용 (CKEditor 등 HTML 저장)
    private String bbsPstCnTxt;                  // TEXT 내용 (태그 제거)
    private String ctgry;                     // VARCHAR(50) 분류
    @NotBlank(message = "비공개글 여부는 필수 입력값입니다.")
    private String prvtPstYn;                     // CHAR(1) 비공개글 여부
    private String ntcYn;                     // CHAR(1) 공지 여부
    private String upendFixYn;                     // CHAR(1) 상단 고정 여부
    private LocalDate bgngDt;                   // DATE 게시 시작일
    private LocalDate endDt;                     // DATE 게시 종료일
    private LocalDate upendFixBgngDt;             // DATE 상단고정 시작일
    private LocalDate upendFixEndDt;               // DATE 상단고정 종료일
    private String stts;                       // VARCHAR(20) 상태
    private Integer inqCnt;                     // INT(11) 조회수
    private String delYn;                        // CHAR(1) 삭제 여부
    private LocalDate regDt;                     // TIMESTAMP 등록일시
    private LocalDate mdfcnDt;                     // TIMESTAMP 수정일시
    private String regId;                    // VARCHAR(50) 등록자 ID
    private String mdfcnId;                    // VARCHAR(50) 수정자 ID
    
    private List<Long> deleteAttachNos;         // 첨부파일 삭제 리스트
    private List<Long> deleteEditorAttachNos;
    private List<FileDTO> attachedFiles;
    private List<AttachedFileDTO> editorFiles;
}