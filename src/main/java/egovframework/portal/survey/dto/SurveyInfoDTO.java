package egovframework.portal.survey.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class SurveyInfoDTO {
	
	private Long crclmOid;
	private Long srvyOid;
	private Long userOid;
	private String srvyTtl;
	private String srvyBgngDt;
	private String srvyEndDt;
	private Integer qstCnt;
	private String status;
	private Integer fileCnt;
}
