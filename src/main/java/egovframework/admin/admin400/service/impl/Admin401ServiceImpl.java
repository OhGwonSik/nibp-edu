package egovframework.admin.admin400.service.impl;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.stereotype.Service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import egovframework.admin.admin400.domain.Admin401DTO;
import egovframework.admin.admin400.domain.Admin401DetailDTO;
import egovframework.admin.admin400.mapper.Admin401Mapper;
import egovframework.admin.admin400.service.Admin401Service;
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

@Service
@RequiredArgsConstructor
public class Admin401ServiceImpl extends EgovAbstractServiceImpl implements Admin401Service {
    private final Admin401Mapper mapper;
    private final ExcelComponent excelComponent;
    private final ExcelConfig excelConfig;
	private final MaskingUtil maskingUtil;
	private final AESComponent aesComponent;
    

    @Override
    public PageInfo<Admin401DTO> selectAdmin401List(EgovMap cond, int page, int size) {
        // page: 1-base, size: >0
        PageHelper.startPage(Math.max(page,1), Math.max(size,1), true);
        List<Admin401DTO> rows = mapper.selectAdmin401List(cond, aesComponent.getSecretKey());
        
		if(SecurityUtil.getUser() != null && "N".equals(SecurityUtil.getUser().getPrvcUseYn())) {
			List<Admin401DTO> maskedList = rows;
			maskedList = maskingUtil.maskList(rows);
			return new PageInfo<>(maskedList);
		}        
        return new PageInfo<>(rows);
    }

    @Override
    public Admin401DTO selectAdmin401Profile(Long userOid) {
    	Admin401DTO data = mapper.selectAdmin401Profile(userOid, aesComponent.getSecretKey());

		Admin401DTO maskedData = data;
		if(SecurityUtil.getUser() != null && "N".equals(SecurityUtil.getUser().getPrvcUseYn())) {
			maskedData = maskingUtil.mask(data);
		} 
        return maskedData;
    }

    @Override
    public PageInfo<Admin401DetailDTO> selectAdmin401DetailList(EgovMap cond, int page, int size) {
        PageHelper.startPage(Math.max(page,1), Math.max(size,1), true);
        List<Admin401DetailDTO> rows = mapper.selectAdmin401DetailList(cond);
        
		List<Admin401DetailDTO> maskedList = rows;
		if(SecurityUtil.getUser() != null && "N".equals(SecurityUtil.getUser().getPrvcUseYn())) {
			maskedList = maskingUtil.maskList(rows);
		}
        return PageInfo.of(maskedList);
    }

	@Override
	public ExcelExportResult admin401ExportExcel(EgovMap cond) throws IOException{
		
		List<Admin401DTO> admin401List = mapper.selectAdmin401List(cond, aesComponent.getSecretKey());
	    if (admin401List == null || admin401List.isEmpty()) {
	        throw new BusinessException(ErrorCode.EXCEL_DOWNLOAD_NO_DATA, "엑셀 데이터가 존재하지 않습니다.");
	    }
	    
	    List<Admin401DTO> maskedList = admin401List;
		if(SecurityUtil.getUser() != null && "N".equals(SecurityUtil.getUser().getPrvcUseYn())) {
			maskedList = maskingUtil.maskList(admin401List);
		} 	
		
	    String pageId = (String) cond.get("pageId");
	    	    
	    byte[] bytes = excelComponent.excelExportByPage(pageId, maskedList);
	    
	    ExcelPageConfigDTO pageInfo = excelConfig.getPages().get(pageId);
	    
	    String title = pageInfo.getTitle();
	    String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
	    String fileName = title + "_" + date + ".xlsx";
	    
		return new ExcelExportResult(fileName, bytes);
	}
}
