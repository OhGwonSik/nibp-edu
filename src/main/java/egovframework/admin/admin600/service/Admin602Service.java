package egovframework.admin.admin600.service;

import java.io.IOException;
import java.util.List;

import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import com.github.pagehelper.PageInfo;

import egovframework.admin.admin600.domain.Admin602DetailDTO;
import egovframework.admin.admin600.domain.Admin602VO;

public interface Admin602Service {
    PageInfo<Admin602VO> selectEduDataList(EgovMap egovMap);

    Admin602DetailDTO selectEduData(Long eduDataOid);

    List<String> selectEduDataCategoryList();

    int insertEduData(EgovMap egovMap) throws IOException;

    int updateEduData(EgovMap egovMap) throws IOException;

    void updateEduDataInqCnt(Long eduDataOid);

    int deleteEduData(Long eduDataOid);
}
