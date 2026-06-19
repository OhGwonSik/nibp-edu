package egovframework.portal.qna.dto;

import egovframework.common.annotation.HtmlTextMaxSize;
import egovframework.common.constant.Constants;
import egovframework.common.file.domain.AttachedFileDTO;
import lombok.*;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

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
public class QnaInsertDTO {
    private Long qnaOid;                          // BIGINT(20) QnA ID
    private Long upQnaOid;                       // BIGINT(20) 부모 QnA ID
    private String userId;                       // VARCHAR(50) 회원 ID (비회원 시 NULL)
    @NotBlank(message = "작성자명은 필수 입력값입니다.")
    private String wrtNm;                     // VARCHAR(50) 작성자명
    @Pattern(
    	    regexp = "^$|^(?=.*[A-Za-z])(?=.*\\d)(?=.*[!@#$%^*+=-])[A-Za-z\\d!@#$%^*+=-]{9,14}$",
    	    message = "비밀번호는 영문, 숫자, 특수문자를 포함해야 합니다."
    	)
    private String pswd;                          // VARCHAR(255) 비회원 비밀번호
    @NotBlank(message = "제목은 필수 입력값입니다.")
    @Size(max = 255, message = "제목은 최대 255자까지 입력 가능합니다.")
    private String qnaTtl;                        // VARCHAR(255) 제목
    @NotBlank(message = "내용은 필수 입력값입니다.")
    @HtmlTextMaxSize(max = Constants.MAX_TEXT_LENGTH, maxHtml = Constants.MAX_HTML_LENGTH, message = "내용은 최대 " + Constants.MAX_TEXT_LENGTH + "자까지 입력 가능합니다.")
    private String qnaCn;                      // TEXT 내용 (CKEditor 등 HTML 저장)
    private String qnaCnTxt;                      // TEXT 내용 태그제거
    private String ctgry;                        // VARCHAR(20) 분류
    private String ansYn;                     // CHAR(1) 답변 완료 여부
    @NotBlank(message = "비공개글 여부는 필수 입력값입니다.")
    private String prvtPstYn;                     // CHAR(1) 비공개글 여부
    private String useYn;                        // CHAR(1) 사용 여부
    private Integer inqCnt;                     // INT(11) 조회수
    private LocalDate regDt;                     // TIMESTAMP 등록일시
    private String regId;
    private LocalDate mdfcnDt;                     // TIMESTAMP 수정일시
    private String mdfcnId;

    private List<AttachedFileDTO> editorFiles;
    private List<Long> deleteAttachNos;

    private List<Long> deleteEditorAttachNos;

    public static void populateDtoFields(EgovMap target, QnaInsertDTO dto) {
        target.put("qnaOid", dto.getQnaOid());
        target.put("upQnaOid", dto.getUpQnaOid());
        target.put("userId", dto.getUserId());
        target.put("wrtNm", dto.getWrtNm());
        target.put("pswd", dto.getPswd());
        target.put("qnaTtl", dto.getQnaTtl());
        target.put("qnaCn", dto.getQnaCn());
        target.put("qnaCnTxt", dto.getQnaCnTxt());
        target.put("ctgry", dto.getCtgry());
        target.put("ansYn", dto.getAnsYn());
        target.put("prvtPstYn", dto.getPrvtPstYn());
        target.put("useYn", dto.getUseYn());
        target.put("inqCnt", dto.getInqCnt());
        target.put("regDt", dto.getRegDt());
        target.put("mdfcnDt", dto.getMdfcnDt());
        target.put("regId", dto.getRegId()); 
        target.put("mdfcnId", dto.getMdfcnId());
    }
}