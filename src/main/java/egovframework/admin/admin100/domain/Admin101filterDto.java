package egovframework.admin.admin100.domain;

import java.time.LocalDate;
import java.util.Set;

import egovframework.common.util.SortByValidator;
import groovy.transform.ToString;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ToString
public class Admin101filterDto {
    private String userNmKorn;
    private String keyword;
    private String emlLcal; // VARCHAR(64) 이메일(로컬)
    private String emlDmn; // VARCHAR(255) 이메일(도메인)
    private String emlInpTyp; // ENUM('직접입력', '선택') 이메일 입력 타입
    private String mpno; // VARCHAR(15) 휴대폰번호
    private String instNm; // VARCHAR(100) 조직명
    private String deptNm; // VARCHAR(100) 부서명
    private String jbpsNm; // VARCHAR(100) 직위명
    private LocalDate regDt; // TIMESTAMP 생성일자
    private String useYn; // VARCHAR(1) 사용여부

    private Integer page;
    private Integer size;

    private static final Set<String> ALLOWED_COLUMNS = Set.of(
        "user_oid", "user_id", "user_nm_korn", "inst_nm", "reg_dt"
    );
    private static final String DEFAULT_SORT = "reg_dt DESC";

    private String sortBy = DEFAULT_SORT;

    public void setSortBy(String sortBy) {
        this.sortBy = SortByValidator.sanitize(sortBy, ALLOWED_COLUMNS, DEFAULT_SORT);
    }
}
