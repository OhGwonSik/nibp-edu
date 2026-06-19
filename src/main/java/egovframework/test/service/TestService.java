package egovframework.test.service;

import java.util.List;

import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import egovframework.test.domain.TestVO;

public interface TestService {
    List<TestVO> selectTestList(EgovMap egovMap);
    void upsertTest(EgovMap egovMap);
}
