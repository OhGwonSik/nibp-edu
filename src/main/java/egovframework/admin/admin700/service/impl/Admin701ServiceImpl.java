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

import egovframework.admin.admin700.domain.Admin701VO;
import egovframework.admin.admin700.mapper.Admin701Mapper;
import egovframework.admin.admin700.service.Admin701Service;
import egovframework.common.excel.component.ExcelComponent;
import egovframework.common.excel.domain.ExcelExportResult;
import egovframework.common.exception.BusinessException;
import egovframework.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class Admin701ServiceImpl extends EgovAbstractServiceImpl implements Admin701Service {
	private final Admin701Mapper admin701Mapper;
	private final ExcelComponent excelComponent;

	@Override
	public PageInfo<Admin701VO> selectAdmin701List(EgovMap egovMap) {
		int page = Integer.parseInt(String.valueOf(egovMap.get("page") == null ? 1 : egovMap.get("page")));
		int size = Integer.parseInt(String.valueOf(egovMap.get("size") == null ? 10 : egovMap.get("size")));

		PageHelper.startPage(page, size);
		
		List<Admin701VO> list = admin701Mapper.selectAdmin701List(egovMap);
		return new PageInfo<>(list);
	}

	@Override
	public ExcelExportResult admin701ExportExcel(EgovMap params) throws IOException {
		List<Admin701VO> admin701List = admin701Mapper.selectAdmin701List(params);

		if (admin701List == null || admin701List.isEmpty()) {
			throw new BusinessException(ErrorCode.EXCEL_DOWNLOAD_NO_DATA, "엑셀 데이터가 존재하지 않습니다.");
		}

		// eduTrgtCd 가져오기 (검색 조건)
		String eduTrgtCd = (String) params.get("eduTrgtCd");
		if (eduTrgtCd == null || eduTrgtCd.isEmpty()) {
			eduTrgtCd = "GEN"; // 기본값
		}

		// 동적 컬럼 엑셀 생성
		byte[] bytes = excelComponent.createAdmin701Excel(eduTrgtCd, admin701List);

		String title = "교육생유형별통계";
		String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
		String fileName = title + "_" + date + ".xlsx";

		return new ExcelExportResult(fileName, bytes);
	}
}
