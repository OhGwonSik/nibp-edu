package egovframework.admin.admin600.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.stereotype.Service;

import egovframework.admin.admin600.domain.Admin613VO;
import egovframework.admin.admin600.mapper.Admin613Mapper;
import egovframework.admin.admin600.service.Admin613Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class Admin613ServiceImpl extends EgovAbstractServiceImpl implements Admin613Service{
	private final Admin613Mapper admin613Mapper;

	@Override
	public List<Admin613VO> selectPopupNoticeList(EgovMap egovMap) {
		return admin613Mapper.selectPopupNoticeList(egovMap);
	}

	@Override
	public void upsertPopupNotice(EgovMap egovMap) {
		// 추가 선 검증로직 반영.(중복, 기타 검증 로직)
		try {
			int insertResult = admin613Mapper.insertPopupNotice(egovMap);
			if(insertResult == 0) {
				throw new RuntimeException(); // 나중에 커스텀 exception으로 대체
			}
			
			int updateResult = admin613Mapper.updatePopupNotice(egovMap);
			if(updateResult == 0) {
				throw new RuntimeException(); // 나중에 커스텀 exception으로 대체
			}			
			
			int deleteResult = admin613Mapper.deletePopupNotice(egovMap);
			if(deleteResult == 0) {
				throw new RuntimeException(); // 나중에 커스텀 exception으로 대체
			}
		} catch(Exception e) {
			log.debug("exception => {}", e.getStackTrace().toString());
		}
		
	}
}
