package egovframework.admin.emailtemplate.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import egovframework.admin.emailtemplate.domain.EmailTemplateDTO;
import egovframework.admin.emailtemplate.domain.EmailTemplateFilterDTO;
import egovframework.admin.emailtemplate.domain.EmailTemplateVO;
import egovframework.admin.emailtemplate.mapper.EmailTemplateMapper;
import egovframework.admin.emailtemplate.service.EmailTemplateService;
import egovframework.common.audit.dto.SendEmailDto;
import egovframework.common.audit.service.AuditService;
import egovframework.common.component.AESComponent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailTemplateServiceImpl extends EgovAbstractServiceImpl implements EmailTemplateService {
    private final EmailTemplateMapper emailTemplateMapper;
    private final AESComponent aesComponent;
    private final AuditService auditService;

    @Override
    public PageInfo<EmailTemplateVO> selectEmailTemplateList(EmailTemplateFilterDTO filter) {
        PageHelper.startPage(filter.getPage(), filter.getSize(), filter.getSortBy());

        List<EmailTemplateVO> emailTemplateList = emailTemplateMapper.selectEmailTemplateList(filter);

        return new PageInfo<>(emailTemplateList);
    }

    @Override
    public void sendEmail(EmailTemplateDTO emailTemplateDTO) {
        // 템플릿 조회
        EmailTemplateVO emailTemplate = emailTemplateMapper.selectEmailTemplate(emailTemplateDTO.getEmlTmpltOid());

        // userIds로 이메일 조회
        List<EmailTemplateDTO> userEmails = emailTemplateMapper.selectEmails(emailTemplateDTO.getUserIds(), aesComponent.getSecretKey());

        // 이메일 배열 생성
        String[] selectedEmails = userEmails.stream()
                .map(EmailTemplateDTO::getEmail)
                .toArray(String[]::new);

        // 여러 수신자에게 개별 전송 및 로그 기록
        SendEmailDto sendEmailDto = new SendEmailDto();
        sendEmailDto.setEmlTmpltOid(emailTemplateDTO.getEmlTmpltOid());
        sendEmailDto.setEmails(selectedEmails);
        sendEmailDto.setEmlTmpltTtl(emailTemplate.getEmlTmpltTtl());
        sendEmailDto.setEmlTmpltCn(emailTemplate.getEmlTmpltCn());
        auditService.sendEmailToMultipleRecipients(sendEmailDto);
    }
}