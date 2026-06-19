package egovframework.admin.admin700.domain;

import java.time.LocalDate;
import java.util.Date;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Admin702DTO {
    private Long crclmStatsOid;     // 교육 통계번호 (PK)
    private Long crclmOid;         // 교육과정번호 (FK)

    private String eduMthdCd;      // 교육방법
    private String crclmNm;       // 교육과정명

    private Integer aplyCnt;      // 신청자수
    private Integer fnshCnt;   // 수료인원
    private Integer unfnshCnt; // 미수료인원
    private Double completeRt;   // 수료율(%)
    private Integer lrnHrVl; // 학습시간
    
    private LocalDate fnshDt;
    private String fnshYn;

    private Date ednstBgngDt;       // 교육시작일
    private Date ednstEndDt;         // 교육종료일

    private Date regDt;            // 등록일시
    
    private String userNm;
    private String brdt;
    private String userId;
    private String email;
    private String mpno;
    private String instNm;
    private String cmcrsDt;
    private String cmcrsYn;
    private String prdocNo;
	
}
