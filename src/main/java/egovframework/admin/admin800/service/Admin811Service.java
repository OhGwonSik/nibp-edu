package egovframework.admin.admin800.service;

import com.github.pagehelper.PageInfo;
import egovframework.admin.admin800.domain.Admin811VO;
import egovframework.admin.admin800.domain.Admin811filterDto;
import egovframework.common.excel.domain.ExcelExportResult;

import java.io.IOException;

public interface Admin811Service {
    /**
     * 개인정보 처리 로그 조회
     * @param filter 검색 조건
     * @return 개인정보 처리 로그 목록
     */
    PageInfo<Admin811VO> selectPersonalInfoProcLogWithFilter(Admin811filterDto filter);

    ExcelExportResult admin811ExportExcel(Admin811filterDto filter) throws IOException;
}
