package egovframework.admin.admin700.service.impl;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.stereotype.Service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import egovframework.admin.admin700.domain.Admin702DTO;
import egovframework.admin.admin700.domain.Admin702VO;
import egovframework.admin.admin700.mapper.Admin702Mapper;
import egovframework.admin.admin700.service.Admin702Service;
import egovframework.common.component.AESComponent;
import egovframework.common.excel.component.ExcelComponent;
import egovframework.common.excel.domain.ExcelConfig;
import egovframework.common.excel.domain.ExcelExportResult;
import egovframework.common.excel.domain.ExcelPageConfigDTO;
import egovframework.common.exception.BusinessException;
import egovframework.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class Admin702ServiceImpl extends EgovAbstractServiceImpl implements Admin702Service {
	private final Admin702Mapper admin702Mapper;
    private final ExcelComponent excelComponent;
    private final ExcelConfig excelConfig;
	private final AESComponent aesComponent;
	
	@Override
	public PageInfo<Admin702VO> selectAdmin702List(EgovMap egovMap) {
		int page = Integer.parseInt(String.valueOf(egovMap.get("page") == null ? 1 : egovMap.get("page")));
		int size = Integer.parseInt(String.valueOf(egovMap.get("size") == null ? 10 : egovMap.get("size")));

		PageHelper.startPage(page, size);
		
		List<Admin702VO> list = admin702Mapper.selectAdmin702List(egovMap);
		return new PageInfo<>(list);
	}
	
	@Override
	public PageInfo<Admin702DTO> selectAdmin702DetailList(EgovMap egovMap) {
		int page = Integer.parseInt(String.valueOf(egovMap.get("page") == null ? 1 : egovMap.get("page")));
		int size = Integer.parseInt(String.valueOf(egovMap.get("size") == null ? 10 : egovMap.get("size")));

		PageHelper.startPage(page, size);
		
		List<Admin702DTO> list = admin702Mapper.selectAdmin702DetailList(egovMap, aesComponent.getSecretKey());
		return new PageInfo<>(list);
	}	

	@Override
	public void executeCourseStatisticsBatch() {
		
		int count = admin702Mapper.insertCourseStatistics();
		
		log.info("교육 통계 생성 건수 = {}", count);
		
	}

	@Override
	public ExcelExportResult admin702ExportExcel(EgovMap param) throws IOException {
		List<Admin702VO> admin702List = admin702Mapper.selectAdmin702List(param);
	    if (admin702List == null || admin702List.isEmpty()) {
	        throw new BusinessException(ErrorCode.EXCEL_DOWNLOAD_NO_DATA, "엑셀 데이터가 존재하지 않습니다.");
	    }
	    
	    String pageId = (String) param.get("pageId");
	    	    
	    byte[] bytes = excelComponent.excelExportByPage(pageId, admin702List);
	    
	    ExcelPageConfigDTO pageInfo = excelConfig.getPages().get(pageId);
	    
	    String title = pageInfo.getTitle();
	    String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
	    String fileName = title + "_" + date + ".xlsx";
	    
		return new ExcelExportResult(fileName, bytes);
	}
}
