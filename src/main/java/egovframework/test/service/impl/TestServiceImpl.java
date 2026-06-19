package egovframework.test.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.stereotype.Service;

import egovframework.test.domain.TestVO;
import egovframework.test.mapper.TestMapper;
import egovframework.test.service.TestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TestServiceImpl extends EgovAbstractServiceImpl implements TestService {
	private final TestMapper testMapper;
	
	@Override
	public List<TestVO> selectTestList(EgovMap egovMap) {
		// 추가 로직 있을 시 반영
		return testMapper.selectTestList(egovMap);
	}

	@Override
	public void upsertTest(EgovMap egovMap) {
		// 추가 선 검증로직 반영.(중복, 기타 검증 로직)
		
		try {
			int insertResult = testMapper.insertTest(egovMap);
			if(insertResult == 0) {
				throw new RuntimeException(); // 나중에 커스텀 exception으로 대체
			}
			
			int updateResult = testMapper.updateTest(egovMap);
			if(updateResult == 0) {
				throw new RuntimeException(); // 나중에 커스텀 exception으로 대체
			}			
			
			int deleteResult = testMapper.deleteTest(egovMap);
			if(deleteResult == 0) {
				throw new RuntimeException(); // 나중에 커스텀 exception으로 대체
			}
		} catch(Exception e) {
			log.debug("exception => {}", e.getStackTrace().toString());
		}
	}
}
