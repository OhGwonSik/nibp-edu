package egovframework.admin.admin100.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

import egovframework.common.annotation.Masked;
import egovframework.common.enums.MaskingType;

@Getter
@Setter
@ToString
public class Admin102ResponseDto {
    private Integer userOid; // BIGINT(20) 사용자번호
    private String userId; // userId
    private String userNmKorn; // userNmKorn
    private String userNmEng; // userNmEng
    private String instNm; // instNm
    @Masked(type = MaskingType.PHONE_MIDDLE)
    private String mpno; // mpno
    @Masked(type = MaskingType.EMAIL_LOCAL)
    private String email; // emlLcal
    private LocalDate regDt; // 가입일
    private LocalDate lastLoginDt; // 마지막 로그인 일자
}
