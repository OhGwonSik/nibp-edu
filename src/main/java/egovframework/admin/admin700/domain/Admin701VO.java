package egovframework.admin.admin700.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 교육생 유형별 통계 VO
 * 교육 과정별 교육생 유형별 수료/미수료 통계
 */
@Getter
@Setter
@ToString
public class Admin701VO {
	private Long crclmOid;                     // 교육번호
	private String crclmNm;                   // 교육명
	private String eduTrgtCd;                // 교육대상
	private String eduTrgtNm;

	// GEN 계열
	private Long gen001Complete;               // 총괄책임자 수료
	private Long gen001Incomplete;             // 총괄책임자 미수료
	private Long gen002Complete;               // 검사담당자 수료
	private Long gen002Incomplete;             // 검사담당자 미수료
	private Long gen003Complete;               // 결과분석·전달 담당자 수료
	private Long gen003Incomplete;             // 결과분석·전달 담당자 미수료
	private Long gen004Complete;               // 결과정보처리 담당자 수료
	private Long gen004Incomplete;             // 결과정보처리 담당자 미수료
	private Long gen005Complete;               // 검사서비스관리 담당자 수료
	private Long gen005Incomplete;             // 검사서비스관리 담당자 미수료
	private Long gen100Complete;               // 기타 GEN 계열 수료
	private Long gen100Incomplete;             // 기타 GEN 계열 미수료

	// EMB 계열
	private Long emb001Complete;               // 의료인력 수료
	private Long emb001Incomplete;             // 의료인력 미수료
	private Long emb002Complete;               // 간호인력 수료
	private Long emb002Incomplete;             // 간호인력 미수료
	private Long emb003Complete;               // 배아생성 담당인력 수료
	private Long emb003Incomplete;             // 배아생성 담당인력 미수료
	private Long emb100Complete;               // 기타 EMB 계열 수료
	private Long emb100Incomplete;             // 기타 EMB 계열 미수료

	// BIO 계열
	private Long bio001Complete;               // 보안책임자 수료
	private Long bio001Incomplete;             // 보안책임자 미수료
	private Long bio002Complete;               // 인체유래물등의 연구를 위한 연구자 수료
	private Long bio002Incomplete;             // 인체유래물등의 연구를 위한 연구자 미수료
	private Long bio100Complete;               // 기타 BIO 계열 수료
	private Long bio100Incomplete;             // 기타 BIO 계열 미수료

	// 전체 합계
	private Long totalApply;                   // 전체 신청
	private Long totalComplete;                // 전체 수료
}
