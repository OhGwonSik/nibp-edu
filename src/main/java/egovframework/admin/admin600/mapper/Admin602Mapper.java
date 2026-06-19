package egovframework.admin.admin600.mapper;

import java.util.List;

import org.egovframe.rte.psl.dataaccess.mapper.Mapper;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import egovframework.admin.admin600.domain.Admin602ContentDTO;
import egovframework.admin.admin600.domain.Admin602VO;

@Mapper
public interface Admin602Mapper {
    List<Admin602VO> selectEduDataList(EgovMap egovMap);

    Admin602VO selectEduData(Long eduDataOid);

    List<String> selectEduDataCategoryList();

    int insertEduData(EgovMap egovMap);

    int updateEduData(EgovMap egovMap);

    int updateEduDataInqCnt(Long eduDataOid);

    int deleteEduData(EgovMap egovMap);

    List<Admin602ContentDTO> selectAllEduDataContents();
}
