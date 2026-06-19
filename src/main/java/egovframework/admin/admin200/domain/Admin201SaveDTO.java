package egovframework.admin.admin200.domain;

import java.util.List;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

import egovframework.common.file.domain.AttachedFileDTO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @ClassName : Admin201SaveDTO
 * @Description : 교육과정 등록 DTO (Bean Validation 포함)
 */
@Getter
@Setter
@ToString
public class Admin201SaveDTO {

    /** ===== 기본정보 ===== */
    private Long crclmOid;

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
    
    private String lrnHrUnit;

    @NotBlank(message = "교육 시작일은 필수입니다.")
    private String ednstBgngDt;   // yyyy-MM-dd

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
    private String crclmCn;
    private String crclmCnTxt;

    @Pattern(regexp = "Y|N")
    private String sbmsnDcmntEsntlYn;

    @Pattern(regexp = "Y|N")
    private String asmtSbmsnYn;

    @Pattern(regexp = "Y|N")
    private String srvyYn;

    private Long srvyFileOid;
    private String srvyBgngDt;
    private String srvyEndDt;

    @Pattern(regexp = "Y|N")
    private String rcptAprvYn;

    @Pattern(regexp = "Y|N")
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
    
    private String newSrvyTtl;

    private List<CourseProgramDTO> programList;
    private List<CourseRecommendDTO> recommendList;

    private String regId;
    private String mdfcnId;
    private String eduMthdNm;

    // ckeditor 이미지 파일
    private List<AttachedFileDTO> editorFiles;
}

