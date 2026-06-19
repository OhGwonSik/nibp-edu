package egovframework.admin.admin200.service;

import com.github.pagehelper.PageInfo;
import egovframework.admin.admin200.domain.Admin201SaveDTO;
import egovframework.admin.admin200.domain.Admin201UpsertDTO;
import egovframework.admin.admin200.domain.Admin201VO;
import egovframework.admin.admin200.dto.Admin201DTO;
import egovframework.admin.admin200.dto.Admin201EmailDTO;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;


public interface Admin201Service {
    List<Admin201VO> selectAdmin201List(EgovMap egovMap);
    PageInfo<EgovMap> selectAdmin201Page(EgovMap cond);
    List<EgovMap> selectAdmin201SatisfactionSurveyList(EgovMap egovMap);
    int insertAdmin201Survey(Admin201SaveDTO admin201SaveDTO, MultipartFile file) throws IOException;
    int upsertAdmin201Survey(Admin201UpsertDTO Admin201UpsertDTO, MultipartFile file) throws IOException;
    void upsertAdmin201(EgovMap egovMap);
    Admin201DTO selectAdmin201Detail(EgovMap egovMap);
    int deleteAdmin201(Long crclmOid);
    ResponseEntity<Resource> downloadAdmin201Thumbnail(Long courseThumbNo);
    List<Admin201EmailDTO> selectUserListForAlarm(Long crclmOid);
}
