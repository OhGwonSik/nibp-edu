package egovframework.portal.survey.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import egovframework.admin.admin200.mapper.Admin202Mapper;
import egovframework.admin.admin200.service.impl.Admin202ServiceImpl;
import egovframework.admin.admin500.domain.Admin501SurveyDTO;
import egovframework.admin.admin500.domain.SurveyOptionDTO;
import egovframework.admin.admin500.domain.SurveyQuestionDTO;
import egovframework.common.constant.Constants;
import egovframework.common.exception.BusinessException;
import egovframework.common.exception.ErrorCode;
import egovframework.common.file.domain.FileDTO;
import egovframework.common.file.mapper.FileMapper;
import egovframework.common.file.service.FileService;
import egovframework.common.util.CryptoUtil;
import egovframework.common.util.RequestUtil;
import egovframework.common.util.SecurityUtil;
import egovframework.portal.survey.dto.*;
import egovframework.portal.survey.mapper.SurveyMapper;
import egovframework.portal.survey.service.SurveyService;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SurveyServiceImpl extends EgovAbstractServiceImpl implements SurveyService{
	
	private final SurveyMapper surveyMapper;
	private final FileMapper fileMapper;
	private final Admin202ServiceImpl admin202ServiceImpl;
	private final Admin202Mapper admin202Mapper;
	private final FileService fileService;
    private final CryptoUtil cryptoUtil; // 암호화
	
	@Override
	public PageInfo<SurveyInfoDTO> selectSurveyListWithFilter(SurveyInfoFilterDTO filter) {
        
        int page = (filter.getPage() != null) ? filter.getPage() : 1;
        int size = (filter.getSize() != null) ? filter.getSize() : 15;
        
        PageHelper.startPage(page, size, filter.getSortBy());
        Long userOid = null;
        
        if(SecurityUtil.getUser() != null) {
            userOid = SecurityUtil.getUser().getUserOid();
        }
        
		if(filter != null){
        	filter.setUserOid(userOid);
		}
        
        List<SurveyInfoDTO> surveyList = surveyMapper.selectSurveyListWithFilter(filter);

        return new PageInfo<>(surveyList);
	}

	@Override
	public Admin501SurveyDTO selectUserSurveyDetail(SurveyInfoDTO surveyInfoDTO) {
		//설문 조회
		Admin501SurveyDTO userSurveyDetail = surveyMapper.selectUserSurveyDetail(surveyInfoDTO);
	    if (userSurveyDetail == null) {
	        throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "설문을 찾을 수 없습니다.");
	    }
		
	    //문항 조회
	    List<SurveyQuestionDTO> qstList = surveyMapper.selectUserSurveyQstList(surveyInfoDTO);
	    if (qstList == null){
	    	qstList = new ArrayList<>();
	    } 
	    
	    List<Long> qstNoList = qstList.stream()
	            .map(SurveyQuestionDTO::getSrvyQitemOid)
	            .collect(Collectors.toList());
	    
	    List<SurveyOptionDTO> optList = new ArrayList<>();
		
	    if (!qstNoList.isEmpty()) {
	    	// 옵션 조회
	        optList = surveyMapper.selectUserOptList(qstNoList);

	        // qstNo별 그룹핑
	        Map<Long, List<SurveyOptionDTO>> optMap =
	                optList.stream().collect(Collectors.groupingBy(SurveyOptionDTO::getSrvyQitemOid));

	        // 문항에 옵션 매핑
	        for (SurveyQuestionDTO q : qstList) {
        		List<SurveyOptionDTO> options = optMap.getOrDefault(q.getSrvyQitemOid(), new ArrayList<>());
	        	
	        	// 옵션(항목)별 첨부파일 조회 로직 (IMG_SEL 대응)
	        	for (SurveyOptionDTO opt : options) {
					EgovMap optAttachParam = new EgovMap();
					optAttachParam.put("tblNm", "srvy_qitem_opt"); // 옵션 테이블
					optAttachParam.put("tblOid", opt.getSrvyQitemOptOid());    // 옵션 번호

					List<FileDTO> optAttachList = fileMapper.selectAttachmentFileByTableNameAndTablePk(optAttachParam);
					opt.setOptionAttach(optAttachList); // DTO에 파일 리스트 세팅
				}
	        	
	            q.setOptList(options);

				// 각 문항 자체의 첨부 파일 정보 조회
				EgovMap qstAttachParam = new EgovMap();
				qstAttachParam.put("tblNm", "srvy_qitem");
				qstAttachParam.put("tblOid", q.getSrvyQitemOid());

				List<FileDTO> qstAttachList = fileMapper.selectAttachmentFileByTableNameAndTablePk(qstAttachParam);

				q.setSurveyQstAttach(qstAttachList);
	        }
	    }

	    userSurveyDetail.setQstList(qstList);
	    
	    return userSurveyDetail;
	}

	@Override
	public int insertSurveyResponse(SurveySubmitReqDTO surveySubmitReqDTO, Map<String, MultipartFile> fileMap) throws IOException {
		int count = 0;
		
		String userId = Constants.SYSTEM_ID;
		Long userOid = null;
		
		if (SecurityUtil.getUser() != null) {
			userId = SecurityUtil.getUser().getUserId();
			userOid = SecurityUtil.getUser().getUserOid();
		}
		
		// 응답자 정보(srvy_rspd) 저장
		surveySubmitReqDTO.setUserOid(userOid);
		surveySubmitReqDTO.setRegId(userId);
		surveySubmitReqDTO.setMdfcnId(userId);
		
		//ip 추출 및 암호화
		surveySubmitReqDTO.setIpAddr(RequestUtil.getRemoteIpAddress());
		surveySubmitReqDTO = cryptoUtil.encrypt(surveySubmitReqDTO);
		
		UserInfoDTO userInfo = cryptoUtil.encrypt(surveySubmitReqDTO.getUserInfo());
		surveySubmitReqDTO.setUserInfo(userInfo);
		
		// insert 실행
		count = surveyMapper.insertSurveyRspd(surveySubmitReqDTO);
		if(count == 0) {
			throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "응답자 정보 저장 에러");
		}
		
		Long generatedSrvyRspdntOid = surveySubmitReqDTO.getSrvyRspdntOid();
		
		// 답변 리스트(srvy_resp) 반복 저장
		List<AnswerDTO> answerList = surveySubmitReqDTO.getAnswerList();
		
		if (answerList != null && !answerList.isEmpty()) {
			for (AnswerDTO ans : answerList) {
				
				// SurveyRespDTO 생성
				SurveyRespDTO respDTO = new SurveyRespDTO();
				respDTO.setSrvyRspdntOid(generatedSrvyRspdntOid);
				respDTO.setSrvyQitemOid(ans.getSrvyQitemOid());
				respDTO.setSrvyQitemOptOid(ans.getSrvyQitemOptOid());
				respDTO.setRegId(userId);
				respDTO.setMdfcnId(userId);

				// [1] 파일 번호 저장 (DTO에서 getFileOid()로 바로 꺼냄)
	            if (ans.getFileOid() != null) {
	                respDTO.setSrvyRspnsFileNo(ans.getFileOid()); // SurveyRespDTO에도 setFileNo가 있어야 함
	            }
	            
				// 문항 타입(Type)에 따른 값 매핑
				String type = ans.getType();
				String val = ans.getAnsVal();

				if (val != null && !val.trim().isEmpty()) {
					switch (type) {
						case "RANK":
							respDTO.setSrvyRspnsRank(Integer.parseInt(val));
							break;
						case "LIKERT":
						case "RATIO":
							respDTO.setSrvyRspnsNo(new java.math.BigDecimal(val));
							break;
						case "IMG_RESP":
						    respDTO.setSrvyRspnsTxt(val);
						    break;
						default: 
							respDTO.setSrvyRspnsTxt(val);
							break;
					}
				}

				// 답변 Insert
				count = surveyMapper.insertSurveyResp(respDTO);
				if(count == 0) {
					throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "설문 응답 저장 에러");
				}
				
				Long generatedSrvyRspnsOid = respDTO.getSrvyRspnsOid(); 

	            // 이미지 응답(IMG_RESP)인 경우 파일 처리 로직 실행
	            if ("IMG_RESP".equals(type)) {
	                // 프론트에서 보낸 키 형식: "file_" + srvyQitemOid
	                String fileKey = "file_" + ans.getSrvyQitemOid();
	                MultipartFile file = fileMap.get(fileKey);

	                if (file != null && !file.isEmpty()) {
	                    EgovMap fileParam = new EgovMap();
	                    
	                    // 보통 단건 파일 처리를 위해 리스트나 객체로 넘김
	                    fileParam.put("path", "survey"); 
	                    fileParam.put("uploadFiles", Collections.singletonList(file)); 
	                    fileParam.put("regId", userId);
	                    fileParam.put("mdfcnId", userId);

	                    // 파일 물리 저장 및 정보 생성
	                    fileService.processFiles(fileParam);

	                    // 메타 정보 매핑 (테이블명, PK)
	                    fileParam.put("tblNm", "srvy_rspns");
	                    fileParam.put("tblOid", generatedSrvyRspnsOid); 
	                    
	                    // 파일 메타 저장 (file 등에 매핑 정보 저장)
	                    fileService.saveFileMeta(fileParam);
	                }
	            }
			}
		}
		
		SurveyParticipateDTO searchDto = new SurveyParticipateDTO();
		searchDto.setSrvyOid(surveySubmitReqDTO.getSrvyOid());
		
		Map<String, Object> surveyInfo = surveyMapper.selectSurveyDateInfo(searchDto);
		String srvyType = (String) surveyInfo.get("srvy_type");
		if ("SATISFACTION".equals(srvyType)) { // 만족도 설문인경우만
			// crclm_aply에 만족도 조사 여부 Y 및 조사 제출 일시
			count = surveyMapper.updateCourseUserSurveySubmit(surveySubmitReqDTO);
			if(count == 0) {
				throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "만족도 조사 여부 변경 에러");
			}
			// 수료여부 확인
			String fnshYn = surveyMapper.selectSurveyFnshYn(surveySubmitReqDTO);
			
			if("N".equals(fnshYn)) {
				// 수료여부가 N인 경우 출석일 100%인지 확인 (0이면 출결 이상 / 1이면 출결 100%)
				int result = surveyMapper.selectSurveyFullAttendanceUser(surveySubmitReqDTO);
				
				if(result == 1) {
					// 수료처리
					count = surveyMapper.updateSurveyUserCompletion(surveySubmitReqDTO);
					if(count == 0) {
						throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "수료처리 에러");
					}
					surveySubmitReqDTO.setCmcrsYn("Y");
					surveySubmitReqDTO.setCmcrsStts("이수");
					
					count = surveyMapper.updateSurveyCourseCompletion(surveySubmitReqDTO);
					
		            // 이수증 번호 생성
					EgovMap courseInfo = admin202Mapper.selectCourseInfoForCompletion(surveySubmitReqDTO.getCrclmOid());
					String eduTrgtCd = String.valueOf(courseInfo.get("eduTrgtCd"));
		            int sequenceNumber = admin202ServiceImpl.getNextSequenceNumber(eduTrgtCd);
		            String prdocNo = admin202ServiceImpl.generatePrdocNo(eduTrgtCd, sequenceNumber);

		            // crclm_prdoc INSERT (이수증 발급)
		            EgovMap certParam = new EgovMap();
		            certParam.put("crclmOid", surveySubmitReqDTO.getCrclmOid());
		            certParam.put("userId", userId);
		            certParam.put("prdocNo", prdocNo);
		            certParam.put("regId", userId);
		            certParam.put("mdfcnId", userId);

		            count = admin202Mapper.insertCourseCertificate(certParam);
		            if(count == 0) {
		            	throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "이수증 발급 에러");
		            }
				}else {
					surveySubmitReqDTO.setCmcrsYn("N");
					surveySubmitReqDTO.setCmcrsStts("미이수");
					
					count = surveyMapper.updateSurveyCourseCompletion(surveySubmitReqDTO);
				}
				
			}			
		}
		
		return count;
	}


	@Override
	public String selectSurveyParticipatedYn(SurveyParticipateDTO surveyParticipateDTO) {
		
		Map<String, Object> surveyInfo = surveyMapper.selectSurveyDateInfo(surveyParticipateDTO);
	    
	    // 설문 존재 여부 체크
	    if (surveyInfo == null) {
	        throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "해당 설문 정보를 찾을 수 없습니다.");
	    }

	    String dateStat = (String) surveyInfo.get("date_stat");
	    String srvyStts = (String) surveyInfo.get("survey_stat");

	    // 오늘 날짜 기준 기간 및 상태 체크
	    // 시작 전이거나, 종료되었거나, 상태값이 END/DEL인 경우 모두 허용되지 않은 작업으로 분류
	    if ("BEFORE".equals(dateStat)) {
	        throw new BusinessException(ErrorCode.OPERATION_NOT_ALLOWED, "아직 설문 참여 기간이 아닙니다.");
	    }
	    
	    if ("CLOSED".equals(dateStat) || "END".equals(srvyStts) || "DEL".equals(srvyStts)) {
	        throw new BusinessException(ErrorCode.OPERATION_NOT_ALLOWED, "이미 마감되었거나 종료된 설문입니다.");
	    }
	    
	    if("REG".equals(srvyStts)) {
	    	throw new BusinessException(ErrorCode.OPERATION_NOT_ALLOWED, "현재 준비 중인 설문입니다.");
	    }
		
	    // 사용자 정보 세팅
	    Long userOid = null;
	    if (SecurityUtil.getUser() != null) {
	        userOid = SecurityUtil.getUser().getUserOid();
	        surveyParticipateDTO.setUserOid(userOid);
	    }
	    
	    String srvyType = (String)surveyInfo.get("survey_type");
	    String srvyTrgt = (String)surveyInfo.get("survey_tgt");
	    
	    // 설문 유형별 권한 체크
	    // 로그인 필수 + 강의번호 필수 + 수강생 여부 확인
	    if ("SATISFACTION".equals(srvyType)) {
	    	
	    	// 1. 로그인 체크
	        if (userOid == null) {
	            throw new BusinessException(ErrorCode.ACCESS_DENIED, "로그인이 필요한 서비스입니다.");
	        }
	        
	        // 2. 강의 번호 유효성 체크 (DTO 검증을 뺐으므로 수동 체크)
	        if (surveyParticipateDTO.getCrclmOid() == null || surveyParticipateDTO.getCrclmOid() <= 0) {
	            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "잘못된 접근입니다. (강의 정보 없음)");
	        }

	        // 3. 올바른 강의-설문 매핑인지 검증
	        int hasCourseAndSurvey = surveyMapper.selectHasCourseAndSurvey(surveyParticipateDTO);
	        if (hasCourseAndSurvey == 0) {
	            throw new BusinessException(ErrorCode.ACCESS_DENIED, "해당 강의에 연결된 설문이 아닙니다.");
	        }
	        
	        // 4. 실제 수강생인지 확인 (승인된 수강생만)
	        int authCount = surveyMapper.selectCourseParticipatedYn(surveyParticipateDTO);
	        if (authCount == 0) {
	            throw new BusinessException(ErrorCode.ACCESS_DENIED, "해당 강의의 수강생만 참여할 수 있습니다.");
	        }
	        
	    }else {
	    	// 일반 설문 (전체 대상인경우 패스)
	    	// 회원 전용(MEMBER) 설문인데 비회원인 경우
	        if ("MEMBER".equals(srvyTrgt) && userOid == null) {
	            throw new BusinessException(ErrorCode.ACCESS_DENIED, "로그인이 필요한 설문입니다.");
	        }
	    }
	    
		// 이미 제출했는지 확인
	    if(userOid == null) {
	    	// 로그인이 없으면 ip로 중복검사
			String clientIp = RequestUtil.getRemoteIpAddress();
			surveyParticipateDTO.setIpAddr(clientIp);
			
			cryptoUtil.encrypt(surveyParticipateDTO);
	    }
		int participateCount = surveyMapper.selectSurveyParticipatedYn(surveyParticipateDTO);
		
		if (participateCount > 0) {
			return "Y";
		}
		
		// 수강생이고, 아직 참여 안 함 -> 설문 작성 가능
		return "N";
	}
	
