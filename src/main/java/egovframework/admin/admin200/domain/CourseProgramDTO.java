package egovframework.admin.admin200.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @ClassName : CourseProgramDTO
 * @Description : 교육과정 등록 -> 교육구성 DTO (Bean Validation 포함)
 */
@Getter
@Setter
@ToString
public class CourseProgramDTO {
	
	private Long crclmPrgrmOid;
	private Long crclmOid;
	
    private Integer crclmPrgrmSeq;
    private String crclmPrgrmDt;   // yyyy-MM-dd
    private String crclmPrgrmNm;
    private String instr;
    private Integer crclmPrgrmHr;
    private String crclmPrgrmExpln;
    
    private String regId;
    private String mdfcnId;
}

