package egovframework.admin.admin100.domain;

import java.util.Set;

import egovframework.common.util.SortByValidator;
import groovy.transform.ToString;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ToString
public class Admin102filterDto {
    private String userNmKorn;
    private String emlLcal; // VARCHAR(64) 이메일(로컬)
    private String emlDmn; // VARCHAR(255) 이메일(도메인)
    private String emlInpTyp; // ENUM('직접입력', '선택') 이메일 입력 타입
    private String mpno; // VARCHAR(15) 휴대폰번호
    private String instNm; // VARCHAR(100) 조직명
    private String deptNm; // VARCHAR(100) 부서명
    private String jbpsNm; // VARCHAR(100) 직위명
    private String useYn; // VARCHAR(1) 사용여부
    private String lastLoginDt; // TIMESTAMP 마지막 로그인 일자

    private Integer page;
    private Integer size;

    private static final Set<String> ALLOWED_COLUMNS = Set.of(
        "user_oid", "user_id", "user_nm_korn", "inst_nm", "reg_dt", "last_login_dt"
    );
    private static final String DEFAULT_SORT = "user_oid ASC";

    private String sortBy = DEFAULT_SORT;

    public void setSortBy(String sortBy) {
        this.sortBy = SortByValidator.sanitize(sortBy, ALLOWED_COLUMNS, DEFAULT_SORT);
    }
}
