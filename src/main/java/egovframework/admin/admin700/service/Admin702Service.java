package egovframework.admin.admin700.service;

import java.io.IOException;

import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import com.github.pagehelper.PageInfo;

import egovframework.admin.admin700.domain.Admin702DTO;
import egovframework.admin.admin700.domain.Admin702VO;
import egovframework.common.excel.domain.ExcelExportResult;

public interface Admin702Service {
    PageInfo<Admin702VO> selectAdmin702List(EgovMap egovMap);
    PageInfo<Admin702DTO> selectAdmin702DetailList(EgovMap egovMap);
    ExcelExportResult admin702ExportExcel(EgovMap param) throws IOException;
    void executeCourseStatisticsBatch();
}
