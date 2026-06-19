package egovframework.admin.admin900.domain;

import java.time.LocalDate;
import java.util.Set;

import egovframework.common.util.SortByValidator;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Admin902FilterDTO {
    private String keyword;         // 검색어
    private LocalDate startDt;      // 발송시작일
    private LocalDate endDt;        // 발송종료일

    private Integer page = 1;
    private Integer size = 10;

    private static final Set<String> ALLOWED_COLUMNS = Set.of(
        "emll_sndng_hstry_oid", "sndng_dt", "eml_tmplt_ttl", "user_nm"
    );
    private static final String DEFAULT_SORT = "sndng_dt DESC";

    private String sortBy = DEFAULT_SORT;

    public void setSortBy(String sortBy) {
        this.sortBy = SortByValidator.sanitize(sortBy, ALLOWED_COLUMNS, DEFAULT_SORT);
    }
}
