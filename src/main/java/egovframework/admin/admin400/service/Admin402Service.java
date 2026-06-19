package egovframework.admin.admin400.service;

import com.github.pagehelper.PageInfo;
import egovframework.admin.admin400.domain.Admin402DTO;
import egovframework.admin.admin400.domain.Admin402EmailDTO;
import egovframework.common.excel.domain.ExcelExportResult;
import net.sf.jasperreports.engine.JRException;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.util.List;

public interface Admin402Service {
    PageInfo<Admin402DTO> selectAdmin402List(EgovMap egovMap);
    ResponseEntity<byte[]> selectAdmin402Report(EgovMap egovMap) throws JRException;
    ExcelExportResult admin402ExportExcel(EgovMap param) throws IOException;
    ExcelExportResult admin402ExportKdcaExcel(EgovMap param) throws IOException;
    boolean uploadAttendanceToExcel(EgovMap param);
    List<Admin402EmailDTO> selectUserListForAlarm(List<Long> crclmAplyOid);
}

