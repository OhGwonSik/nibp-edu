package egovframework.admin.admin700.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 공공데이터 통계 VO
 * 교육 과정별 기관별 신청/수료 통계
 */
@Getter
@Setter
@ToString
public class Admin704VO {
	private Long crclmOid;              // 교육연번
	private String crclmNm;            // 교육명
	private String ednstBgngDt;       // 교육시작일
	private String ednstEndDt;         // 교육종료일
	private String eduPlc;           // 교육장소
	private String eduTrgtCd;         // 교육대상
	private String learnTime;           // 교육시간
	private String hstInstNm;               // 주최기관
	private String ogdpInstNm;				// 소속기관
	private Long applyCnt;              // 기관별 신청인원
	private Long completionCnt;         // 기관별 수료인원
}
