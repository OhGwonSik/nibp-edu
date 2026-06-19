package egovframework.admin.admin200.domain;

import groovy.transform.ToString;
import lombok.Getter;
import lombok.Setter;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * admin201 : 교육목록
 */
@Getter
@Setter
@ToString
public class Admin201VO {
    private Long crclmOid;                // 교육과정번호 (PK)
    private String crclmNm;              // 교육명
    private String hstInstNm;             // 주최기관명
    private LocalDate hstInstBgngDt;     // 주최기관시작일
    private LocalDate hstInstEndDt;       // 주최기관종료일
    private String eduPlc;             // 교육장소
    private String ednstNm;              // 교육기관명
    private LocalDate ednstBgngDt;      // 교육기관시작일
    private LocalDate ednstEndDt;        // 교육기관종료일

    private Integer lrnHrVl;         // 학습시간값
    private String lrnHrUnit;         // 학습시간단위 ('분', '시간' 등)
    private Integer eduPscpVl;    // 교육정원값
    private String eduPscpUnit;    // 교육정원단위 ('명' 등)

    private String eduTrgtCd;           // 교육대상코드
    private String eduTrgtNm;           // 교육대상명
    private LocalDate rcptBgngDt;        // 접수시작일
    private LocalDate rcptEndDt;          // 접수종료일
    private String crclmCn;         // 교육내용
    private String crclmCnTxt;         // 교육내용 (태그제거)

    private String srvyYn;              // 만족도조사여부 ('Y','N')
    private String srvyType;              // 만족도조사구분 ('미실시','실시')
    private LocalDate srvyBgngDt;      // 만족도조사시작일
    private LocalDate srvyEndDt;        // 만족도조사종료일
    private Long srvyFileOid;            // 만족도문항파일번호

    private String sbmsnDcmntEsntlType;     // 제출서류필요여부 ('필수','불필요')
    private String asmtSbmsnYn;        // 과제제출여부 ('Y','N')
    private String asmtSbmsnType;        // 과제제출구분 ('필요','불필요')
    private String rcptAprvYn;        // 접수승인여부 ('Y','N')
    private String rcptAprvType;        // 접수승인구분 ('예','아니오')

    private String infoRlsYn;          // 정보공개여부 ('Y','N')
    private String infoRlsType;          // 정보공개구분 ('공개','비공개')

    private String regId;             // 등록자ID
    private LocalDateTime regDt;          // 등록일시
    private String mdfcnId;             // 수정자ID
    private LocalDateTime mdfcnDt;          // 수정일시

    private Integer applyCnt;               // 신청수
    private Integer approveCnt;             // 승인수
    private String  progressStatus;        // 상태

    private List<EgovMap> programList;
    private List<EgovMap> refDataList;
    private List<EgovMap> materialList;
}
