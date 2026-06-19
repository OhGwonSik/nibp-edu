package egovframework.admin.admin100.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.admin.admin100.domain.Admin102ResponseDto;
import egovframework.admin.admin100.domain.Admin102_1ReqeustUserDetailDto;
import egovframework.admin.admin100.domain.Admin102_1ResponseUserDetailDto;
import egovframework.admin.admin100.domain.Admin102filterDto;

@Mapper
public interface Admin102Mapper {
	List<Admin102ResponseDto> selectUserWithFilter(@Param("filter") Admin102filterDto filter, @Param("secretKey") String secretKey);
	Admin102_1ResponseUserDetailDto selectAdmin102_1UserDetail(Admin102_1ReqeustUserDetailDto admin102_1RequestUserDetailDto);
	int updateExpiredUser(List<Long> userOids);
}
