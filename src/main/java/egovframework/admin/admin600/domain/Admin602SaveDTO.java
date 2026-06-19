package egovframework.admin.admin600.domain;

import egovframework.common.annotation.HtmlTextMaxSize;
import egovframework.common.constant.Constants;
import egovframework.common.file.domain.AttachedFileDTO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.List;

@Getter
@Setter
@ToString
public class Admin602SaveDTO {
    private Long eduDataOid;

    @NotBlank(message = "교육자료 제목은 필수 입력값입니다.")
    @Size(min = 1, max = 100, message = "교육자료 제목은 1자 이상 100자 이하로 입력해주세요.")
    private String eduDataNm;

    @NotBlank(message = "교육자료 분류는 필수 입력값입니다.")
    private String ctgry;

    @NotBlank(message = "교육자료 내용은 필수 입력값입니다.")
    @HtmlTextMaxSize(max = Constants.MAX_TEXT_LENGTH, maxHtml = Constants.MAX_HTML_LENGTH, message = "교육자료 내용은 최대 " + Constants.MAX_TEXT_LENGTH + "자까지 입력 가능합니다.")
    private String eduDataCn;

    @NotBlank(message = "게시 시작일은 필수 입력값입니다.")
    private String bgngDt;

    private String endDt;

    @Pattern(regexp = "^[YN]$", message = "상단고정 여부는 Y 또는 N만 입력 가능합니다.")
    private String upendFixYn;

    private String upendFixBgngDt;
    private String upendFixEndDt;

    @NotBlank(message = "공개 여부는 필수 입력값입니다.")
    @Pattern(regexp = "^[YN]$", message = "공개 여부는 Y 또는 N만 입력 가능합니다.")
    private String openYn;

    private String tempUploadKey;
    private String rfrncSeCd;
    private List<Long> deleteAttachNos;
    private List<AttachedFileDTO> attachedFiles;
    private List<AttachedFileDTO> editorFiles;
    private List<Long> deleteEditorAttachNos;

    // DTO에서 DB 컬럼으로 바로 쓰일 스칼라 값만 추출한다.
    public static void populateDtoFields(EgovMap target, Admin602SaveDTO dto) {
        target.put("eduDataOid", dto.getEduDataOid());
        target.put("eduDataNm", dto.getEduDataNm());
        target.put("eduDataCn", dto.getEduDataCn());
        target.put("ctgry", dto.getCtgry());
        target.put("bgngDt", dto.getBgngDt());
        target.put("endDt", dto.getEndDt());
        target.put("upendFixYn", dto.getUpendFixYn());
        target.put("upendFixBgngDt", dto.getUpendFixBgngDt());
        target.put("upendFixEndDt", dto.getUpendFixEndDt());
        target.put("openYn", dto.getOpenYn());
        target.put("deleteAttachNos", dto.getDeleteAttachNos());
        target.put("tempUploadKey", dto.getTempUploadKey());
        target.put("rfrncSeCd", dto.getRfrncSeCd());
        target.put("deleteEditorAttachNos", dto.getDeleteEditorAttachNos());
    }
}
