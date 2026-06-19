package egovframework.admin.admin200.domain;

import java.util.List;

import egovframework.common.file.domain.FileDTO;
import groovy.transform.ToString;
import lombok.Getter;
import lombok.Setter;

/**
 * admin202 : 수강관리
 */
@Getter
@Setter
@ToString
public class Admin202DTO {
	private Integer crclmOid;
	private String crclmNm;
	private String hstInstNm;
	private String eduPlc;
	private String learnTime;
	private String eduOrgDt;
	private String applySummary;
	private String completionCnt;
	private String uncompletionCnt;
	private String rcptDt;
	private String progressStatus;
	private String eduTrgtNm;
	private String sbmsnDcmntYn;
	private String sbmsnDcmntEsntlYn;
	private String sbmsnDcmntEsntlType;
	private String asmtSbmsnYn;
	private String asmtSbmsnType;
	
	//검색조건
	private String ednstBgngDt;
	private String ednstEndDt;
	
	//사용자 상세내용
	private Integer crclmAplyOid;
	private Integer userOid;
	private String userNm;
	private String userId;
	private String brdt;
	private String mpno;
	private String email;
	private String addr;
	private String instNm;
	private String deptNm;
	private String jbpsNm;
	private String aplyStts;
	private String cmcrsYn;
	private String userType;
	private String fnshYn;

	// 신청자 제출 서류
	private List<FileDTO> certificateList;
	// 신청자 제출 과제
	private List<FileDTO> assignmentList;
}
