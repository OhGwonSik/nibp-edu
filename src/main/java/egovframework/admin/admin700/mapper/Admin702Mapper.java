package egovframework.admin.admin700.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import egovframework.admin.admin700.domain.Admin702DTO;
import egovframework.admin.admin700.domain.Admin702VO;

@Mapper
public interface Admin702Mapper {
	public List<Admin702VO> selectAdmin702List(EgovMap egovMap);
	
	public List<Admin702DTO> selectAdmin702DetailList(@Param("params") EgovMap egovMap, @Param("secretKey") String secretKey);
	
	public int insertCourseStatistics();
}
