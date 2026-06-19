package egovframework.admin.emailtemplate.controller;

import com.github.pagehelper.PageInfo;
import egovframework.admin.emailtemplate.domain.EmailTemplateDTO;
import egovframework.admin.emailtemplate.domain.EmailTemplateFilterDTO;
import egovframework.admin.emailtemplate.domain.EmailTemplateVO;
import egovframework.admin.emailtemplate.service.EmailTemplateService;
import egovframework.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@Slf4j // log
@RestController // json api
@RequiredArgsConstructor
@RequestMapping("/api/admin/email-template")
@PreAuthorize("hasRole('ADMIN')")
public class EmailTemplateController {
    private final EmailTemplateService emailTemplateService;

    /**
     * 이메일 템플릿 목록 조회
     *
     * @param filter EmailTemplateFilterDTO
     * @return ResponseEntity<ApiResponse<PageInfo<EmailTemplateVO>>>
     */
    @PostMapping("/select-email-list")
    public ResponseEntity<ApiResponse<PageInfo<EmailTemplateVO>>> selectEmailTemplateList(@Valid @RequestBody EmailTemplateFilterDTO filter) {
        PageInfo<EmailTemplateVO> response = emailTemplateService.selectEmailTemplateList(filter);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * 이메일 비동기로 발송
     *
     * @param emailTemplateDTO       이메일 발송 정보
     * @return ResponseEntity<ApiResponse<>>
     */
    @PreAuthorize("authentication.principal.prvcUseYn == 'Y'")
    @PostMapping("/send-email")
    public ResponseEntity<ApiResponse<T>> sendEmail(@RequestBody EmailTemplateDTO emailTemplateDTO) {
        emailTemplateService.sendEmail(emailTemplateDTO);
        return new ResponseEntity<>(ApiResponse.success(), HttpStatus.OK);
    }
}
