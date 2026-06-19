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

import egovframework.admin.admin700.domain.Admin703VO;
import egovframework.admin.admin700.mapper.Admin703Mapper;
import egovframework.admin.admin700.service.Admin703Service;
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
public class Admin703ServiceImpl extends EgovAbstractServiceImpl implements Admin703Service {
	private final Admin703Mapper admin703Mapper;
    private final ExcelComponent excelComponent;
    private final ExcelConfig excelConfig;
	
	@Override
	public PageInfo<Admin703VO> selectAdmin703List(EgovMap egovMap) {
		int page = Integer.parseInt(String.valueOf(egovMap.get("page") == null ? 1 : egovMap.get("page")));
		int size = Integer.parseInt(String.valueOf(egovMap.get("size") == null ? 10 : egovMap.get("size")));

		PageHelper.startPage(page, size);
		
		List<Admin703VO> list = admin703Mapper.selectAdmin703List(egovMap);
		return new PageInfo<>(list);
	}

	@Override
	public ExcelExportResult admin703ExportExcel(EgovMap param) throws IOException {
		List<Admin703VO> admin703List = admin703Mapper.selectAdmin703List(param);
	    if (admin703List == null || admin703List.isEmpty()) {
	        throw new BusinessException(ErrorCode.EXCEL_DOWNLOAD_NO_DATA, "엑셀 데이터가 존재하지 않습니다.");
	    }

	    String pageId = (String) param.get("pageId");

	    byte[] bytes = excelComponent.excelExportByPage(pageId, admin703List);

	    ExcelPageConfigDTO pageInfo = excelConfig.getPages().get(pageId);

	    String title = pageInfo.getTitle();
	    String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
	    String fileName = title + "_" + date + ".xlsx";

		return new ExcelExportResult(fileName, bytes);
	}
}
