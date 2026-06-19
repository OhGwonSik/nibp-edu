package egovframework.admin.admin100.service;

import com.github.pagehelper.PageInfo;

import egovframework.admin.admin100.domain.Admin101ResponseDto;
import egovframework.admin.admin100.domain.Admin101_1ReqeustUserDetailDto;
import egovframework.admin.admin100.domain.Admin101_1ResponseUserDetailDto;
import egovframework.admin.admin100.domain.Admin101_1UpdateUserDetailDto;
import egovframework.admin.admin100.domain.Admin101filterDto;
import egovframework.common.auth.domain.CheckUserEmailRequestDto;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface Admin101Service {
	PageInfo<Admin101ResponseDto> selectUserWithFilter(Admin101filterDto filter);
	Admin101_1ResponseUserDetailDto selectAdmin101_1UserDetail(Admin101_1ReqeustUserDetailDto admin101_1RequestUserDetailDto);
	boolean checkUserEmail(CheckUserEmailRequestDto checkEmailRequestDto);
	Admin101_1ResponseUserDetailDto updateAdmin101UserDetail(Admin101_1UpdateUserDetailDto admin101_1RequestUserDetailDto, List<MultipartFile> uploadFiles);
}
