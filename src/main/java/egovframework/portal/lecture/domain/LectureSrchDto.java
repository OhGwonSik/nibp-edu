package egovframework.portal.lecture.domain;

import groovy.transform.ToString;
import lombok.Getter;
import lombok.Setter;


/**
 * admin201 : 교육목록
 */
@Getter
@Setter
@ToString
public class LectureSrchDto {
    // 검색어(교육명)
    private String keyword;

    // 교육일(기간)
    private String startDate;   // yyyy-MM-dd
    private String endDate;     // yyyy-MM-dd

    // 진행상태 (전체 / 모집중 / 모집마감 / 교육종료)
    private String progressStatus;  // ALL, ING, CLOSE, END

    // 수료여부 (전체 / 수료 / 미수료)
    private String completionYn;    // ALL, Y, N

    // 페이징
    private Integer pageNum  = 1;
    private Integer pageSize = 10;
}
