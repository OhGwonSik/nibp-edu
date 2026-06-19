package egovframework.common.audit.mapper;

import egovframework.common.audit.domain.EmailSendLog;
import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import java.util.List;
import java.util.Map;

@Mapper
public interface EmailSendLogMapper {

    /**
     * 이메일 발송이력 일괄 저장
     *
     * @param emailSendLogs 이메일 발송이력 목록
     * @return 저장된 건수
     * @throws RuntimeException 이메일 발송이력 일괄 등록 중 오류 발생 시
     */
    int insertEmailSendLogBatch(List<EmailSendLog> emailSendLogs);

    /**
     * 여러 이메일 주소로 사용자 정보 일괄 조회
     * @param emailSendLogs 이메일 발송 로그 목록 (emlLcal, emlDmn 포함)
     * @param aesKey AES 암호화 키
     * @return List<EgovMap> 사용자 정보 목록 (userId, userNm, emlLcal, emlDmn)
     */
    List<EgovMap> selectUsersByEmails(@Param("emailSendLogs") List<EmailSendLog> emailSendLogs, @Param("aesKey") String aesKey);
}
