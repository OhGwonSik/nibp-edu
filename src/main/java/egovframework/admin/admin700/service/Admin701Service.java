package egovframework.admin.admin700.service;

import java.io.IOException;
import java.util.List;

import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import com.github.pagehelper.PageInfo;

import egovframework.admin.admin700.domain.Admin701VO;
import egovframework.common.excel.domain.ExcelExportResult;

public interface Admin701Service {
	/**
	 * 교육생 유형별 통계 조회
	 * @param egovMap 검색 조건 (start_date, end_date)
	 * @return 교육 과정별 교육생 유형별 수료/미수료 통계 목록
	 */
	PageInfo<Admin701VO> selectAdmin701List(EgovMap egovMap);

	/**
	 * 교육생 유형별 통계 엑셀 다운로드
	 * @param params 검색 조건
	 * @return 엑셀 파일 바이트 배열
	 * @throws IOException 엑셀 생성 실패 시
	 */
	ExcelExportResult admin701ExportExcel(EgovMap params) throws IOException;
}
