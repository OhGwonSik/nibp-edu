package egovframework.portal.survey.dto;

import java.util.List;

import egovframework.common.annotation.Encrypted;
import egovframework.common.annotation.Masked;
import egovframework.common.enums.MaskingType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class SurveySubmitReqDTO {
	// 설문 번호
    private Long srvyOid;
    private Long crclmOid;
    
    private Long srvyRspdntOid;
    private Long userOid;
    
    @Encrypted
    @Masked(type = MaskingType.IP_ADDRESS)
    private String ipAddr;

    // 응답자 기본 정보
    private UserInfoDTO userInfo;

    // 답변 목록
    private List<AnswerDTO> answerList;
    
    private String cmcrsYn;
    private String cmcrsStts;
    
    private String regId;
    private String mdfcnId;
}
