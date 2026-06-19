package egovframework.admin.admin100.domain;

import java.time.LocalDate;

import egovframework.common.annotation.Masked;
import egovframework.common.enums.MaskingType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Admin101ResponseDto {
    private Integer userOid; // BIGINT(20) 사용자번호
    private String userId; // userId
    private String userNmKorn; // userNmKorn
    private String userNmEng; // userNmEng
    private String keyword; // 검색어
    @Masked(type = MaskingType.EMAIL_LOCAL)
    private String email; // emlLcal
    @Masked(type = MaskingType.PHONE_MIDDLE)
    private String mpno; // mpno
    private String instNm; // instNm
    private LocalDate regDt; // 가입일 
    private String useYn; // useYn
}
