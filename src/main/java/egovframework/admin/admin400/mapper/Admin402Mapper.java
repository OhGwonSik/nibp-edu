package egovframework.admin.admin400.mapper;

import egovframework.admin.admin400.domain.Admin402DTO;
import egovframework.admin.admin400.domain.Admin402EmailDTO;
import egovframework.admin.admin400.domain.Admin402KdcaExcelDTO;
import egovframework.admin.admin400.domain.Admin402ReportDTO;
import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import java.util.List;

@Mapper
public interface Admin402Mapper {
	public List<Admin402DTO> selectAdmin402List(@Param("filter") EgovMap egovMap, @Param("aesKey") String aesKey);
	public Admin402ReportDTO selectAdmin402Report(EgovMap egovMap);
	public List<Admin402KdcaExcelDTO> selectAdmin402CourseDataListForKdca(@Param("param") EgovMap egovMap, @Param("secretKey") String secretKey);
    public List<Admin402EmailDTO> selectUserListForAlarm(@Param("applyNos") List<Long> applyNos, @Param("aesKey") String aesKey);
}
