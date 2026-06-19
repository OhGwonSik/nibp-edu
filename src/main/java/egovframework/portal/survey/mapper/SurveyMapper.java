package egovframework.portal.survey.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.admin.admin500.domain.Admin501SurveyDTO;
import egovframework.admin.admin500.domain.SurveyOptionDTO;
import egovframework.admin.admin500.domain.SurveyQuestionDTO;
import egovframework.portal.survey.dto.SurveyInfoDTO;
import egovframework.portal.survey.dto.SurveyInfoFilterDTO;
import egovframework.portal.survey.dto.SurveyParticipateDTO;
import egovframework.portal.survey.dto.SurveyRespDTO;
import egovframework.portal.survey.dto.SurveySubmitReqDTO;

@Mapper
public interface SurveyMapper {

	public List<SurveyInfoDTO> selectSurveyListWithFilter(SurveyInfoFilterDTO surveyInfoFilterDTO);
	
	public Admin501SurveyDTO selectUserSurveyDetail(SurveyInfoDTO surveyInfoDTO);
	
	public List<SurveyQuestionDTO> selectUserSurveyQstList(SurveyInfoDTO surveyInfoDTO);
	
	public List<SurveyOptionDTO> selectUserOptList(@Param("qstNoList") List<Long> qstNoList);
	
	public int insertSurveyRspd(SurveySubmitReqDTO surveySubmitReqDTO);
	
	public int insertSurveyResp(SurveyRespDTO surveyRespDTO);
	
	public Map<String, Object> selectSurveyDateInfo(SurveyParticipateDTO surveyParticipateDTO);
	public int selectHasCourseAndSurvey(SurveyParticipateDTO surveyParticipateDTO);
	public int selectCourseParticipatedYn(SurveyParticipateDTO surveyParticipateDTO);
	public int selectSurveyParticipatedYn(SurveyParticipateDTO surveyParticipateDTO);
	
	public int updateCourseUserSurveySubmit(SurveySubmitReqDTO surveySubmitReqDTO);
	
	public String selectSurveyFnshYn(SurveySubmitReqDTO surveySubmitReqDTO);
	
	public int selectSurveyFullAttendanceUser(SurveySubmitReqDTO surveySubmitReqDTO);
	
	public int updateSurveyUserCompletion(SurveySubmitReqDTO surveySubmitReqDTO);
	
	public int updateSurveyCourseCompletion(SurveySubmitReqDTO surveySubmitReqDTO);
}
