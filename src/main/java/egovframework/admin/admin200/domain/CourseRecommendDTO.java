package egovframework.admin.admin200.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @ClassName : RecommendDTO
 * @Description : 교육과정 등록 -> 추천강의 DTO (Bean Validation 포함)
 */
@Getter
@Setter
@ToString
public class CourseRecommendDTO {

	private Long trgtCrclmOid; // 타겟 교육과정번호
	private Long rcmdtnCrclmOid; // 추천 교육과정번호
	
	private String eduMthdCd;
	private String eduMthdNm;
	private String eduTrgtNm;
	private String crclmNm;
	private String rcptBgngDt;
	private String rcptEndDt;
	private String ednstBgngDt;
	private String ednstEndDt;
	
	private String regId;
	private String mdfcnId;
}

