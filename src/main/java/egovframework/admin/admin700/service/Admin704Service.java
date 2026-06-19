package egovframework.admin.admin700.service;

import java.io.IOException;

import com.github.pagehelper.PageInfo;

import egovframework.admin.admin700.domain.Admin704SearchDTO;
import egovframework.admin.admin700.domain.Admin704VO;
import egovframework.common.excel.domain.ExcelExportResult;

public interface Admin704Service {
     PageInfo<Admin704VO> selectAdmin704List(Admin704SearchDTO params);
     ExcelExportResult admin704ExportExcel(Admin704SearchDTO params) throws IOException;
}
