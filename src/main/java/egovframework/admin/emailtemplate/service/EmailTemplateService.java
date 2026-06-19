package egovframework.admin.emailtemplate.service;

import com.github.pagehelper.PageInfo;
import egovframework.admin.emailtemplate.domain.EmailTemplateDTO;
import egovframework.admin.emailtemplate.domain.EmailTemplateFilterDTO;
import egovframework.admin.emailtemplate.domain.EmailTemplateVO;
import org.springframework.stereotype.Service;

@Service
public interface EmailTemplateService {

    /**
     * 이메일 템플릿 목록 조회
     * @param filter 검색 및 페이징 조건
     * @return PageInfo<EmailTemplateVO> 페이징된 이메일 템플릿 목록
     * @throws RuntimeException 목록 조회 중 오류 발생 시
     */
    PageInfo<EmailTemplateVO> selectEmailTemplateList(EmailTemplateFilterDTO filter);

    /**
     * 이메일 발송
     *
     * @param emailTemplateDTO 이메일 발송 정보
     */
    void sendEmail(EmailTemplateDTO emailTemplateDTO);
}