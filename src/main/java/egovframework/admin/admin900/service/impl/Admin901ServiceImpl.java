package egovframework.admin.admin900.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import egovframework.admin.admin900.domain.*;
import egovframework.admin.admin900.mapper.Admin901Mapper;
import egovframework.admin.admin900.service.Admin901Service;
import egovframework.common.audit.dto.SendEmailDto;
import egovframework.common.audit.service.AuditService;
import egovframework.common.component.AESComponent;
import egovframework.common.content.ContentProcessService;
import egovframework.common.excel.component.ExcelComponent;
import egovframework.common.excel.domain.ExcelConfig;
import egovframework.common.excel.domain.ExcelExportResult;
import egovframework.common.excel.domain.ExcelPageConfigDTO;
import egovframework.common.exception.BusinessException;
import egovframework.common.exception.ErrorCode;
import egovframework.common.file.domain.AttachedFileDTO;
import egovframework.common.file.domain.FileDTO;
import egovframework.common.file.service.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.transaction.Transactional;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * @ClassName : Admin901ServiceImpl.java
 * @Description : 이메일 템플릿 관리 서비스 구현체
 *
 * @author : balee
 * @since  : 2026. 01. 05
 * @version : 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class Admin901ServiceImpl extends EgovAbstractServiceImpl implements Admin901Service {
    private final Admin901Mapper admin901Mapper;
    private final ExcelComponent excelComponent;
    private final ExcelConfig excelConfig;
    private final FileService fileService;
    private final ContentProcessService contentProcessService;
    private final AuditService auditService;
    private final AESComponent aesComponent;

    private static final String TABLE_EMAIL_TEMPLATE = "eml_tmplt";

    @Override
    public PageInfo<Admin901VO> selectAdmin901List(Admin901FilterDTO filter) {
        PageHelper.startPage(filter.getPage(), filter.getSize(), filter.getSortBy());

        List<Admin901VO> admin901List = admin901Mapper.selectAdmin901List(filter);

        return new PageInfo<>(admin901List);
    }

    @Override
    public Admin901VO selectAdmin901(Long emlTmpltOid) {
        return admin901Mapper.selectAdmin901(emlTmpltOid);
    }

    @Transactional
    @Override
    public void upsertAdmin901(Admin901DTO admin901DTO, List<MultipartFile> files) {
        try {
            // content에서 emlTmpltCnTxt 생성 (HTML 태그 제거)
            String html = admin901DTO.getEmlTmpltCn();
            String text = Jsoup.parse(html == null ? "" : html).text();
            text = text.replace('\u00A0', ' ').replaceAll("\\s+", " ").trim();
            admin901DTO.setEmlTmpltCnTxt(text);

            // 현재 사용자 ID
            String userId = admin901DTO.getRegId();

            // EgovMap으로 변환하여 파일 처리
            EgovMap egovMap = new EgovMap();
            Admin901DTO.populateDtoFields(egovMap, admin901DTO);

            // insert/update 분기
            boolean isInsert = (admin901DTO.getEmlTmpltOid() == null);

            egovMap.put("regId", userId);
            egovMap.put("mdfcnId", userId);

            // FileService.processFiles로 파일 처리 (CKEditor 본문 처리 + 파일 업로드)
            egovMap.put("path", "email-template");
            egovMap.put("content", admin901DTO.getEmlTmpltCn());
            egovMap.put("uploadFiles", files);

            // DTO의 attachedFiles와 editorFiles를 FileService가 처리할 수 있는 형태로 변환
            if (!CollectionUtils.isEmpty(admin901DTO.getAttachedFiles())) {
                egovMap.put("attachedFiles", fileService.convertAttachedFileDtoToMap(admin901DTO.getAttachedFiles()));
            }
            if (!CollectionUtils.isEmpty(admin901DTO.getEditorFiles())) {
                egovMap.put("editorFiles", fileService.convertAttachedFileDtoToMap(admin901DTO.getEditorFiles()));
            }

            fileService.processFiles(egovMap);

            // 이미지 태그 처리
            admin901DTO.setEmlTmpltCn(contentProcessService.processHtmlContent(String.valueOf(egovMap.get("content"))));

            // DB 저장 또는 수정
            int result;
            if (isInsert) {
                // 신규 등록
                log.debug("insert email template");
                result = admin901Mapper.insertAdmin901(admin901DTO);
                if (result == 0) {
                    throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "이메일 템플릿 등록 실패");
                }

                Long emlTmpltOid = admin901DTO.getEmlTmpltOid();
                if (emlTmpltOid == null) {
                    throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "이메일 템플릿 번호 생성 실패");
                }

                // 파일 메타데이터 저장 (ATTACHMENT와 INLINE 분리)
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> attachedFiles = (List<Map<String, Object>>) egovMap.get("attachedFiles");
                if (!CollectionUtils.isEmpty(attachedFiles)) {
                    fileService.saveFilesByType(attachedFiles, emlTmpltOid, userId, TABLE_EMAIL_TEMPLATE);
                }
            } else {
                // 수정: 기존 row는 use_yn='N' update, 입력 데이터는 새 row로 insert
                Long oldEmlTmpltOid = admin901DTO.getEmlTmpltOid(); // 수정 시 기존 번호 저장
                log.debug("update email template: {} -> new row insert", oldEmlTmpltOid);

                // 1. 기존 row를 use_yn = 'N'으로 비활성화
                Admin901DeleteDTO deleteDTO = new Admin901DeleteDTO();
                deleteDTO.setEmlTmpltOids(Collections.singletonList(oldEmlTmpltOid));
                deleteDTO.setMdfcnId(userId);
                admin901Mapper.deleteAdmin901(deleteDTO);

                // 2. emailTemplateNo를 null로 설정하여 새 row로 insert
                admin901DTO.setEmlTmpltOid(null);
                result = admin901Mapper.insertAdmin901(admin901DTO);
                if (result == 0) {
                    throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "이메일 템플릿 수정(신규 등록) 실패");
                }

                Long newEmlTmpltOid = admin901DTO.getEmlTmpltOid();
                if (newEmlTmpltOid == null) {
                    throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "이메일 템플릿 번호 생성 실패");
                }

                // 3. 기존 파일 레코드를 새 row에 복사
                fileService.copyFilesByTablePk(TABLE_EMAIL_TEMPLATE, oldEmlTmpltOid, newEmlTmpltOid, userId);

                // 4. 삭제 요청된 파일 처리 (새로 복사된 파일 중에서 삭제)
                if (!CollectionUtils.isEmpty(admin901DTO.getDeleteAttachNos())) {
                    fileService.deleteFilesByFileNos(admin901DTO.getDeleteAttachNos(), userId);
                }
                if (!CollectionUtils.isEmpty(admin901DTO.getDeleteEditorAttachNos())) {
                    fileService.deleteFilesByFileNos(admin901DTO.getDeleteEditorAttachNos(), userId);
                }

                // 5. 새로 업로드된 파일이 있으면 추가 저장
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> attachedFiles = (List<Map<String, Object>>) egovMap.get("attachedFiles");
                if (!CollectionUtils.isEmpty(attachedFiles)) {
                    fileService.saveFilesByType(attachedFiles, newEmlTmpltOid, userId, TABLE_EMAIL_TEMPLATE);
                }
            }

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("upsert email template error", e);
            throw new BusinessException(ErrorCode.DATABASE_ERROR, "이메일 템플릿 저장 중 오류 발생");
        }
    }

    @Override
    public void deleteAdmin901(Admin901DeleteDTO admin901DeleteDTO) {
        log.debug("delete email templates: {}", admin901DeleteDTO.getEmlTmpltOids());
        try {
            int result = admin901Mapper.deleteAdmin901(admin901DeleteDTO);
            if(result == 0) {
                throw new BusinessException(ErrorCode.DATABASE_ERROR, "이메일 템플릿 삭제에 실패했습니다.");
            }

            // 공통 파일 테이블에서 파일 삭제
            fileService.deleteFilesByTable(TABLE_EMAIL_TEMPLATE, admin901DeleteDTO.getEmlTmpltOid(), admin901DeleteDTO.getMdfcnId());
        } catch(BusinessException e) {
            throw e;
        } catch(Exception e) {
            throw new BusinessException(ErrorCode.DATABASE_ERROR, "이메일 템플릿 삭제 중 오류 발생");
        }
    }

    @Override
    public ExcelExportResult admin901ExportExcel(EgovMap cond) throws IOException {
        List<Admin901ExcelDTO> admin901List = admin901Mapper.selectAdmin901ExcelList(cond);
        if(admin901List == null || admin901List.isEmpty()) {
            throw new BusinessException(ErrorCode.EXCEL_DOWNLOAD_NO_DATA, "엑셀 데이터가 존재하지 않습니다.");
        }

        String pageId = (String) cond.get("pageId");
        byte[] bytes = excelComponent.excelExportByPage(pageId, admin901List);

        ExcelPageConfigDTO pageInfo = excelConfig.getPages().get(pageId);

        String title = pageInfo.getTitle();
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String fileName = title + "_" + date + ".xlsx";

        return new ExcelExportResult(fileName, bytes);
    }

    @Override
    public void sendEmail(Admin901EmailDTO admin901EmailDTO) {
        Admin901VO emailTemplate = admin901Mapper.selectAdmin901(admin901EmailDTO.getEmlTmpltOid());

        // 입력된 이메일 목록
        String[] inputEmails = admin901EmailDTO.getEmails();

        // user에 존재하면서 send_email_yn = 'N'인 이메일 조회
        List<String> excludedEmails = admin901Mapper.selectExcludedEmails(
                Arrays.asList(inputEmails),
                aesComponent.getSecretKey()
        );

        // 수신 거부 이메일 제외
        String[] filteredEmails = Arrays.stream(inputEmails)
                .filter(email -> !excludedEmails.contains(email.toLowerCase()))
                .toArray(String[]::new);

        // 발송할 이메일이 없으면 종료
        if (filteredEmails.length == 0) {
            log.info("발송할 이메일이 없습니다.");
            return;
        }

        // 여러 수신자에게 개별 전송 및 로그 기록
        SendEmailDto sendEmailDto = new SendEmailDto();
        sendEmailDto.setEmlTmpltOid(admin901EmailDTO.getEmlTmpltOid());
        sendEmailDto.setEmails(filteredEmails);
        sendEmailDto.setEmlTmpltTtl(emailTemplate.getEmlTmpltTtl());
        sendEmailDto.setEmlTmpltCn(emailTemplate.getEmlTmpltCn());
        auditService.sendEmailToMultipleRecipients(sendEmailDto);
    }

}
