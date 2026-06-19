package egovframework.admin.admin200.domain;

import java.util.List;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

import egovframework.common.annotation.HtmlTextMaxSize;
import egovframework.common.constant.Constants;
import egovframework.common.file.domain.AttachedFileDTO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @ClassName : Admin201UpsertDTO
 * @Description : 교육과정 수정 DTO (Bean Validation 포함)
 */
@Getter
@Setter
@ToString
public class Admin201UpsertDTO {

    /** ===== 기본정보 ===== */
    private Long crclmOid;   // update 시 필수, insert 시 null 가능

    @NotBlank(message = "교육명은 필수입니다.")
    private String crclmNm;

    @NotBlank(message = "주최기관명은 필수입니다.")
    private String hstInstNm;

    @NotBlank(message = "교육방법은 필수입니다.")
    private String eduMthdCd;

    @NotBlank(message = "교육대상은 필수입니다.")
    private String eduTrgtCd;

    @NotNull(message = "교육정원은 필수입니다.")
    private Integer eduPscpVl;

    @NotNull(message = "교육시간을 입력하세요.")
    private Integer lrnHrVl;

    private String lrnHrUnit; // "분"

    @NotBlank(message = "교육 시작일은 필수입니다.")
    private String ednstBgngDt;

    @NotBlank(message = "교육 종료일은 필수입니다.")
    private String ednstEndDt;

    @NotBlank(message = "신청 시작일은 필수입니다.")
    private String rcptBgngDt;

    @NotBlank(message = "신청 종료일은 필수입니다.")
    private String rcptEndDt;

    private String aplyMthd;

    @NotBlank(message = "교육장소는 필수입니다.")
    private String eduPlc;

    @NotBlank(message = "교육내용은 필수입니다.")
    @HtmlTextMaxSize(max = Constants.MAX_TEXT_LENGTH, maxHtml = Constants.MAX_HTML_LENGTH, message = "교육내용은 최대 " + Constants.MAX_TEXT_LENGTH + "자까지 입력 가능합니다.")
    private String crclmCn;
    private String crclmCnTxt;

    @Pattern(regexp = "Y|N", message = "서류 제출 여부는 Y 또는 N 이어야 합니다.")
    private String sbmsnDcmntEsntlYn;

    @Pattern(regexp = "Y|N", message = "과제 제출 여부는 Y 또는 N 이어야 합니다.")
    private String asmtSbmsnYn;

    @Pattern(regexp = "Y|N", message = "만족도조사 여부는 Y 또는 N 이어야 합니다.")
    private String srvyYn;

    private Long srvyFileOid;
    private String srvyBgngDt;
    private String srvyEndDt;
    
    private String newSrvyTtl;

    @Pattern(regexp = "Y|N", message = "승인 여부는 Y 또는 N 이어야 합니다.")
    private String rcptAprvYn;

    @Pattern(regexp = "Y|N", message = "사용자 페이지에 공개 여부는 Y 또는 N 이어야 합니다.")
    private String showYn;
    
    @NotNull(message = "출석 기준 점수를 입력해 주세요.")
    @Min(value = 0, message = "점수는 0점 이상이어야 합니다.")
    @Max(value = 100, message = "점수는 100점을 초과할 수 없습니다.")
    private Integer atrtCrtrScr;

    @NotNull(message = "시험 기준 점수를 입력해 주세요.")
    @Min(value = 0, message = "점수는 0점 이상이어야 합니다.")
    @Max(value = 100, message = "점수는 100점을 초과할 수 없습니다.")
    private Integer testScrcrtrScr;

    @NotNull(message = "수료 기준 점수를 입력해 주세요.")
    @Min(value = 0, message = "점수는 0점 이상이어야 합니다.")
    @Max(value = 100, message = "점수는 100점을 초과할 수 없습니다.")
    private Integer fnshCrtrScr;    
    
    private Boolean isNewSurvey;

    /** ===== 프로그램 목록 ===== */
    private List<CourseProgramDTO> programList;

    /** ===== 추천 교육 목록 ===== */
    private List<CourseRecommendDTO> recommendList;

    /** ===== 삭제 목록 ===== */
    private List<Long> deletedProgramNos;
    private List<Long> deletedRecommendNos;
    private List<Long> deletedThumbnailFileNos;

    private String regId;
    private String mdfcnId;

    // ckeditor 이미지 파일
    private List<AttachedFileDTO> editorFiles;
}

