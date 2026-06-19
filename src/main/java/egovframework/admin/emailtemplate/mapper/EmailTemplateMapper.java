package egovframework.admin.emailtemplate.mapper;

import egovframework.admin.emailtemplate.domain.EmailTemplateDTO;
import egovframework.admin.emailtemplate.domain.EmailTemplateFilterDTO;
import egovframework.admin.emailtemplate.domain.EmailTemplateVO;
import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import java.util.List;

@Mapper
public interface EmailTemplateMapper {
    /**
     * 이메일 템플릿 목록 조회
     * @param filter 검색 및 페이징 조건
     * @return List<EmailTemplateVO> 이메일 템플릿 목록
     */
    List<EmailTemplateVO> selectEmailTemplateList(EmailTemplateFilterDTO filter);

    /**
     * 이메일 템플릿 단건 조회
     * @param emlTmpltOid 검색조건(이메일 템플릿번호)
     * @return EmailTemplateVO 이메일 템플릿
     */
    EmailTemplateVO selectEmailTemplate(Long emlTmpltOid);

    /**
     * userId로 사용자 email 조회
     * @param userIds userId 배열
     * @param aesKey AES 암호화 키
     * @return List<EmailTemplateDTO> 사용자 email 목록
     */
    List<EmailTemplateDTO> selectEmails(@Param("userIds") String[] userIds, @Param("aesKey") String aesKey);
}