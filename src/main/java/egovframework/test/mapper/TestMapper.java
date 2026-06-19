package egovframework.test.mapper;

import java.util.List;

import org.egovframe.rte.psl.dataaccess.mapper.Mapper;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import egovframework.test.domain.TestVO;

@Mapper("TestMapper")
public interface TestMapper {
	public List<TestVO> selectTestList(EgovMap egovMap);
	
	public int insertTest(Object parameterObject);
	
	public int updateTest(Object parameterObject);
	
	public int deleteTest(Object parameterObject);
}
