package egovframework.admin.admin900.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import egovframework.admin.admin900.domain.Admin902ExcelDTO;
import egovframework.admin.admin900.domain.Admin902FilterDTO;
import egovframework.admin.admin900.domain.Admin902VO;
import egovframework.admin.admin900.mapper.Admin902Mapper;
import egovframework.admin.admin900.service.Admin902Service;
import egovframework.common.component.AESComponent;
import egovframework.common.excel.component.ExcelComponent;
import egovframework.common.excel.domain.ExcelConfig;
import egovframework.common.excel.domain.ExcelExportResult;
import egovframework.common.excel.domain.ExcelPageConfigDTO;
import egovframework.common.exception.BusinessException;
import egovframework.common.exception.ErrorCode;
import egovframework.common.util.MaskingUtil;
import egovframework.common.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * @ClassName : Admin902ServiceImpl.java
 * @Description : 이메일 발송이력 관리 서비스 구현체
 *
 * @author : balee
 * @since  : 2026. 01. 05
 * @version : 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class Admin902ServiceImpl extends EgovAbstractServiceImpl implements Admin902Service {
    private final Admin902Mapper admin902Mapper;
    private final ExcelComponent excelComponent;
    private final ExcelConfig excelConfig;
    private final AESComponent aesComponent;
    private final MaskingUtil maskingUtil;

    @Override
    public PageInfo<Admin902VO> selectAdmin902List(Admin902FilterDTO filter) {
        PageHelper.startPage(filter.getPage(), filter.getSize(), filter.getSortBy());
        List<Admin902VO> admin902List = admin902Mapper.selectAdmin902List(filter, aesComponent.getSecretKey());

        if (SecurityUtil.getUser() != null && "N".equals(SecurityUtil.getUser().getPrvcUseYn())) {
            List<Admin902VO> maskedList = maskingUtil.maskList(admin902List);
            return new PageInfo<>(maskedList);
        }
        return new PageInfo<>(admin902List);
    }

    @Override
    public Admin902VO selectAdmin902(Long emllSndngHstryOid) {
        Admin902VO result = admin902Mapper.selectAdmin902(emllSndngHstryOid, aesComponent.getSecretKey());

        if (SecurityUtil.getUser() != null && "N".equals(SecurityUtil.getUser().getPrvcUseYn())) {
            return maskingUtil.mask(result);
        }
        return result;
    }

    @Override
    public ExcelExportResult admin902ExportExcel(EgovMap cond) throws IOException {
        List<Admin902ExcelDTO> admin902List = admin902Mapper.selectAdmin902ExcelList(cond, aesComponent.getSecretKey());
        if(admin902List == null || admin902List.isEmpty()) {
            throw new BusinessException(ErrorCode.EXCEL_DOWNLOAD_NO_DATA, "엑셀 데이터가 존재하지 않습니다.");
        }

        String pageId = (String) cond.get("pageId");
        byte[] bytes = null;
        if (SecurityUtil.getUser() != null && "N".equals(SecurityUtil.getUser().getPrvcUseYn())) {
            List<Admin902ExcelDTO> maskedList = maskingUtil.maskList(admin902List);
            bytes = excelComponent.excelExportByPage(pageId, maskedList);
        } else {
            bytes = excelComponent.excelExportByPage(pageId, admin902List);
        }

        ExcelPageConfigDTO pageInfo = excelConfig.getPages().get(pageId);

        String title = pageInfo.getTitle();
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String fileName = title + "_" + date + ".xlsx";

        return new ExcelExportResult(fileName, bytes);
    }
}
