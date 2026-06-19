package egovframework.admin.admin700.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 사용자 이용통계 VO
 * 월별 페이지뷰 및 이용자 수 통계
 */
@Getter
@Setter
@ToString
public class Admin703VO {
	private String accessMonth;          // 접근 월 (YYYY-MM 형식)
	private String year;                 // 년도
	private String month;                // 월
	private Long monthlyPageViews;       // 월 페이지뷰 수
	private Long monthlyUniqueUsers;     // 월 고유 이용자 수
}
