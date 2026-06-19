package egovframework.admin.admin700.service.impl;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.stereotype.Service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import egovframework.admin.admin700.domain.Admin703VO;
import egovframework.admin.admin700.domain.Admin704SearchDTO;
import egovframework.admin.admin700.domain.Admin704VO;
import egovframework.admin.admin700.mapper.Admin704Mapper;
import egovframework.admin.admin700.service.Admin704Service;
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
public class Admin704ServiceImpl extends EgovAbstractServiceImpl implements Admin704Service {
	private final Admin704Mapper admin704Mapper;
    private final ExcelComponent excelComponent;
    private final ExcelConfig excelConfig;
	
	@Override
	public PageInfo<Admin704VO> selectAdmin704List(Admin704SearchDTO params) {
		PageHelper.startPage(params.getPage(), params.getSize());
		List<Admin704VO> list = admin704Mapper.selectAdmin704List(params);
		return new PageInfo<>(list);
	}
	
	@Override
	public ExcelExportResult admin704ExportExcel(Admin704SearchDTO params) throws IOException {
		List<Admin704VO> admin704List = admin704Mapper.selectAdmin704List(params);
	    if (admin704List == null || admin704List.isEmpty()) {
	        throw new BusinessException(ErrorCode.EXCEL_DOWNLOAD_NO_DATA, "엑셀 데이터가 존재하지 않습니다.");
	    }

	    String pageId = params.getPageId();

	    byte[] bytes = excelComponent.excelExportByPage(pageId, admin704List);

	    ExcelPageConfigDTO pageInfo = excelConfig.getPages().get(pageId);

	    String title = pageInfo.getTitle();
	    String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
	    String fileName = title + "_" + date + ".xlsx";

		return new ExcelExportResult(fileName, bytes);
	}
}
