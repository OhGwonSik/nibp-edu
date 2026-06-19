package egovframework.portal.lecture.service.impl;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import egovframework.admin.admin200.domain.CourseProgramDTO;
import egovframework.admin.admin200.domain.CourseRecommendDTO;
import egovframework.admin.admin200.mapper.Admin201Mapper;
import egovframework.common.auth.domain.BaseUser;
import egovframework.common.auth.mapper.AuthMapper;
import egovframework.common.component.AESComponent;
import egovframework.common.exception.BusinessException;
import egovframework.common.exception.ErrorCode;
import egovframework.common.file.service.FileService;
import egovframework.common.file.service.FileUploadService;
import egovframework.common.jasper.service.JasperService;
import egovframework.common.util.CryptoUtil;
import egovframework.common.util.SecurityUtil;
import egovframework.portal.lecture.domain.CertificationReportDTO;
import egovframework.portal.lecture.domain.CourseApplyRequestDto;
import egovframework.portal.lecture.domain.LectureDto;
import egovframework.portal.lecture.domain.UserCertificateDto;
import egovframework.portal.lecture.mapper.LectureMapper;
import egovframework.portal.lecture.service.LectureService;
import egovframework.portal.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@Service
@RequiredArgsConstructor
@Slf4j
public class LectureServiceImpl extends EgovAbstractServiceImpl implements LectureService {
    private final JasperService jasperService;
    private final LectureMapper lectureMapper;
    private final Admin201Mapper admin201Mapper;
    private final AuthMapper authMapper;
    private final FileUploadService fileUploadService;
    private final FileService fileService;
    private final AESComponent aesComponent;
    private final UserMapper userMapper;

    @Override
    public PageInfo<EgovMap> selectMyLecturePage(EgovMap param) {
        int pageNum = 1;
        int pageSize = 10;

        Object pNum = param.get("pageNum");
        Object pSize = param.get("pageSize");

        if (pNum != null && !"".equals(pNum)) {
            pageNum = Integer.parseInt(String.valueOf(pNum));
        }
        if (pSize != null && !"".equals(pSize)) {
            pageSize = Integer.parseInt(String.valueOf(pSize));
        }

        // PageHelper 페이징 시작
        PageHelper.startPage(pageNum, pageSize);

        List<EgovMap> list = lectureMapper.selectMyLectureList(param);

        return new PageInfo<>(list);
    }

    public PageInfo<EgovMap> selectLecturePage(EgovMap param) {
        int pageNum = 1;
        int pageSize = 10;

        Object pNum = param.get("pageNum");
        Object pSize = param.get("pageSize");

        if (pNum != null && !"".equals(pNum)) {
            pageNum = Integer.parseInt(String.valueOf(pNum));
        }
        if (pSize != null && !"".equals(pSize)) {
            pageSize = Integer.parseInt(String.valueOf(pSize));
        }

        // PageHelper 페이징 시작
        PageHelper.startPage(pageNum, pageSize);

        List<EgovMap> list = lectureMapper.selectLectureList(param);

        return new PageInfo<>(list);
    }

    @Override
    public ResponseEntity<byte[]> selectCertificationReport(EgovMap egovMap) {
        List<CertificationReportDTO> list = lectureMapper.selectCertificationReport(egovMap);
        if(list == null || list.isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "출력할 대상이 없습니다."); // 나중에 커스텀 exception으로 대체
        }

