package egovframework.admin.admin200.service;

import com.github.pagehelper.PageInfo;
import egovframework.admin.admin200.domain.*;
import egovframework.admin.admin200.dto.AttendanceDTO;
import egovframework.common.excel.domain.ExcelExportResult;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

public interface Admin202Service {
	PageInfo<Admin202DTO> selectAdmin202List(EgovMap egovMap);
    Admin202DTO selectAdmin202Detail(EgovMap egovMap);
    PageInfo<Admin202VO> selectAdmin202UserDetailList(EgovMap egovMap);
    PageInfo<Admin202DTO> selectAvailableUserList(EgovMap egovMap);
    int updateUserAplyStts(List<Admin202_2DTO> admin202_2DTO);
    int insertUserCourseRegist(List<Admin202_3DTO> admin202_3DTO);
    Admin202CompletionDTO selectCompletionInfo(EgovMap egovMap);
    int updateCompletionUser(Admin202_3DTO admin202_3DTO);
    int updateCompletionAll(Admin202_3DTO admin202_3DTO);
    Admin202DTO selectApplyUserDetailData(EgovMap egovMap);
    ExcelExportResult admin202ExportExcel(EgovMap param) throws IOException;
    void admin201ImportExcel(MultipartFile file, Long crclmOid) throws Exception;
    boolean isAttendanceUploadable(Long crclmOid) throws Exception;
    List<AttendanceDTO> getAttendanceMapByCrclmOid(int crclmOid);
    ExcelExportResult admin201ExportExcel(EgovMap cond) throws IOException;
    int cancelCompletion(@Valid Admin202_3DTO admin2023DTO);
}
