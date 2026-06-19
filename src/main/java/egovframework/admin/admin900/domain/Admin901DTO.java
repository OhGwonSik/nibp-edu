package egovframework.admin.admin900.domain;

import egovframework.common.annotation.HtmlTextMaxSize;
import egovframework.common.constant.Constants;
import egovframework.common.file.domain.AttachedFileDTO;
import egovframework.common.file.domain.FileDTO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@ToString
public class Admin901DTO {
    private Long emlTmpltOid;              // 템플릿번호

    @NotBlank(message = "제목은 필수 입력값입니다.")
    @Size(max = 100, message = "제목은 최대 100자까지 입력 가능합니다.")
    private String emlTmpltTtl;                      // 제목

    @NotBlank(message = "내용은 필수 입력값입니다.")
    @HtmlTextMaxSize(max = Constants.MAX_TEXT_LENGTH, maxHtml = Constants.MAX_HTML_LENGTH, message = "내용은 최대 " + Constants.MAX_TEXT_LENGTH + "자까지 입력 가능합니다.")
    private String emlTmpltCn;                    // 내용 (HTML)

    private String emlTmpltCnTxt;                // 내용 텍스트 (태그 제거)
    private String emlTmpltExpln;                // 설명

    private String useYn;                      // 사용여부 (Y/N)

    private String regId;                  // 등록자ID
    private String mdfcnId;                  // 수정자ID
    private LocalDateTime regDt;               // 등록일시
    private LocalDateTime mdfcnDt;               // 수정일시

    // 파일 관련 필드
    private String tempUploadKey;
    private String rfrncSeCd;
    private List<Long> deleteAttachNos;
    private List<AttachedFileDTO> attachedFiles;
    private List<AttachedFileDTO> editorFiles;
    private List<Long> deleteEditorAttachNos;

    public static void populateDtoFields(EgovMap target, Admin901DTO dto) {
        target.put("emlTmpltOid", dto.getEmlTmpltOid());
        target.put("emlTmpltTtl", dto.getEmlTmpltTtl());
//        target.put("emlTmpltCn", dto.getEmlTmpltCn());
        target.put("emlTmpltCnTxt", dto.getEmlTmpltCnTxt());
        target.put("emlTmpltExpln", dto.getEmlTmpltExpln());
        target.put("useYn", dto.getUseYn());
        target.put("regId", dto.getRegId());
        target.put("regDt", dto.getRegDt());
        target.put("mdfcnId", dto.getMdfcnId());
        target.put("mdfcnDt", dto.getMdfcnDt());
        target.put("tempUploadKey", dto.getTempUploadKey());
        target.put("rfrncSeCd", dto.getRfrncSeCd());
        target.put("deleteAttachNos", dto.getDeleteAttachNos());
        target.put("deleteEditorAttachNos", dto.getDeleteEditorAttachNos());
    }
}
