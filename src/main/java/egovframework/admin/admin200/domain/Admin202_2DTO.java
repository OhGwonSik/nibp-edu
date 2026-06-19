package egovframework.admin.admin200.domain;

import groovy.transform.ToString;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

/**
 * admin202 : 수강관리
 */
@Getter
@Setter
@ToString
public class Admin202_2DTO {
	
	@NotBlank(message = "사용자 아이디는 필수입니다.")
	private String userId;
	
	@NotNull(message = "교육과정번호는 필수입니다.")
	private Long crclmOid;
	
	@NotNull(message = "신청번호는 필수입니다.")
	private Long crclmAplyOid;
	
    @NotBlank(message = "승인상태는 필수입니다.")
    @Pattern(regexp = "승인|승인대기|미승인|취소",
             message = "승인상태는 승인, 승인대기, 미승인, 취소 중 하나여야 합니다.")
	private String aplyStts;
    
    private Integer userOid;
    private String userNm;
    
    private String regId;
    private String mdfcnId;
    
}
