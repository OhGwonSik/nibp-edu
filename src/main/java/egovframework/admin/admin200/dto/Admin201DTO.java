package egovframework.admin.admin200.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import egovframework.admin.admin200.domain.CourseProgramDTO;
import egovframework.admin.admin200.domain.CourseRecommendDTO;
import egovframework.common.file.domain.FileDTO;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @ClassName : Admin201DTO
 * @Description : 교육과정 등록/수정용 DTO (Bean Validation 포함)
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class Admin201DTO {

    private Long crclmOid;
    private String crclmNm;
    private String hstInstNm;
    private String hstInstBgngDt;
    private String hstInstEndDt;
    private String ednstNm;
    private String eduMthdCd;
    private String eduMthdNm;
    private String eduTrgtCd;
    private String progressStatus;
    private String statusNm;
    private Integer applyCnt;
    private Integer approveCnt;
    private String surveyStrgFileNm;
    private String eduTrgtNm; 
    private Integer eduPscpVl;
    private String eduPscpUnit;
    private Integer lrnHrVl;
    private String lrnHrUnit;
    private String ednstBgngDt;
    private String ednstEndDt;
    private String rcptBgngDt;
    private String rcptEndDt;
    private String aplyMthd;
    private String eduPlc;
    private String crclmCn;
    private String crclmCnTxt;
    private Integer atrtCrtrScr;
    private Integer testScrcrtrScr;
    private Integer fnshCrtrScr;
    private String sbmsnDcmntEsntlYn;
    private String asmtSbmsnYn;
    private String srvyYn;
    private Long srvyFileOid;
    private String srvyBgngDt;
    private String srvyEndDt;
    private String rcptAprvYn;
    private String infoRlsYn;
    private String showYn;
    private FileDTO thumbFile; // 썸네일 파일 정보
    
    private Long srvyOid;
    private String srvyTtl;

    private List<CourseProgramDTO> programList;
    private List<CourseRecommendDTO> recommendList;

    private String regId;
    private LocalDateTime regDt;
    private String mdfcnId;
    private LocalDateTime mdfcnDt;
}

