package egovframework.portal.survey.service;

import java.io.IOException;
import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

import com.github.pagehelper.PageInfo;

import egovframework.admin.admin500.domain.Admin501SurveyDTO;
import egovframework.portal.survey.dto.SurveyInfoDTO;
import egovframework.portal.survey.dto.SurveyInfoFilterDTO;
import egovframework.portal.survey.dto.SurveyParticipateDTO;
import egovframework.portal.survey.dto.SurveySubmitReqDTO;

public interface SurveyService {
	
    PageInfo<SurveyInfoDTO> selectSurveyListWithFilter(SurveyInfoFilterDTO filter);
    
    Admin501SurveyDTO selectUserSurveyDetail(SurveyInfoDTO surveyInfoDTO);
    
    int insertSurveyResponse(SurveySubmitReqDTO surveySubmitReqDTO, Map<String, MultipartFile> fileMap) throws IOException ;
    
    String selectSurveyParticipatedYn(SurveyParticipateDTO surveyParticipateDTO);
}
