package egovframework.admin.admin200.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import egovframework.admin.admin200.domain.*;
import egovframework.admin.admin200.dto.AttendanceDTO;
import egovframework.admin.admin200.mapper.Admin201Mapper;
import egovframework.admin.admin200.mapper.Admin202Mapper;
import egovframework.admin.admin200.service.Admin202Service;
import egovframework.common.component.AESComponent;
import egovframework.common.excel.component.ExcelComponent;
import egovframework.common.excel.domain.ExcelConfig;
import egovframework.common.excel.domain.ExcelExportResult;
import egovframework.common.excel.domain.ExcelPageConfigDTO;
import egovframework.common.exception.BusinessException;
import egovframework.common.exception.ErrorCode;
import egovframework.common.file.domain.FileDTO;
import egovframework.common.file.mapper.FileMapper;
import egovframework.common.util.MaskingUtil;
import egovframework.common.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class Admin202ServiceImpl extends EgovAbstractServiceImpl implements Admin202Service {
	private final Admin202Mapper admin202Mapper;
	private final Admin201Mapper admin201Mapper;
	private final MaskingUtil maskingUtil;
	private final ExcelComponent excelComponent;
	private final ExcelConfig excelConfig;
	private final FileMapper fileMapper;
	private final AESComponent aesComponent;
	
	@Override
	public PageInfo<Admin202DTO> selectAdmin202List(EgovMap egovMap) {
		
		int page = Integer.parseInt(String.valueOf(egovMap.get("page") == null ? 1 : egovMap.get("page")));
		int size = Integer.parseInt(String.valueOf(egovMap.get("size") == null ? 10 : egovMap.get("size")));

		PageHelper.startPage(page, size);
		
		List<Admin202DTO> list = admin202Mapper.selectAdmin202List(egovMap);
		if(SecurityUtil.getUser() != null && "N".equals(SecurityUtil.getUser().getPrvcUseYn())) {
			List<Admin202DTO> maskedList = new ArrayList<>();
			maskedList = maskingUtil.maskList(list);
			return new PageInfo<>(maskedList);
		}
		return new PageInfo<>(list);
	}
	
	@Override
	public Admin202DTO selectAdmin202Detail(EgovMap egovMap) {
		return admin202Mapper.selectAdmin202List(egovMap).get(0);
	}
	
	@Override
	public PageInfo<Admin202VO> selectAdmin202UserDetailList(EgovMap egovMap) {
		int page = Integer.parseInt(String.valueOf(egovMap.get("page") == null ? 1 : egovMap.get("page")));
		int size = Integer.parseInt(String.valueOf(egovMap.get("size") == null ? 10 : egovMap.get("size")));

		PageHelper.startPage(page, size);
		List<Admin202VO> list = admin202Mapper.selectAdmin202UserDetailList(egovMap, aesComponent.getSecretKey());

		// 각 항목에 첨부파일 정보 설정
		for (Admin202VO vo : list) {
			if (vo.getUserOid() != null) {
				EgovMap fileParam = new EgovMap();
				fileParam.put("tblNm", "user");
				fileParam.put("tblOid", vo.getUserOid());
				List<FileDTO> attachList = fileMapper.selectAttachmentFileByTableNameAndTablePk(fileParam);
				if (attachList != null && !attachList.isEmpty()) {
					vo.setAttachment(attachList.get(0));
					vo.setSbmsnDcmntYn("Y");
				} else {
					vo.setSbmsnDcmntYn("N");
				}
			}
		}

		if(SecurityUtil.getUser() != null && "N".equals(SecurityUtil.getUser().getPrvcUseYn())) {
			List<Admin202VO> maskedList = new ArrayList<>();
			maskedList = maskingUtil.maskList(list);
			return new PageInfo<>(maskedList);
		}
		return new PageInfo<>(list);
	}	

	@Override
    public Admin202DTO selectApplyUserDetailData(EgovMap egovMap) {
        Admin202DTO result = admin202Mapper.selectApplyUserDetailData(egovMap, aesComponent.getSecretKey());
        if (result == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "수강 신청자 정보를 찾을 수 없습니다.");
        }

        // 제출 서류
        EgovMap certificateEgovMap = new EgovMap();
        certificateEgovMap.put("tblNm", "user");
        certificateEgovMap.put("tblOid", result.getUserOid());
        List<FileDTO> certificateList = fileMapper.selectAttachmentFileByTableNameAndTablePk(certificateEgovMap);

        // 제출 과제
        EgovMap assignmentEgovMap = new EgovMap();
        assignmentEgovMap.put("tblNm", "crclm_aply");
        assignmentEgovMap.put("tblOid", result.getCrclmAplyOid());
        List<FileDTO> assignmentList = fileMapper.selectAttachmentFileByTableNameAndTablePk(assignmentEgovMap);

        // null 방어: 프론트에서 length 바로 써도 안전
        result.setCertificateList(certificateList != null ? certificateList : java.util.Collections.emptyList());
        result.setAssignmentList(assignmentList != null ? assignmentList : java.util.Collections.emptyList());

        return result;
    }

	@Override
	public PageInfo<Admin202DTO> selectAvailableUserList(EgovMap egovMap) {
		int page = Integer.parseInt(String.valueOf(egovMap.get("page") == null ? 1 : egovMap.get("page")));
		int size = Integer.parseInt(String.valueOf(egovMap.get("size") == null ? 10 : egovMap.get("size")));

		PageHelper.startPage(page, size);
		List<Admin202DTO> list = admin202Mapper.selectAvailableUserList(egovMap);

		if(SecurityUtil.getUser() != null && "N".equals(SecurityUtil.getUser().getPrvcUseYn())) {
			List<Admin202DTO> maskedList = new ArrayList<>();
			maskedList = maskingUtil.maskList(list);
			return new PageInfo<>(maskedList);
		}
		return new PageInfo<>(list);
	}

    @Override
    public int updateUserAplyStts(List<Admin202_2DTO> reqList) {
        // 0. 요청 자체가 잘못된 경우
        if (reqList == null || reqList.isEmpty()) {
            throw new BusinessException(ErrorCode.COURSE_REQUEST_EMPTY);
        }

        final String loginUserId = SecurityUtil.getUser().getUserId();
        final Long crclmOid = reqList.get(0).getCrclmOid();

        if (crclmOid == null) {
            throw new BusinessException(ErrorCode.COURSE_NO_MISSING);
        }

        // 1. 동일 crclmOid 강제 (요청 데이터 오류)
        for (Admin202_2DTO dto : reqList) {
            if (dto.getCrclmOid() == null || !crclmOid.equals(dto.getCrclmOid())) {
                throw new BusinessException(ErrorCode.COURSE_NO_MISMATCH);
            }
        }

        // 1-1. 중복 crclmAplyOid 검증
        Set<Long> uniqueAplyOids = reqList.stream()
                .map(Admin202_2DTO::getCrclmAplyOid)
                .collect(Collectors.toSet());

        if (uniqueAplyOids.size() != reqList.size()) {
            throw new BusinessException(ErrorCode.COURSE_REQUEST_DUPLICATE);
        }

        // 미승인 처리는 주석 처리 (필요시 해제)
        // List<Long> rejectApplyNos = reqList.stream()
        //         .filter(d -> "미승인".equals(d.getAplyStts()))
        //         .map(Admin202_2DTO::getCrclmAplyOid)
        //         .toList();

        // if (!rejectApplyNos.isEmpty()) {
        //     int approvedCnt = admin202Mapper.countApprovedApplyNos(crclmOid, rejectApplyNos);

        //     if (approvedCnt > 0) {
        //         throw new BusinessException(ErrorCode.COURSE_ALREADY_APPROVED);
        //     }
        // }

        // 2. 진행상태 검증: 모집중(RCV), 모집마감(RCF)일때 , 교육중(ING)일떄 승인/미승인 가능
        String progressCdVal = admin202Mapper.selectCourseProgressCdVal(crclmOid);

        if (!"RCV".equals(progressCdVal) && !"RCF".equals(progressCdVal) && !"ING".equals(progressCdVal)) {
            throw new BusinessException(ErrorCode.COURSE_NOT_RECRUITING);
        }

        // 3. 승인 요청 대상 추출
        List<Long> approveApplyNos = reqList.stream()
                .filter(d -> "승인".equals(d.getAplyStts()))
                .map(Admin202_2DTO::getCrclmAplyOid)
                .distinct()
                .toList();

        // 4. 정원 검증 (승인 요청이 있을 때만)
        if (!approveApplyNos.isEmpty()) {

            int alreadyApprovedCnt =
                    admin202Mapper.countAlreadyApproved(crclmOid, approveApplyNos);

            if (alreadyApprovedCnt > 0) {
                throw new BusinessException(ErrorCode.COURSE_ALREADY_APPROVED);
            }

            // course row lock + 현재 승인자 수 / 정원 조회
            EgovMap capInfo = admin202Mapper.selectCapacityAndApprovedCountForUpdate(crclmOid);

            int capacity = ((Number) capInfo.get("capacity")).intValue();
            int approvedCount = ((Number) capInfo.get("approvedCount")).intValue();

            // 이번 요청 중 실제로 승인으로 증가하는 인원 수
            int willIncrease = admin202Mapper.countWillApprove(crclmOid, approveApplyNos);

            if (approvedCount + willIncrease > capacity) {
                throw new BusinessException(ErrorCode.COURSE_CAPACITY_EXCEEDED);
            }
        }

        // 3) 실제 처리
        int totalUpdated = 0;

        for (Admin202_2DTO param : reqList) {
            param.setRegId(loginUserId);
            param.setMdfcnId(loginUserId);
            
            String userStts = admin202Mapper.selectUserAplyStts(param);
            if("취소".equals(userStts)) {
            	throw new BusinessException(ErrorCode.COURSE_NOT_APPROVED,"수강 취소한 사용자는 처리가 불가능합니다.");
            }

            int updated = admin202Mapper.updateUserAplyStts(param);
            if (updated == 0) {
                throw new BusinessException(ErrorCode.COURSE_APPROVAL_FAILED);
            }
            totalUpdated += updated;

            // 승인일 때만 completion insert (XML에 NOT EXISTS로 중복 방지 이미 있음)
            if ("승인".equals(param.getAplyStts())) {

                int inserted = admin202Mapper.insertCourseCompletion(param);
                // - 0이면 = 데이터 불일치 or 중복 승인 시도 → 에러
                if (inserted == 0) {
                    throw new BusinessException(ErrorCode.COURSE_APPROVAL_FAILED);
                }
            }

            // 미승인일 때 수료관리 레코드 정리
            if ("미승인".equals(param.getAplyStts())) {
                Admin202CompletionMngDTO completion = admin202Mapper.selectCompletionByAply(crclmOid, param.getCrclmAplyOid());
                if (completion != null) {
                    if ("Y".equals(completion.getCmcrsYn())) {
                        throw new BusinessException(ErrorCode.COURSE_ALREADY_COMPLETED);
                    }
                    admin202Mapper.deleteCompletionByAply(crclmOid, param.getCrclmAplyOid());
                }
            }
        }

        return totalUpdated;
    }


    @Override
	public int insertUserCourseRegist(List<Admin202_3DTO> admin202_3dto) {
		int count = 0;
		String userId = SecurityUtil.getUser().getUserId();
		
		for(Admin202_3DTO param : admin202_3dto) {
			// insert select
			int existUser = admin202Mapper.selectExistApplyUser(param);
			
			if(existUser > 0) {
				throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "이미 수강신청된 인원입니다.");
			}
			
			int isCourseApplyOver = admin202Mapper.selectCourseApplyOverYn(param); // 1인경우 등록가능 0인경우 인원 꽉차서 등록불가능
			if(isCourseApplyOver == 0) {
				throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "해당 과정의 수강 가능 인원이 모두 마감되었습니다.");
			}
			
			// 사용자 정보 조회
			Admin202_3DTO userInfo = admin202Mapper.selectUserInfoForCourseRegist(param.getUserId(), aesComponent.getSecretKey());

			if (userInfo == null) {
				throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "사용자 정보를 찾을 수 없습니다.");
			}
			
			// 조회된 사용자 정보 설정
			param.setUserOid(userInfo.getUserOid());
			param.setUserNm(userInfo.getUserNm());
			param.setInstNm(userInfo.getInstNm());
			param.setMpno(userInfo.getMpno());
			param.setEmail(userInfo.getEmail());
			
			param.setRegId(userId);
			param.setMdfcnId(userId);
			count = admin202Mapper.insertUserCourseRegist(param);
			
			if(count == 0) {
				throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "저장 에러");
			}
			
		}
		
		return count;
	}

	@Override
	public Admin202CompletionDTO selectCompletionInfo(EgovMap egovMap) {
		Admin202CompletionDTO result = admin202Mapper.selectCompletionInfo(egovMap);		
		if(result == null) {
			throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "수료 시간 확인 데이터가 존재하지 않습니다.");
		}		
		return result;
	}


    /**
     * 수기 개별 수료 처리
     * - 관리자가 특정 사용자를 수료 처리
     *
     * @param dto crclmOid, userId 포함
     * @return 처리된 건수
     */
    public int updateCompletionUser(Admin202_3DTO dto) {
        String regId = SecurityUtil.getUser().getUserId();

        // 1. 교육 정보 조회
        EgovMap courseInfo = admin202Mapper.selectCourseInfoForCompletion(dto.getCrclmOid());
        if (courseInfo == null) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "교육 정보를 찾을 수 없습니다.");
        }

        String eduTrgtCd = String.valueOf(courseInfo.get("eduTrgtCd"));
        String crclmBgngDt = String.valueOf(courseInfo.get("ednstBgngDt"));
        String crclmEndDt = String.valueOf(courseInfo.get("ednstEndDt"));

        // 2. 수료 처리
        boolean success = completeUser(dto.getCrclmOid(), dto.getUserId(), eduTrgtCd,
                crclmBgngDt, crclmEndDt, regId);

        return success ? 1 : 0;
    }

    /**
     * 수기 일괄 수료 처리
     * - 관리자가 여러 사용자를 한 번에 수료 처리
     *
     * @param dto crclmOid, userIds (List<String>) 포함
     * @return 처리된 건수
     */
    public int updateCompletionAll(Admin202_3DTO dto) {
        String regId = SecurityUtil.getUser().getUserId();

        // 1. 교육 정보 조회
        EgovMap courseInfo = admin202Mapper.selectCourseInfoForCompletion(dto.getCrclmOid());
        if (courseInfo == null) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "교육 정보를 찾을 수 없습니다.");
        }

        String eduTrgtCd = String.valueOf(courseInfo.get("eduTrgtCd"));
        String crclmBgngDt = String.valueOf(courseInfo.get("ednstBgngDt"));
        String crclmEndDt = String.valueOf(courseInfo.get("ednstEndDt"));

        List<String> userIds = admin202Mapper.selectApprovedUserIdsByCrclmOid(dto.getCrclmOid());
        if (userIds == null || userIds.isEmpty()) return 0;

        // 2. 일괄 수료 처리
        int completionCount = 0;
        for (String userId : userIds) {
            if (completeUser(dto.getCrclmOid(), userId, eduTrgtCd, crclmBgngDt, crclmEndDt, regId)) {
                completionCount++;
            }
        }

        log.info("일괄 수료 처리 완료. 대상 {}명 중 {}명 처리됨", userIds.size(), completionCount);

        return completionCount;
    }

	@Override
	public ExcelExportResult admin202ExportExcel(EgovMap cond) throws IOException {
		List<Admin202ExcelDTO> admin202ExcelList = admin202Mapper.selectAdmin202ExcelList(cond, aesComponent.getSecretKey());
		if(admin202ExcelList == null || admin202ExcelList.isEmpty()) {
			throw new BusinessException(ErrorCode.EXCEL_DOWNLOAD_NO_DATA, "엑셀 데이터가 존재하지 않습니다.");
		}
		
		String pageId = (String) cond.get("pageId");
		byte[] bytes = null;
		if(SecurityUtil.getUser() != null && "N".equals(SecurityUtil.getUser().getPrvcUseYn())) {
			List<Admin202ExcelDTO> maskedList = new ArrayList<>();
			maskedList = maskingUtil.maskList(admin202ExcelList);
			bytes = excelComponent.excelExportByPage(pageId, maskedList);
		} else{
			bytes = excelComponent.excelExportByPage(pageId, admin202ExcelList);
		}
		
		ExcelPageConfigDTO pageInfo = excelConfig.getPages().get(pageId);
		String title = pageInfo.getTitle();
	    String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
	    String strgFileNm = title + "_" + date + ".xlsx";
	    
		return new ExcelExportResult(strgFileNm, bytes);
	}

    /**
     * 공통 수료 처리 로직
     * - crclm_cmcrs_mng UPDATE
     * - crclm_aply 수료 정보 UPDATE
     * - crclm_prdoc INSERT (이수증 발급)
     *
     * @param crclmOid 교육 번호
     * @param userId 사용자 ID
     * @param eduTrgtCd 교육구분 코드 (GEN, EMB, BIO, ETC)
     * @param crclmBgngDt 교육 시작일
     * @param crclmEndDt 교육 종료일
     * @param regId 등록자 ID
     * @return 수료 처리 성공 여부
     */
    private boolean completeUser(Long crclmOid, String userId, String eduTrgtCd,
                                 String crclmBgngDt, String crclmEndDt, String regId) {
        try {
            // 1. crclm_cmcrs_mng UPDATE
            EgovMap completionParam = new EgovMap();
            completionParam.put("crclmOid", crclmOid);
            completionParam.put("userId", userId);
            completionParam.put("crclmBgngDt", crclmBgngDt);
            completionParam.put("crclmEndDt", crclmEndDt);
            completionParam.put("regId", regId);
            completionParam.put("mdfcnId", regId);

            int result = admin202Mapper.updateCourseCompletion(completionParam);
            if (result == 0) {
                log.warn("수료 정보 업데이트 실패: crclmOid={}, userId={}", crclmOid, userId);
                return false;
            }

            // 2. crclm_aply 수료 정보 UPDATE
            admin202Mapper.updateCourseApplyCompletion(crclmOid, userId);

            // 3. 이수증 번호 생성
            int sequenceNumber = getNextSequenceNumber(eduTrgtCd);
            String prdocNo = generatePrdocNo(eduTrgtCd, sequenceNumber);

            // 4. crclm_prdoc INSERT (이수증 발급)
            EgovMap certParam = new EgovMap();
            certParam.put("crclmOid", crclmOid);
            certParam.put("userId", userId);
            certParam.put("prdocNo", prdocNo);
            certParam.put("regId", regId);
            certParam.put("mdfcnId", regId);

            admin202Mapper.insertCourseCertificate(certParam);

            log.debug("수료 처리 완료: crclmOid={}, userId={}, prdocNo={}", crclmOid, userId, prdocNo);
            return true;

        } catch (Exception e) {
            log.error("수료 처리 중 오류 발생: crclmOid={}, userId={}", crclmOid, userId, e);
            return false;
        }
    }

    /**
     * 다음 이수증 순번 조회
     * - 해당 년도-카테고리의 최대 cert_no를 조회하여 +1 반환
     *
     * @param eduTrgtCd 교육구분 코드 (GEN, EMB, BIO, ETC)
     * @return 다음 순번 (최대값 + 1)
     */
    public int getNextSequenceNumber(String eduTrgtCd) {
        int currentYear = java.time.Year.now().getValue();
        String categoryCode = getCategoryCode(eduTrgtCd);

        Integer maxCrclmPrdocOid = admin202Mapper.selectMaxCertNoByYearAndCategory(currentYear, categoryCode);
        return (maxCrclmPrdocOid == null ? 0 : maxCrclmPrdocOid) + 1;
    }

    /**
     * 교육구분 코드를 카테고리 번호로 변환
     *
     * @param eduTrgtCd 교육구분 코드 (GEN, EMB, BIO, ETC)
     * @return 카테고리 번호 (1, 2, 3, 4)
     */
    public String getCategoryCode(String eduTrgtCd) {
        switch (eduTrgtCd) {
            case "GEN":
                return "1";
            case "EMB":
                return "2";
            case "BIO":
                return "3";
            case "ETC":
                return "4";
            default:
                log.warn("알 수 없는 교육구분 코드: {}. 기본값(4) 사용", eduTrgtCd);
                return "4";
        }
    }

    /**
     * 수료번호 생성
     * 포맷: 년도-교육구분번호+순번
     * 예: 2025-100028 (2025년 유전자 교육 28번째 수료자)
     *
     * 교육구분번호:
     * - GEN (유전자): 1
     * - EMB (배아): 2
     * - BIO (생명윤리): 3
     * - ETC (기타): 4
     *
     * @param eduTrgtCd 교육구분 코드 (GEN, EMB, BIO, ETC)
     * @param sequenceNumber 이수 승인 순번 (1부터 시작)
     * @return 수료번호 (예: "2025-100028")
     */
    public String generatePrdocNo(String eduTrgtCd, int sequenceNumber) {
        // 현재 년도
        int currentYear = java.time.Year.now().getValue();

        // 교육구분번호 매핑
        String categoryCode;
        switch (eduTrgtCd) {
            case "GEN":
                categoryCode = "1";
                break;
            case "EMB":
                categoryCode = "2";
                break;
            case "BIO":
                categoryCode = "3";
                break;
            case "ETC":
                categoryCode = "4";
                break;
            default:
                categoryCode = "4"; // 기본값: 기타
                log.warn("알 수 없는 교육구분 코드: {}. 기본값(4) 사용", eduTrgtCd);
                break;
        }

        // 포맷: 년도-교육구분번호+5자리 순번
        // 예: 2025-100028
        return String.format("%d-%s%05d", currentYear, categoryCode, sequenceNumber);
    }

    /**
     * 수료 취소 처리
     * - crclm_aply 수료 정보 취소 (completion_yn = 'N', completion_dt = NULL)
     * - crclm_prdoc use_yn = 'N' 처리
     *
     * @param dto crclmOid, userId 포함
     * @return 처리된 건수
     */
    public int cancelCompletion(Admin202_3DTO dto) {
        String mdfcnId = SecurityUtil.getUser().getUserId();

        // 1. crclm_aply 수료 취소
        int result1 = admin202Mapper.cancelCourseApplyCompletion(dto.getCrclmOid(), dto.getUserId(), mdfcnId);

        // 2. crclm_cmcrs_mng 미이수 처리
        int result2 = admin202Mapper.updateCourseImcompletion(dto.getCrclmOid(), dto.getUserId(), mdfcnId);

        // 3. crclm_prdoc
        int result3 = admin202Mapper.deleteCourseCertificate(dto.getCrclmOid(), dto.getUserId());

        log.info("수료 취소 완료: crclmOid={}, userId={}, apply={}",
                dto.getCrclmOid(), dto.getUserId(), result1);

        return result1;
    }

    /**
     * 자동 수료 처리
     * - 출석 엑셀 업로드 시점 기준으로 수료 조건 확인 및 처리
     *
     * - 현재: 출석 업로드 → 만족도 완료 순서만 처리됨
     * - 필요: 만족도 완료 → 출석 업로드 순서도 처리되어야 함
     * - 구현 위치: 만족도 조사 응답 완료 처리 로직
     * - 참고 파일: /mnt/user-data/outputs/TODO_만족도조사_자동수료.java
     *
     * @param crclmOid 교육 번호
     * @param regId 등록자 ID
     */
    public void processAutoCompletion(Long crclmOid, String regId) {
        try {
            // 1. 교육 정보 조회 (만족도 조사 여부 포함)
            EgovMap courseInfo = admin202Mapper.selectCourseInfoForCompletion(crclmOid);
            if (courseInfo == null) {
                log.warn("교육 정보를 찾을 수 없습니다. crclmOid: {}", crclmOid);
                return;
            }

            String srvyYn = String.valueOf(courseInfo.get("srvyYn"));
            Long srvyFileOid = courseInfo.get("srvyFileOid") != null
                    ? Long.valueOf(String.valueOf(courseInfo.get("srvyFileOid")))
                    : null;
            
            if ("Y".equals(srvyYn) && srvyFileOid == null) {
                log.info("만족도 조사가 필수('Y')이나 설문지가 등록되지 않아 자동 수료 처리를 중단합니다. crclmOid: {}", crclmOid);
                return;
            }
            
            String crclmBgngDt = String.valueOf(courseInfo.get("ednstBgngDt"));
            String crclmEndDt   = String.valueOf(courseInfo.get("ednstEndDt"));
            String eduTrgtCd   = String.valueOf(courseInfo.get("eduTrgtCd")); // 교육구분 코드

            // 2. 출석률 100% 사용자 목록 조회
            List<String> fullAttendanceUserIds = admin202Mapper.selectFullAttendanceUserIds(crclmOid);
            if (fullAttendanceUserIds == null || fullAttendanceUserIds.isEmpty()) {
                log.info("출석률 100% 사용자가 없습니다. crclmOid: {}", crclmOid);
                return;
            }
            log.info("출석률 100% 사용자 수: {}", fullAttendanceUserIds.size());

            // 3. 설문이 있는 경우: 설문 완료자만 남김
            Set<String> completionTargetUserIds = new HashSet<>(fullAttendanceUserIds);

            if ("Y".equals(srvyYn) && srvyFileOid != null) {
                List<String> surveyCompletedUserIds =
                        admin202Mapper.selectSurveyCompletedUserIds(crclmOid, srvyFileOid);

                completionTargetUserIds.retainAll(
                        surveyCompletedUserIds == null ? Collections.emptySet() : new HashSet<>(surveyCompletedUserIds)
                );

                log.info("만족도 조사 완료 사용자 수: {}, 최종 자동 수료 대상 수: {}",
                        (surveyCompletedUserIds == null ? 0 : surveyCompletedUserIds.size()),
                        completionTargetUserIds.size());
            } else {
                log.info("만족도 조사 없음. 출석률 100% 사용자 전원 자동 수료 대상");
            }

            // 4. 전원 미이수 초기화 (엑셀 업로드 시점에 미이수까지 업데이트 요구)
            admin202Mapper.updateCourseCompletionAllToNotCompleted(crclmOid, regId);

            // 5. 대상자가 없으면 종료
            if (completionTargetUserIds.isEmpty()) {
                log.info("자동 수료 대상자가 없습니다. (미이수 초기화만 수행) crclmOid={}", crclmOid);
                return;
            }

            // 6. 수료 처리: 공통 로직(completeUser)로 통일
            int completionCount = 0;
            for (String trgtUserId : completionTargetUserIds) {
                boolean success = completeUser(
                        crclmOid,
                        trgtUserId,
                        eduTrgtCd,
                        crclmBgngDt,
                        crclmEndDt,
                        regId
                );
                if (success) completionCount++;
            }

            log.info("자동 수료 처리 완료. 대상 {}명 중 {}명 처리됨",
                    completionTargetUserIds.size(), completionCount);

        } catch (Exception e) {
            log.error("자동 수료 처리 중 오류 발생. crclmOid: {}", crclmOid, e);
            // 자동 수료 실패해도 출석 저장은 성공했으므로 예외를 던지지 않음
        }
    }


    @Override
    public boolean isAttendanceUploadable(Long crclmOid) throws Exception {
        // 출석 데이터가 하나라도 있으면 업로드 불가
        int count = admin202Mapper.countAttendanceByCrclmOid(crclmOid);
        return count == 0;
    }

    @Override
    public List<AttendanceDTO> getAttendanceMapByCrclmOid(int crclmOid) {
        return admin202Mapper.selectAttendanceMapByCrclmOid(crclmOid);
    }

    @Override
    @Transactional
    public void admin201ImportExcel(MultipartFile file, Long crclmOid) throws Exception {
        // 1. 엑셀 파일 파싱
        List<Map<String, Object>> excelData = excelComponent.parseAttendanceExcel(file);

        if (excelData.isEmpty()) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "엑셀 파일에 데이터가 없습니다.");
        }

        // 2. 교육 과정 정보 조회
        List<CourseProgramDTO> programList = admin201Mapper.selectProgramListByCrclmOid(crclmOid);
        if (programList.isEmpty()) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "교육 과정 정보가 없습니다.");
        }

        // 3. 교육 신청자 목록 조회
        EgovMap cond = new EgovMap();
        cond.put("crclmOid", crclmOid);
        cond.put("eduDates", programList.stream()
                .map(CourseProgramDTO::getCrclmPrgrmDt)
                .collect(java.util.stream.Collectors.toList()));
        List<EgovMap> applyList = admin202Mapper.selectAdmin201AttendanceExcel(cond);

        // 4. 신청자 검증: 엑셀의 사용자 == 신청자 목록
        Set<String> applyUserIds = new HashSet<>();
        for (EgovMap apply : applyList) {
            applyUserIds.add(String.valueOf(apply.get("userId")));
        }

        Set<String> excelUserIds = new HashSet<>();
        for (Map<String, Object> row : excelData) {
            excelUserIds.add(String.valueOf(row.get("userId")));
        }

        // 차집합 검증
        Set<String> missingInExcel = new HashSet<>(applyUserIds);
        missingInExcel.removeAll(excelUserIds);

        Set<String> extraInExcel = new HashSet<>(excelUserIds);
        extraInExcel.removeAll(applyUserIds);

        if (!missingInExcel.isEmpty() || !extraInExcel.isEmpty()) {
            StringBuilder errorFileExpln = new StringBuilder("신청자 목록과 엑셀 데이터가 일치하지 않습니다.\n");
            if (!missingInExcel.isEmpty()) {
                errorFileExpln.append("엑셀에 누락된 사용자: ").append(String.join(", ", missingInExcel)).append("\n");
            }
            if (!extraInExcel.isEmpty()) {
                errorFileExpln.append("엑셀에 추가된 사용자: ").append(String.join(", ", extraInExcel));
            }
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, errorFileExpln.toString());
        }

        // 5. 출석 데이터 유효성 검증 및 저장
        String userId = SecurityUtil.getUser().getUserId();

        for (Map<String, Object> row : excelData) {
            String rowUserId = String.valueOf(row.get("userId"));

            // 교육일별 출석 체크
            for (int i = 0; i < programList.size(); i++) {
                CourseProgramDTO program = programList.get(i);
                String attendKey = "attend" + (i + 1);
                String attendValue = String.valueOf(row.get(attendKey)).trim();

                // 출석 여부 검증: 출석, 결석, 빈값만 허용
                if (!attendValue.isEmpty() && !attendValue.equals("출석") && !attendValue.equals("결석")) {
                    throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR,
                            String.format("사용자 %s의 %s 출석 값이 올바르지 않습니다. (출석 또는 결석만 가능)",
                                    rowUserId, program.getCrclmPrgrmDt()));
                }

                // 출석 여부가 입력된 경우에만 저장
                if (attendValue.equals("출석") || attendValue.equals("결석")) {
                    // crclm_atndc에 저장
                    EgovMap attendParam = new EgovMap();
                    attendParam.put("crclmOid", crclmOid);
                    attendParam.put("userId", rowUserId);
                    attendParam.put("crclmPrgrmOid", program.getCrclmPrgrmOid());
                    attendParam.put("atndcStts", attendValue);
                    attendParam.put("regId", userId);
                    attendParam.put("mdfcnId", userId);

                    admin202Mapper.insertAttendance(attendParam);
                }
            }
        }

        // 6. 자동 수료 처리
        processAutoCompletion(crclmOid, userId);
    }

    @Override
    public ExcelExportResult admin201ExportExcel(EgovMap cond) throws IOException {
        // 1. 교육일 목록 조회 (crclm_prgrm에서)
        Long crclmOid = cond.get("crclmOid") != null ? Long.valueOf(String.valueOf(cond.get("crclmOid"))) : null;
        List<String> eduDates = new java.util.ArrayList<>();

        if (crclmOid != null) {
            // 교육 프로그램에서 교육일 조회
            List<CourseProgramDTO> programList = admin201Mapper.selectProgramListByCrclmOid(crclmOid);
            for (CourseProgramDTO program : programList) {
                if (program.getCrclmPrgrmDt() != null) {
                    eduDates.add(program.getCrclmPrgrmDt());
                }
            }
        }

        // 교육일이 없으면 에러
        if (eduDates.isEmpty()) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "교육일 정보가 없습니다.");
        }

        // 2. 출석 데이터 조회
        cond.put("eduDates", eduDates);
        List<EgovMap> attendanceList = admin202Mapper.selectAdmin201AttendanceExcel(cond);
        if (attendanceList == null || attendanceList.isEmpty()) {
            throw new BusinessException(ErrorCode.EXCEL_DOWNLOAD_NO_DATA, "엑셀 데이터가 존재하지 않습니다.");
        }

        List<EgovMap> maskedList = attendanceList;
        if(SecurityUtil.getUser() != null && "N".equals(SecurityUtil.getUser().getPrvcUseYn())) {
            maskedList = maskingUtil.maskList(maskedList);
        }

        // 3. 출석부 전용 엑셀 생성 (동적 교육일 헤더)
        byte[] bytes = excelComponent.createAttendanceExcel(maskedList);

        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String strgFileNm = "출석부_" + date + ".xlsx";

        return new ExcelExportResult(strgFileNm, bytes);
    }
}
