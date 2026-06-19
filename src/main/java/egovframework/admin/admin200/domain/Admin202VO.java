package egovframework.admin.admin200.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import egovframework.common.annotation.Masked;
import egovframework.common.enums.MaskingType;
import groovy.transform.ToString;
import lombok.Getter;
import lombok.Setter;

import egovframework.common.file.domain.FileDTO;

import javax.validation.constraints.*;
import java.time.LocalDateTime;

/**
 * admin202 : 수강관리
 */
@Getter
@Setter
@ToString
public class Admin202VO {
    // 신청번호 (PK)
    private Long crclmAplyOid;

    @NotNull(message = "교육과정번호는 필수입니다.")
    private Long crclmOid;

    @NotNull(message = "사용자번호는 필수입니다.")
    private Long userOid;

    @NotBlank(message = "아이디는 필수입니다.")
    @Size(max = 10, message = "아이디는 최대 10자까지 가능합니다.")
    private String userId;

    @NotBlank(message = "신청자명은 필수입니다.")
    @Size(max = 50, message = "신청자명은 최대 50자까지 가능합니다.")
    private String userNm;

    @Size(max = 200, message = "소속기관명은 최대 200자까지 가능합니다.")
    private String ogdpInstNm;

    @NotBlank(message = "휴대폰번호는 필수입니다.")
    @Pattern(regexp = "^[0-9]{10,13}$", message = "휴대폰번호는 숫자 10~13자리여야 합니다.")
    @Masked(type = MaskingType.PHONE_MIDDLE)
    private String mpno;

    @NotBlank(message = "이메일은 필수입니다.")
    @Email(message = "이메일 형식이 올바르지 않습니다.")
    @Size(max = 320, message = "이메일은 최대 320자까지 가능합니다.")
    @Masked(type = MaskingType.EMAIL_LOCAL)
    private String email;

    @Pattern(regexp = "^[YN]$", message = "제출서류여부는 Y 또는 N만 가능합니다.")
    private String sbmsnDcmntYn;

    private Long sbmsnDcmntFileOid;

    @Pattern(regexp = "^(승인대기|승인|미승인|취소)$", message = "승인상태는 승인대기, 승인, 미승인, 취소 중 하나여야 합니다.")
    private String aplyStts;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDateTime aplyDt;

    @Pattern(regexp = "^[YN]$", message = "수료여부는 Y 또는 N만 가능합니다.")
    private String fnshYn;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDateTime cmcrsDt;

    @Pattern(regexp = "^[YN]$", message = "과제제출여부는 Y 또는 N만 가능합니다.")
    private String asmtSbmsnYn;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDateTime asmtSbmsnDt;

    private Long asmtFileOid;

    @Size(max = 500, message = "미승인사유는 최대 500자까지 가능합니다.")
    private String rjctRsn;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDateTime rjctDt;

    @Size(max = 500, message = "취소사유는 최대 500자까지 가능합니다.")
    private String rtrcnRsn;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDateTime rtrcnDt;

    @NotBlank(message = "등록자ID는 필수입니다.")
    @Size(max = 10, message = "등록자ID는 최대 10자까지 가능합니다.")
    private String regId;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDateTime regDt;

    @Size(max = 10, message = "수정자ID는 최대 10자까지 가능합니다.")
    private String mdfcnId;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDateTime mdfcnDt;
    
    private String dgstfnExmnYn;

    private Long rn;

    private FileDTO attachment; // 제출서류 파일 정보
}