//	@Override
//	public String selectSurveyParticipatedYn(SurveyParticipateDTO surveyParticipateDTO) {
//		
//		if(SecurityUtil.getUser() == null) {
//			throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "유저 정보가 없습니다.");
//		}
//		
//		Long userOid = SecurityUtil.getUser().getUserOid();
//
//		surveyParticipateDTO.setUserOid(userOid);
//		
//		Map<String, Object> surveyInfo = surveyMapper.selectSurveyDateInfo(surveyParticipateDTO);
//	    
//	    // [설문 존재 여부 체크]
//	    if (surveyInfo == null) {
//	        throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "해당 설문 정보를 찾을 수 없습니다.");
//	    }
//
//	    String dateStat = (String) surveyInfo.get("date_stat");
//	    String srvyStts = (String) surveyInfo.get("survey_stat");
//
//	    // 3. 오늘 날짜 기준 기간 및 상태 체크
//	    // 시작 전이거나, 종료되었거나, 상태값이 END/DEL인 경우 모두 허용되지 않은 작업으로 분류
//	    if ("BEFORE".equals(dateStat)) {
//	        throw new BusinessException(ErrorCode.OPERATION_NOT_ALLOWED, "아직 설문 참여 기간이 아닙니다.");
//	    }
//	    
//	    if ("CLOSED".equals(dateStat) || "END".equals(srvyStts) || "DEL".equals(srvyStts)) {
//	        throw new BusinessException(ErrorCode.OPERATION_NOT_ALLOWED, "이미 마감되었거나 종료된 설문입니다.");
//	    }
//		
//		//올바른 수강-설문인지 검증
//		int hasCourseAndSurvey = surveyMapper.selectHasCourseAndSurvey(surveyParticipateDTO);
//		if (hasCourseAndSurvey == 0) {
//			throw new BusinessException(ErrorCode.ACCESS_DENIED, "강의-설문 정보가 올바르지 않습니다.");
//		}
//		
//		// 수강자인지 확인
//		int authCount = surveyMapper.selectCourseParticipatedYn(surveyParticipateDTO);
//		
//		// 수강생이 아니면 아예 접근 불가 처리
//		if (authCount == 0) {
//			throw new BusinessException(ErrorCode.ACCESS_DENIED, "해당 강의의 수강생만 참여할 수 있습니다.");
//		}
//
//		// 수강생은 맞는데, 이미 제출했는지 확인
//		int participateCount = surveyMapper.selectSurveyParticipatedYn(surveyParticipateDTO);
//		
//		if (participateCount > 0) {
//			return "Y";
//		}
//		
//		// 수강생이고, 아직 참여 안 함 -> 설문 작성 가능
//		return "N";
//	}

}
