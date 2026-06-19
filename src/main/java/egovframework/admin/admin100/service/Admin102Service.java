package egovframework.admin.admin100.service;

import java.util.List;

import com.github.pagehelper.PageInfo;
import egovframework.admin.admin100.domain.*;

public interface Admin102Service {
	PageInfo<Admin102ResponseDto> selectUserWithFilter(Admin102filterDto filter);
	Admin102_1ResponseUserDetailDto selectAdmin102_1UserDetail(Admin102_1ReqeustUserDetailDto admin102_1RequestUserDetailDto);
	void updateExpiredUser(List<Long> userOids);
}
