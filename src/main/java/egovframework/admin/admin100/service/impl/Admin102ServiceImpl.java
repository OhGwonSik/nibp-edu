package egovframework.admin.admin100.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import egovframework.admin.admin100.domain.Admin102ResponseDto;
import egovframework.admin.admin100.domain.Admin102_1ReqeustUserDetailDto;
import egovframework.admin.admin100.domain.Admin102_1ResponseUserDetailDto;
import egovframework.admin.admin100.domain.Admin102filterDto;
import egovframework.admin.admin100.mapper.Admin102Mapper;
import egovframework.admin.admin100.service.Admin102Service;
import egovframework.common.component.AESComponent;
import egovframework.common.util.MaskingUtil;
import egovframework.common.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class Admin102ServiceImpl extends EgovAbstractServiceImpl implements Admin102Service{
	private final Admin102Mapper admin102Mapper;
	private final AESComponent aesComponent;
	private final MaskingUtil maskingUtil;

	@Override
	public PageInfo<Admin102ResponseDto> selectUserWithFilter(Admin102filterDto filter) {
		if(filter.getPage() != null && filter.getPage() > 0 && filter.getSize() != null && filter.getSize() > 0) {
			PageHelper.startPage(filter.getPage(), filter.getSize(), filter.getSortBy());
		}

		if(filter.getMpno() != null) {
			filter.setMpno(filter.getMpno().trim().replaceAll("-", ""));
		}
		List<Admin102ResponseDto> userList = admin102Mapper.selectUserWithFilter(filter, aesComponent.getSecretKey());
		
		
		if(SecurityUtil.getUser() != null && "N".equals(SecurityUtil.getUser().getPrvcUseYn())) {
			List<Admin102ResponseDto> maskedList = new ArrayList<>();
			maskedList = maskingUtil.maskList(userList);
			return new PageInfo<>(maskedList);
		}

		return new PageInfo<>(userList);
	}

	@Override
	public Admin102_1ResponseUserDetailDto selectAdmin102_1UserDetail(Admin102_1ReqeustUserDetailDto admin102_1RequestUserDetailDto) {
		return admin102Mapper.selectAdmin102_1UserDetail(admin102_1RequestUserDetailDto);
	}

	@Override
	public void updateExpiredUser(List<Long> userOids) {
		int result = admin102Mapper.updateExpiredUser(userOids);
		if(result == 0) {
			throw new RuntimeException("휴면해제 실패");
		}
	}
}
