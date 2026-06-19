package egovframework.admin.admin800.domain;

import java.util.Set;

import egovframework.common.util.SortByValidator;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Admin807FilterDTO {

	private Integer bbsOid;
	private String bbsSeCd;
	private String useYn;
	private String regStartDt;
	private String regEndDt;

	private String searchKeyword;
	private String searchCondition;

	// 페이징
    private Integer page = 1;
    private Integer size = 10;

    private static final Set<String> ALLOWED_COLUMNS = Set.of(
        "bbs_oid", "bbs_nm", "bbs_se_cd", "reg_dt"
    );
    private static final String DEFAULT_SORT = "bbs_oid DESC";

    private String sortBy = DEFAULT_SORT;

    public void setSortBy(String sortBy) {
        this.sortBy = SortByValidator.sanitize(sortBy, ALLOWED_COLUMNS, DEFAULT_SORT);
    }
}
