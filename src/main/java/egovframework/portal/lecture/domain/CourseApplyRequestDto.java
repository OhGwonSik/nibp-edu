package egovframework.portal.lecture.domain;

import javax.validation.constraints.NotNull;

import groovy.transform.ToString;
import lombok.Getter;
import lombok.Setter;


/**
 * admin201 : 교육목록
 */
@Getter
@Setter
@ToString
public class CourseApplyRequestDto {

    @NotNull(message = "과정 번호는 필수입니다.")
    private Long crclmOid;
    private Long crclmAplyOid;
    private String aplyStts;

    private String prctrType;

    // prctrType == 'ETC' 일 때만 사용하는 직접입력 값
    private String workerTypeEtc;

    private String ccpsYn;

    // ccpsYn == 'Y' 일 때만 입력하는 겸직 업무 설명
    private String ccpsTaskExpln;

    private Long sbmsnDcmntFileOid;
    private String sbmsnDcmntYn;
}

