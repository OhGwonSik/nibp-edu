package egovframework.admin.admin600.domain;

import java.time.LocalDate;
import java.util.Set;

import egovframework.common.util.SortByValidator;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Admin618FilterDTO {
    private String keyword;         // 검색어
    private Long vdoOid;           // 동영상 ID
    private String vdoTtl;         // 동영상 제목
    private String openYn;          // 공개 여부
    private String useYn;           // 사용 여부

    private LocalDate regDt;        // 등록일
    private LocalDate startDt;      // 등록 시작일
    private LocalDate endDt;        // 등록 종료일

    private Integer page = 1;
    private Integer size = 10;

    private static final Set<String> ALLOWED_COLUMNS = Set.of(
        "vdo_oid", "vdo_ttl", "reg_dt", "inq_cnt"
    );
    private static final String DEFAULT_SORT = "reg_dt DESC";

    private String sortBy = DEFAULT_SORT;

    public void setSortBy(String sortBy) {
        this.sortBy = SortByValidator.sanitize(sortBy, ALLOWED_COLUMNS, DEFAULT_SORT);
    }
}
