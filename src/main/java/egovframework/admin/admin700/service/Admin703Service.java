package egovframework.admin.admin700.service;

import java.io.IOException;
import java.util.List;

import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import com.github.pagehelper.PageInfo;

import egovframework.admin.admin700.domain.Admin703VO;
import egovframework.common.excel.domain.ExcelExportResult;

public interface Admin703Service {
    PageInfo<Admin703VO> selectAdmin703List(EgovMap egovMap);
    ExcelExportResult admin703ExportExcel(EgovMap param) throws IOException;
}
