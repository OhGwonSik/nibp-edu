package egovframework.admin.admin200.domain;

import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import egovframework.common.annotation.Encrypted;
import egovframework.common.annotation.Masked;
import egovframework.common.enums.MaskingType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * admin202-3 : 수강관리내 유저 초대(현장 등록) 및 수료 처리
 */
@Getter
@Setter
@ToString
public class Admin202_3DTO {
	
	@NotBlank(message = "사용자 아이디는 필수입니다.")
	private String userId;
	
	@NotNull(message = "교육과정번호는 필수입니다.")
	private Long crclmOid;
    
    private Integer userOid;
    private String userNm;
    private String instNm;
    @Encrypted
    @Masked(type= MaskingType.PHONE_MIDDLE)
    private String mpno;
    @Encrypted
    @Masked(type= MaskingType.EMAIL_LOCAL)
    private String email;
    
    private String fnshYn;
    
    private String regId;
    private String mdfcnId;
    
    // 일괄 처리를 위한 필드
    private List<String> userIds;
}
