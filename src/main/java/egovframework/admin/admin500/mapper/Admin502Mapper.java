package egovframework.admin.admin500.mapper;

import java.util.List;
import java.util.Map;

import org.egovframe.rte.psl.dataaccess.mapper.Mapper;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import egovframework.admin.admin500.domain.Admin502DTO;
import egovframework.admin.admin500.domain.Admin502QuestionDTO;
import egovframework.admin.admin500.domain.Admin502RawDataDTO;
import egovframework.admin.admin500.domain.Admin502RespondentDTO;
import egovframework.admin.admin500.domain.Admin502VO;

@Mapper
public interface Admin502Mapper {

	/**
	 * 설문 응답 결과 조회
	 * @param srvyOid 설문 번호
	 * @return List<Map<String, Object>> 설문 응답 결과
	 */
	List<Map<String, Object>> selectAdmin502ResultList(Long srvyOid);
	
	/**
	 * 교육/설문 기본 정보 조회
	 * @param srvyOid 설문 번호
	 * @return Map<String, Object> 교육 정보 상세
	 */
	Map<String, Object> selectAdmin502BasicInfo(Admin502DTO admin502DTO);
	
	public List<Admin502QuestionDTO> selectSurveyQuestionList(Admin502DTO admin502DTO);
	
	public List<Admin502RawDataDTO> selectSurveyRawDataList(Admin502DTO admin502DTO);

	public List<Admin502VO> selectAdmin502List(EgovMap egovMap);
	
	public List<Admin502RespondentDTO> selectSurveyRespondentList(Admin502RespondentDTO admin502RespondentDTO);
	
	public int deleteSurveyRespondents(Admin502RespondentDTO admin502RespondentDTO);
}
