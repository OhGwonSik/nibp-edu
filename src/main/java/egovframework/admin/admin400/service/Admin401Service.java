package egovframework.admin.admin400.service;


import java.io.IOException;

import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import com.github.pagehelper.PageInfo;

import egovframework.admin.admin400.domain.Admin401DTO;
import egovframework.admin.admin400.domain.Admin401DetailDTO;
import egovframework.common.excel.domain.ExcelExportResult;

public interface Admin401Service {
    /** 수강자 목록 (페이징) */
    PageInfo<Admin401DTO> selectAdmin401List(EgovMap cond, int page, int size);

    /** 상세 상단 프로필 */
    Admin401DTO selectAdmin401Profile(Long userOid);

    /** 상세 하단 이력 (페이징) */
    PageInfo<Admin401DetailDTO> selectAdmin401DetailList(EgovMap cond, int page, int size);
    
    /** admin401ExportExcel */
    ExcelExportResult admin401ExportExcel(EgovMap param) throws IOException ;
}
