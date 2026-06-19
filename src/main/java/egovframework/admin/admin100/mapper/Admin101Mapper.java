package egovframework.admin.admin100.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.admin.admin100.domain.Admin101ResponseDto;
import egovframework.admin.admin100.domain.Admin101_1ReqeustUserDetailDto;
import egovframework.admin.admin100.domain.Admin101_1ResponseUserDetailDto;
import egovframework.admin.admin100.domain.Admin101_1UpdateUserDetailDto;
import egovframework.admin.admin100.domain.Admin101filterDto;
import egovframework.common.auth.domain.CheckUserEmailRequestDto;

@Mapper
public interface Admin101Mapper {	
	List<Admin101ResponseDto> selectUserWithFilter(@Param("filter") Admin101filterDto filter, @Param("aesKey") String aesKey);	
	Admin101_1ResponseUserDetailDto selectAdmin101_1UserDetail(@Param("detail") Admin101_1ReqeustUserDetailDto admin101_1RequestUserDetailDto, @Param("aesKey") String aesKey);
	Integer checkUserEmail(@Param("detail") CheckUserEmailRequestDto checkEmailRequestDto, @Param("aesKey") String aesKey);
	int updateAdmin101UserDetail(Admin101_1UpdateUserDetailDto admin101_1UpdateUserDetailDto);
}
