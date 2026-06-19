package egovframework.admin.admin400.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import egovframework.admin.admin400.domain.Admin401DTO;
import egovframework.admin.admin400.domain.Admin401DetailDTO;

@Mapper
public interface Admin401Mapper {
    int insertAdmin401(Object parameterObject);
    int updateAdmin401(Object parameterObject);
    int deleteAdmin401(Object parameterObject);

    int countAdmin401List(EgovMap egovMap);
    List<Admin401DTO> selectAdmin401List(@Param("egovMap") EgovMap egovMap, @Param("secretKey") String secretKey);  // row: user 기본 + 오/온 수료수

    Admin401DTO selectAdmin401Profile(@Param("userOid") Long userOid, @Param("secretKey") String secretKey);

    int countAdmin401DetailList(EgovMap egovMap);          // { userOid, startDate, endDate }
    List<Admin401DetailDTO> selectAdmin401DetailList(EgovMap egovMap); // { userOid, startDate, endDate, offset, limit }
}