        try {
            JasperReport jasperReport = jasperService.getJasperReport("certification"); // 임시하드코딩
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(list);
            Map<String, Object> parameters = new HashMap<>();
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);
            return jasperService.getJasperResonse(Arrays.asList(jasperPrint));
        } catch(JRException e) {
            throw new RuntimeException(); // 나중에 커스텀 exception으로 대체
        } catch(Exception e) {
            throw new RuntimeException(); // 나중에 커스텀 exception으로 대체
        }
    }
    
    public EgovMap selectLectureDetail(EgovMap param) {
        EgovMap vo = lectureMapper.selectLectureDetail(param);
        if (vo == null) return null;

        Long crclmOid = (param.get("crclmOid") instanceof Number)
                ? ((Number) param.get("crclmOid")).longValue()
                : Long.parseLong(String.valueOf(param.get("crclmOid")));

        // 프로그램 / 추천과정 조회
        List<CourseProgramDTO> programList   = admin201Mapper.selectProgramListByCrclmOid(crclmOid);
        List<CourseRecommendDTO> recommendList = admin201Mapper.selectRecommendByCrclmOid(crclmOid);

        vo.put("programList", programList);
        vo.put("recommendList", recommendList);
        return vo;
    }

    @Override
    public EgovMap selectMyLectureDetail(EgovMap param) {
        EgovMap vo = lectureMapper.selectMyLectureDetail(param);
        if (vo == null) return null;

        Long crclmOid = (param.get("crclmOid") instanceof Number)
                ? ((Number) param.get("crclmOid")).longValue()
                : Long.parseLong(String.valueOf(param.get("crclmOid")));

        // 프로그램 / 추천과정 조회
        List<CourseProgramDTO> programList   = admin201Mapper.selectProgramListByCrclmOid(crclmOid);
        List<CourseRecommendDTO> recommendList = admin201Mapper.selectRecommendByCrclmOid(crclmOid);

        vo.put("programList", programList);
        vo.put("recommendList", recommendList);
        return vo;
    }


    @Override
    public void applyLecture(CourseApplyRequestDto dto, Long userOid, MultipartFile file) throws Exception{

        Long crclmOid = dto.getCrclmOid();
        
        // 수강에서 자동 승인여부 체크
        LectureDto courseInfo = lectureMapper.selectCourSercptApprovalYn(dto);
        if(courseInfo == null) {
        	throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "해당 과정의 정보가 올바르지 않습니다.");
        }

        // 3) 유저 정보 조회
        BaseUser user = authMapper.selectUserByUserOid(userOid, aesComponent.getSecretKey());
        String userId = Objects.requireNonNull(SecurityUtil.getUser()).getUserId();
        Long finalFileOid = null;
        if(file != null && !file.isEmpty()) {
            // 파일 업로드
            try {
                EgovMap egovMap = new EgovMap();
                egovMap.put("path", "certificate");
                egovMap.put("uploadFiles", List.of(file));

                
                egovMap.put("regId", userId);
                egovMap.put("mdfcnId", userId);
				fileService.processFiles(egovMap);

	            // 파일에 대한 정보 DB에 저장
	            egovMap.put("tblNm", "user");    // 어떤 테이블의 파일인지
	            egovMap.put("tblOid", userOid);         // 어떤 테이블의 어떤 pk의 파일인지
	            fileService.saveFileMeta(egovMap);
	            
	            finalFileOid = (Long) egovMap.get("fileOid");
			} catch (IOException e) {
				log.error("수료증 파일 저장 실패", e);
	            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "파일 저장 중 오류가 발생했습니다.");
			}
        }

        // 4) 공통 파라미터 구성
        EgovMap param = new EgovMap();
        param.put("crclmOid", crclmOid);
        param.put("userOid", userOid);

        param.put("userId", user.getUserId());
        param.put("userNm", user.getUserNmKorn());
        param.put("instNm", user.getInstNm());
        param.put("regId", userId);
        String mpno = user.getMpnoPfx() + "-"
                + user.getMpnoMid() + "-"
                + user.getMpnoSfx();
        param.put("mpno", aesComponent.encrypt(mpno)); // 암호화
        param.put("email", aesComponent.encrypt(user.getEmlLcal() + '@' + user.getEmlDmn())); // 암호화
        
        if(finalFileOid != null) {
            param.put("sbmsnDcmntYn", "Y");
            param.put("sbmsnDcmntFileOid", finalFileOid);
        }else {
        	param.put("sbmsnDcmntYn", StringUtils.hasText(dto.getSbmsnDcmntYn()) ? dto.getSbmsnDcmntYn() : "N");
            param.put("sbmsnDcmntFileOid", dto.getSbmsnDcmntFileOid());
        }

        param.put("prctrType", dto.getPrctrType());
        param.put("workerTypeEtc", dto.getWorkerTypeEtc());
        param.put("ccpsYn", dto.getCcpsYn());
        param.put("ccpsTaskExpln", dto.getCcpsTaskExpln());
        
        // 수강의 자동 승인여부에 따른 값 지정
        String status = "Y".equals(courseInfo.getRcptAprvYn()) ? "승인대기" : "승인";
        param.put("aplyStts", status);

        // 5) 취소 이력 있는지 확인
        EgovMap canceled = lectureMapper.selectCanceledApply(crclmOid, userOid);

        if (canceled != null) {
            // 취소 이력이 있으면 → 그 행을 재활성화(UPDATE)
            param.put("crclmAplyOid", canceled.get("crclmAplyOid"));
            param.put("mdfcnId", user.getUserId());
            
            lectureMapper.updateCourseApplyReapply(param);
        } else {
            // 취소 이력도 없으면 → 새로 INSERT
            param.put("regId", user.getUserId());
            // crclmAplyOid 리턴
            lectureMapper.insertCourseApply(param);
        }
        
        // completion insert
        lectureMapper.insertUserCourseCompletion(param);
    }

    @Override
    public void cancelMyLecture(Long crclmAplyOid, Long userOid, String userId) {
        // 1. 먼저 신청 정보 조회
        EgovMap lectureApply = lectureMapper.selectLectureApplyByNo(crclmAplyOid);

        // 2. 신청 정보가 없는 경우
        if (lectureApply == null) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "존재하지 않는 수강 신청입니다.");
        }

        // 3. 본인의 신청인지 확인
        Long applyUserOid = (lectureApply.get("userOid") instanceof Number)
                ? ((Number) lectureApply.get("userOid")).longValue()
                : Long.parseLong(String.valueOf(lectureApply.get("userOid")));
        
        if (!applyUserOid.equals(userOid)) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "본인의 수강 신청만 취소할 수 있습니다.");
        }

        // 교육완료 및 수료 여부 체크
        String progressStatus = String.valueOf(lectureApply.get("progressStatus"));
        String fnshYn = String.valueOf(lectureApply.get("fnshYn"));
        
        // 교육 수료한 경우 취소 불가
        if ("Y".equals(fnshYn)) {
            throw new BusinessException(ErrorCode.COURSE_ALREADY_COMPLETED, "이수 완료된 사용자는 미승인 처리할 수 없습니다.");
        }

        // 교육이 이미 종료된 경우 취소 불가
        if ("END".equals(progressStatus)) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "종료된 교육은 취소할 수 없습니다.");
        }
        
        // 5) 수강 신청시 제출한 수료증 존재 여부 확인
        UserCertificateDto cert = lectureMapper.selectUserCourseApplyCertificate(crclmAplyOid, userOid);
        if (cert != null) {
            String path   = (String) cert.getStrgFilePath();
            String name   = (String) cert.getStrgFileNm();

            // 2) 물리 파일 삭제
            try {
                fileUploadService.deleteStoredFile(path, name);
            } catch (IOException e) {
                log.warn("수료증 파일 삭제 실패 path={}, name={}", path, name, e);
                throw new RuntimeException("수료증 파일 삭제 중 오류가 발생했습니다.");
            }

            // 3) file 하드 삭제
            EgovMap fileParam = new EgovMap();
            fileParam.put("tblNm", "user");
            fileParam.put("tblOid", userOid);
            fileParam.put("fileOid", cert.getUserDplmOid());
            lectureMapper.deleteCertificateFiles(fileParam);
        }
        
        // 수료관리 레코드 삭제
        lectureMapper.deleteMyLectureCrclmCmcrsMng(crclmAplyOid);
        // 사용자 취소시 aply 데이터 삭제 
        lectureMapper.cancelDeleteMyLecture(crclmAplyOid);
        
    }

    @Override
    public List<EgovMap> getAttendanceList(Long crclmOid, Long userOid) {
        return lectureMapper.selectAttendanceList(crclmOid, userOid);
    }

	@Override
	public void selectExistApplyUser(CourseApplyRequestDto dto, Long userOid) {
		
		Long crclmOid = dto.getCrclmOid();
        // 현재 유효한 신청(취소 제외)이 있는지 체크 (중복 신청 방지)
        int activeCount = lectureMapper.selectExistApplyUser(crclmOid, userOid);
        if (activeCount > 0) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "이미 수강신청된 인원입니다.");
        }
        
        // 2) 수강 가능 인원 체크 (이 쿼리 안에서도 apply_status <> '취소' 조건이 잡혀 있어야 함)
        int isCourseApplyOver = lectureMapper.selectCourseApplyOverYn(dto); // 1 가능 / 0 불가
        if (isCourseApplyOver == 0) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "해당 과정의 수강 가능 인원이 모두 마감되었습니다.");
        }
        
        // 수강에서 자동 승인여부 체크
        LectureDto courseInfo = lectureMapper.selectCourSercptApprovalYn(dto);
        if(courseInfo == null) {
        	throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "해당 과정의 정보가 올바르지 않습니다.");
        }
	}
}
