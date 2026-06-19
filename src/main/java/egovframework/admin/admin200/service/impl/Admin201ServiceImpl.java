package egovframework.admin.admin200.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import egovframework.admin.admin200.domain.*;
import egovframework.admin.admin200.dto.Admin201DTO;
import egovframework.admin.admin200.dto.Admin201EmailDTO;
import egovframework.admin.admin200.mapper.Admin201Mapper;
import egovframework.admin.admin200.service.Admin201Service;
import egovframework.admin.admin500.domain.Admin501VO;
import egovframework.admin.admin500.service.Admin501Service;
import egovframework.common.component.AESComponent;
import egovframework.common.content.ContentProcessService;
import egovframework.common.exception.BusinessException;
import egovframework.portal.main.service.MainService;
import egovframework.common.exception.ErrorCode;
import egovframework.common.file.domain.FileDTO;
import egovframework.common.file.mapper.FileMapper;
import egovframework.common.file.service.FileDownloadService;
import egovframework.common.file.service.FileService;
import egovframework.common.util.CommonUtil;
import egovframework.common.util.MaskingUtil;
import egovframework.common.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.jsoup.Jsoup;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;


@Slf4j
@Service
@RequiredArgsConstructor
public class Admin201ServiceImpl extends EgovAbstractServiceImpl implements Admin201Service {
	private final Admin201Mapper admin201Mapper;
	private final Admin501Service admin501Service;
	private final FileDownloadService fileDownloadService;
    // private final ExcelComponent excelComponent;
    // private final ExcelConfig excelConfig;
    private final MaskingUtil maskingUtil;
	private final FileService fileService;
	private final FileMapper fileMapper;
	private final ContentProcessService contentProcessService;
    private final AESComponent aesComponent;
    private final MainService mainService;

	@Override
	public List<Admin201VO> selectAdmin201List(EgovMap egovMap) {
		// 추가 로직 있을 시 반영
		// return admin201Mapper.selectAdmin201List(egovMap);
		return null;
	}

    @Override
    public PageInfo<EgovMap> selectAdmin201Page(EgovMap cond) {
        int pageNum  = Integer.parseInt(String.valueOf(cond.getOrDefault("page", 1)));
        int pageSize = Integer.parseInt(String.valueOf(cond.getOrDefault("size", 10)));
        PageHelper.startPage(pageNum, pageSize);
        return PageInfo.of(admin201Mapper.selectAdmin201List(cond));
    }

	@Override
	public List<EgovMap> selectAdmin201SatisfactionSurveyList(EgovMap egovMap) {
		return admin201Mapper.selectAdmin201SatisfactionSurveyList(egovMap);
	}

	@Transactional
	@Override
	public int insertAdmin201Survey(Admin201SaveDTO admin201SaveDTO, MultipartFile file) throws IOException {
		int count = 0;

		log.info("교육 등록 admin201SaveDTO ===============> {}", admin201SaveDTO);
		log.info("교육 등록 file ===============> {}", file);

		String userId = SecurityUtil.getUser().getUserId();
		admin201SaveDTO.setRegId(userId);
		admin201SaveDTO.setMdfcnId(userId);

		EgovMap uploadParam = new EgovMap();

		// 썸네일 첨부 했으면 업로드
		if (file != null && !file.isEmpty()) {
			log.info("fileService.processFiles 실행 되는지 확인");
			uploadParam.put("uploadFiles", Collections.singletonList(file));
		}

		// ckeditor 이미지 올렸으면 업로드
		if (!CollectionUtils.isEmpty(admin201SaveDTO.getEditorFiles())) {
			uploadParam.put("content", admin201SaveDTO.getCrclmCn());
			uploadParam.put("editorFiles", fileService.convertCkEditorFileDtoToMap(admin201SaveDTO.getEditorFiles()));
		}

		// 썸네일 첨부 했거나 ck에디터 이미지 올린 것이 있으면 파일 업로드
		if ((file != null && !file.isEmpty()) || !CollectionUtils.isEmpty(admin201SaveDTO.getEditorFiles())) {
			uploadParam.put("path", "course_thumb");
			uploadParam.put("regId", userId);
			uploadParam.put("mdfcnId", userId);
			fileService.processFiles(uploadParam);

			if (!CollectionUtils.isEmpty(admin201SaveDTO.getEditorFiles())) {
				admin201SaveDTO.setCrclmCn(contentProcessService.processHtmlContent((String) uploadParam.get("content")));
			}
		}

		// 만족도 조사 Y이고 만족도 설문 매핑한 경우
		if (Objects.equals(admin201SaveDTO.getSrvyYn(), "Y") && admin201SaveDTO.getSrvyFileOid() != null) {
			// 설문 먼저 생성 (기존꺼 복사)
			Admin501VO admin501VO = new Admin501VO();
			admin501VO.setSrvyOid(admin201SaveDTO.getSrvyFileOid());
			admin501VO.setSrvyTtl(admin201SaveDTO.getNewSrvyTtl());
			admin501VO.setSrvyBgngDt(admin201SaveDTO.getSrvyBgngDt());
			admin501VO.setSrvyEndDt(admin201SaveDTO.getSrvyEndDt());

			int newSrvyOid = admin501Service.insertAdmin501SurveyCopy(admin501VO);

			admin201SaveDTO.setSrvyFileOid((long) newSrvyOid);
		}

		if (admin201SaveDTO.getCrclmCn() != null) {
			admin201SaveDTO.setCrclmCn(contentProcessService.processHtmlContent(admin201SaveDTO.getCrclmCn()));
		}

        // contents_text 생성
        String html = admin201SaveDTO.getCrclmCn();
        String text = Jsoup.parse(html == null ? "" : html).text();
        text = text.replace('\u00A0', ' ').replaceAll("\\s+", " ").trim();
        admin201SaveDTO.setCrclmCnTxt(text);

		// crclm insert
		count = admin201Mapper.insertAdmin201(admin201SaveDTO);
		if(count == 0) {
			throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "강의 저장 에러");
		}
		// crclm_prgrm insert 있는 경우에
		
		for(CourseProgramDTO courseProgramDTO : admin201SaveDTO.getProgramList()) {
			courseProgramDTO.setRegId(userId);
			courseProgramDTO.setMdfcnId(userId);
			courseProgramDTO.setCrclmOid(admin201SaveDTO.getCrclmOid());
			
			count = admin201Mapper.insertProgram(courseProgramDTO);
			if(count == 0) {
				throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "교육구성 저장 에러");
			}
		}
		// crclm_rcmdtn insert 있는 경우에
		for(CourseRecommendDTO courseRecommendDTO : admin201SaveDTO.getRecommendList()) {
			courseRecommendDTO.setRegId(userId);
			courseRecommendDTO.setMdfcnId(userId);
			courseRecommendDTO.setTrgtCrclmOid(admin201SaveDTO.getCrclmOid());
			
			count = admin201Mapper.insertCourseRecommend(courseRecommendDTO);
			if(count == 0) {
				throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "추천강의 저장 에러");
			}
		}

		// 썸네일 첨부 했으면 file 테이블에 정보 저장
		// 1. fileService.processFiles
		// 2. admin201Mapper.insertAdmin201(admin201SaveDTO);
		// 3. fileService.saveFileMeta
		// 순서 이렇게 한 이유는 다음과 같음
		// 1번은 content에 이미지 있을 때 temp 경로로 되어 있던거를 실제 경로로 바꾸려고 한 거
		// 2번은 fileService.saveFileMeta가 file에 파일에 대한 정보 저장하는 건데 이거 하려면 pk가 필요해서 insert 먼저 실행한 거
		if(file != null && !file.isEmpty()) {
			log.info("fileService.saveFileMeta 실행 되는지 확인");
			uploadParam.put("tblNm", "crclm");
			uploadParam.put("tblOid", admin201SaveDTO.getCrclmOid());
			uploadParam.put("thmbYn", "Y");
			fileService.saveFileMeta(uploadParam);
		}

		// 교육과정 캐시 무효화
		mainService.evictCourseCache();

		return count;
	}

	@Transactional
	@Override
	public int upsertAdmin201Survey(Admin201UpsertDTO admin201UpsertDTO, MultipartFile file) throws IOException {
		int count = 0;
		
		String userId = SecurityUtil.getUser().getUserId();
		admin201UpsertDTO.setRegId(userId);
		admin201UpsertDTO.setMdfcnId(userId);

		EgovMap uploadParam = new EgovMap();

		// 썸네일 첨부 했으면 업로드
		if (file != null && !file.isEmpty()) {
			log.info("fileService.processFiles 실행 되는지 확인");
			uploadParam.put("uploadFiles", Collections.singletonList(file));
		}

		// ckeditor 이미지 올렸으면 업로드
		if (!CollectionUtils.isEmpty(admin201UpsertDTO.getEditorFiles())) {
			uploadParam.put("content", admin201UpsertDTO.getCrclmCn());
			uploadParam.put("editorFiles", fileService.convertCkEditorFileDtoToMap(admin201UpsertDTO.getEditorFiles()));
		}

		// 썸네일 첨부 했거나 ck에디터 이미지 올린 것이 있으면 파일 업로드
		if ((file != null && !file.isEmpty()) || !CollectionUtils.isEmpty(admin201UpsertDTO.getEditorFiles())) {
			uploadParam.put("path", "course_thumb");
			uploadParam.put("regId", userId);
			uploadParam.put("mdfcnId", userId);
			fileService.processFiles(uploadParam);

			// 본문 이미지 리사이징 처리
			if (!CollectionUtils.isEmpty(admin201UpsertDTO.getEditorFiles())) {
				admin201UpsertDTO.setCrclmCn(contentProcessService.processHtmlContent((String) uploadParam.get("content")));
			}
		}

        // contents_text 생성
        String html = admin201UpsertDTO.getCrclmCn();
        String text = Jsoup.parse(html == null ? "" : html).text();
        text = text.replace('\u00A0', ' ').replaceAll("\\s+", " ").trim();
        admin201UpsertDTO.setCrclmCnTxt(text);
        
        // 만족도 조사 분기
        if (Objects.equals(admin201UpsertDTO.getSrvyYn(), "Y")) {
        	if(Boolean.TRUE.equals(admin201UpsertDTO.getIsNewSurvey())) {
        		// 만족도 조사 복사
        		Admin501VO admin501VO = new Admin501VO();
                admin501VO.setSrvyOid(admin201UpsertDTO.getSrvyFileOid()); // 템플릿 번호
                admin501VO.setSrvyTtl(admin201UpsertDTO.getNewSrvyTtl());
                admin501VO.setSrvyBgngDt(admin201UpsertDTO.getSrvyBgngDt());
                admin501VO.setSrvyEndDt(admin201UpsertDTO.getSrvyEndDt());

                int newSrvyOid = admin501Service.insertAdmin501SurveyCopy(admin501VO);
                
                admin201UpsertDTO.setSrvyFileOid((long) newSrvyOid);
        	}else {
        		// 기존 설문 유지 시 날짜만 업데이트
                if (admin201UpsertDTO.getSrvyFileOid() != null) {
                    admin201Mapper.updateAdmin201SurveyDt(admin201UpsertDTO);
                }
        	}
        }

		// crclm update
		count = admin201Mapper.updateAdmin201(admin201UpsertDTO);
		if(count == 0) {
			throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "강의 수정 에러");
		}

		// crclm_prgrm delete
		if(admin201UpsertDTO.getDeletedProgramNos() != null && !admin201UpsertDTO.getDeletedProgramNos().isEmpty()) {
			count = admin201Mapper.deleteProgramsByIds(admin201UpsertDTO.getDeletedProgramNos());
			if(count == 0) {
				throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "교육과정 삭제 에러");
			}
		}
		
		// crclm_prgrm insert / update
		for(CourseProgramDTO courseProgramData : admin201UpsertDTO.getProgramList()) {
			courseProgramData.setRegId(userId);
			courseProgramData.setMdfcnId(userId);
			courseProgramData.setCrclmOid(admin201UpsertDTO.getCrclmOid());
			
			Long crclmPrgrmOid = courseProgramData.getCrclmPrgrmOid();
			if(crclmPrgrmOid == null || crclmPrgrmOid == 0) {
				count = admin201Mapper.insertProgram(courseProgramData);
				if(count == 0) {
					throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "교육과정 생성 에러");
				}
			}else {
				count = admin201Mapper.updateProgram(courseProgramData);
				if(count == 0) {
					throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "교육과정 수정 에러");
				}
			}
		}
		
		// crclm_rcmdtn delete
		if(admin201UpsertDTO.getDeletedRecommendNos() != null && !admin201UpsertDTO.getDeletedRecommendNos().isEmpty()) {
			count = admin201Mapper.deleteCourseRecommendByIds(admin201UpsertDTO.getCrclmOid(), admin201UpsertDTO.getDeletedRecommendNos());
			if(count == 0) {
				throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "추천강의 삭제 에러");
			}
		}
		// crclm_rcmdtn insert
		for(CourseRecommendDTO courseRecommendData : admin201UpsertDTO.getRecommendList()) {
			courseRecommendData.setRegId(userId);
			courseRecommendData.setMdfcnId(userId);
			courseRecommendData.setTrgtCrclmOid(admin201UpsertDTO.getCrclmOid());
			
			count = admin201Mapper.insertCourseRecommend(courseRecommendData);
			if(count == 0) {
				throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "추천강의 생성 에러");
			}
		}

		// 파일 삭제
		handleFileDeletes(admin201UpsertDTO.getDeletedThumbnailFileNos());

		// 새 썸네일 파일이 있을 경우
		if (file != null && !file.isEmpty()) {
			// 기존 썸네일(Y) 레코드는 새 썸네일을 저장하기 전에 use_yn='N'으로 비활성화한다.
			disableExistingThumbnail(admin201UpsertDTO.getCrclmOid(), userId);
			uploadParam.put("tblNm", "crclm");
			uploadParam.put("tblOid", admin201UpsertDTO.getCrclmOid());
			uploadParam.put("thmbYn", "Y");
			fileService.saveFileMeta(uploadParam);
		}

		// 교육과정 캐시 무효화
		mainService.evictCourseCache();

		return count;
	}
	
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void upsertAdmin201(EgovMap egovMap) {
//        try {
//            // 1) 부모 업서트
//            Long crclmOid = CommonUtil.toLong(egovMap.get("crclmOid"));
//            int updated = 0;
//            if (crclmOid != null && crclmOid > 0) {
//                updated = admin201Mapper.updateAdmin201(egovMap);
//            }
//            if (updated == 0) {
//                admin201Mapper.insertAdmin201(egovMap); // useGeneratedKeys=true
//                crclmOid = CommonUtil.toLong(egovMap.get("crclmOid")); // 생성된 PK 주입됨
//                if (crclmOid == null || crclmOid <= 0) throw new IllegalStateException("crclmOid not generated");
//            }
//
//            // 하위 공통값
//            String regId = nv(egovMap.get("regId"), "admin");
//            String mdfcnId = nv(egovMap.get("mdfcnId"), "admin");
//
//            // 2) 삭제 예약 먼저 처리
//            deleteChildren(crclmOid, egovMap);
//
//            // 3) 세부 프로그램
//            List<Map<String, Object>> programs = asList(egovMap.get("programs"));
//            if (programs != null) {
//                for (int i = 0; i < programs.size(); i++) {
//                    Map<String, Object> row = programs.get(i);
//                    row.put("crclmOid", crclmOid);
//                    row.put("crclmPrgrmSeq", nzInt(row.get("crclmPrgrmSeq"), i + 1));
//                    row.put("regId", regId);
//                    row.put("mdfcnId", mdfcnId);
//
//                    Long crclmPrgrmOid = CommonUtil.toLong(row.get("crclmPrgrmOid"));
//                    if (crclmPrgrmOid != null && crclmPrgrmOid > 0) {
//                        admin201Mapper.updateProgram(row);
//                    } else {
//                        admin201Mapper.insertProgram(row);
//                    }
//                }
//            }
//
//            // 4) 관련자료
//            List<Map<String, Object>> refDatas = asList(egovMap.get("refDatas"));
//            if (refDatas != null) {
//                for (int i = 0; i < refDatas.size(); i++) {
//                    Map<String, Object> row = refDatas.get(i);
//                    row.put("crclmOid", crclmOid);
//                    row.put("refDataSeq", nzInt(row.get("refDataSeq"), i + 1));
//                    row.put("regId", regId);
//                    row.put("mdfcnId", mdfcnId);
//
//                    Long refDataNo = CommonUtil.toLong(row.get("refDataNo"));
//                    if (refDataNo != null && refDataNo > 0) {
//                        admin201Mapper.updateRefData(row);
//                    } else {
//                        admin201Mapper.insertRefData(row);
//                    }
//                }
//            }
//
//            // 5) 교육교재
//            List<Map<String, Object>> materials = asList(egovMap.get("materials"));
//            if (materials != null) {
//                for (int i = 0; i < materials.size(); i++) {
//                    Map<String, Object> row = materials.get(i);
//                    row.put("crclmOid", crclmOid);
//                    row.put("materialSeq", nzInt(row.get("materialSeq"), i + 1));
//                    row.put("regId", regId);
//                    row.put("mdfcnId", mdfcnId);
//
//                    Long materialNo = CommonUtil.toLong(row.get("materialNo"));
//                    if (materialNo != null && materialNo > 0) {
//                        admin201Mapper.updateMaterial(row);
//                    } else {
//                        admin201Mapper.insertMaterial(row);
//                    }
//                }
//            }
//
//        } catch (Exception e) {
//            log.error("upsertAdmin201 failed. param={}", egovMap, e);
//            throw e;
//        }
    }

    private void deleteChildren(Long crclmOid, EgovMap egovMap) {
        // 개별 PK 삭제(수정 모드)
        List<Long> delP = asLongList(egovMap.get("deletedProgramNos"));
        if (delP != null && !delP.isEmpty()) admin201Mapper.deleteProgramsByIds(delP);

        List<Long> delR = asLongList(egovMap.get("deletedRefDataNos"));
        if (delR != null && !delR.isEmpty()) admin201Mapper.deleteRefDatasByIds(delR);

        List<Long> delM = asLongList(egovMap.get("deletedMaterialNos"));
        if (delM != null && !delM.isEmpty()) admin201Mapper.deleteMaterialsByIds(delM);
    }

    @Override
    public Admin201DTO selectAdmin201Detail(EgovMap param) {
    	Admin201DTO vo = admin201Mapper.selectAdmin201Detail(param);
        if (vo == null) return null;

        Long crclmOid = (param.get("crclmOid") instanceof Number)
                ? ((Number) param.get("crclmOid")).longValue()
                : Long.parseLong(String.valueOf(param.get("crclmOid")));
		EgovMap fileSelectParam = new EgovMap();
		fileSelectParam.put("tblNm", "crclm");
		fileSelectParam.put("tblOid", crclmOid);
		List<FileDTO> thumbnailFile = fileMapper.selectAttachmentFileByTableNameAndTablePk(fileSelectParam);
		// 썸네일이 있을 경우에 썸네일 파일 정보 설정
		if (!CollectionUtils.isEmpty(thumbnailFile)) {
			vo.setThumbFile(thumbnailFile.get(0));
		}

        vo.setProgramList(admin201Mapper.selectProgramListByCrclmOid(crclmOid));
        vo.setRecommendList(admin201Mapper.selectRecommendByCrclmOid(crclmOid));
        return vo;
    }

    @Override
    public int deleteAdmin201(Long crclmOid) {
        // 연관(자식) 먼저 삭제 → 본 테이블 삭제
    	int count = 0;
    	String userId = SecurityUtil.getUser().getUserId();
    	Admin201DTO admin201DTO = new Admin201DTO(); 
    	
        admin201Mapper.deleteProgramsByCrclmOid(crclmOid);
        admin201Mapper.deleteCourseRecommendById(crclmOid);
        
        admin201DTO.setRegId(userId);
        admin201DTO.setMdfcnId(userId);
        admin201DTO.setCrclmOid(crclmOid);
        count = admin201Mapper.deleteAdmin201(admin201DTO);

        if(count == 0) {
			throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "강의 삭제 에러");
        }

        // 교육과정 캐시 무효화
        mainService.evictCourseCache();

        return count;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> asList(Object o) { return (List<Map<String, Object>>) o; }

    private static List<Long> asLongList(Object o) {
        if (o == null) return null;
        if (o instanceof List) {
            List<?> src = (List<?>) o;
            List<Long> r = new java.util.ArrayList<>(src.size());
            for (Object v : src) r.add(CommonUtil.toLong(v));
            return r;
        }
        return null;
    }

    private static String nv(Object o, String d) { return o == null ? d : String.valueOf(o); }
    private static int nzInt(Object o, int d) {
        if (o == null) return d;
        try { return Integer.parseInt(String.valueOf(o)); } catch (Exception e) { return d; }
    }

	@Override
	public ResponseEntity<Resource> downloadAdmin201Thumbnail(Long courseThumbNo) {
		Admin201ThumbVO admin201Thumb = admin201Mapper.selectAdmin201ThumbByCourseThumbNo(courseThumbNo);
		if (admin201Thumb == null || !"Y".equalsIgnoreCase(admin201Thumb.getUseYn())) {
			throw new BusinessException(ErrorCode.FILE_NOT_FOUND, "썸네일 첨부 파일을 찾을 수 없습니다.");
		}

		try {
			return fileDownloadService.downloadFile(
					admin201Thumb.getStrgFilePath(),
					admin201Thumb.getFileNm(), 
					admin201Thumb.getFileOriginNm(), 
					admin201Thumb.getStrgFileCpct()
			);
		} catch (IOException e) {
			throw new BusinessException(ErrorCode.FILE_DOWNLOAD_FAILED, "파일 다운로드 실패", e);
		}
	}

    @Override
    public List<Admin201EmailDTO> selectUserListForAlarm(Long crclmOid) {
        List<Admin201EmailDTO> result = admin201Mapper.selectUserListForAlarm(crclmOid, aesComponent.getSecretKey());

        if (SecurityUtil.getUser() != null && "N".equals(SecurityUtil.getUser().getPrvcUseYn())) {
            return maskingUtil.maskList(result);
        }
        return result;
    }

    // 파일 삭제
	private void handleFileDeletes(List<Long> deleteCnAttachNos) {
		if (deleteCnAttachNos == null || deleteCnAttachNos.isEmpty()) {
			return;
		}

		for (Long cnAttachNo : deleteCnAttachNos) {
			FileDTO fileDTO = fileMapper.selectFileByFileNo(cnAttachNo);

			if (fileDTO == null) {
				continue;
			}

			EgovMap deleteParam = new EgovMap();
			deleteParam.put("mdfcnId", SecurityUtil.getUser().getUserId());
			deleteParam.put("fileOid", cnAttachNo);
			int deleteResult = fileMapper.deleteFileByFileNo(deleteParam);

			if (deleteResult == 0) {
				log.warn("Failed to delete attach record: {}", cnAttachNo);
			}
		}
	}

	/**
	 * 기존 썸네일 파일(thumbnail_yn = 'Y')이 존재하면 use_yn='N'으로 비활성화한다.
	 * 새 썸네일을 저장하기 전에 호출하여 file에 썸네일이 둘 이상 남지 않도록 보장한다.
	 * @param fileOid	파일 PK
	 * @param userId	갱신자 ID (use_yn 변경자)
	 */
	private void disableExistingThumbnail(Long fileOid, String userId) {
		if (fileOid == null) {
			return;
		}
		EgovMap queryParam = new EgovMap();
		queryParam.put("tblNm", "crclm");
		queryParam.put("tblOid", fileOid);
		List<FileDTO> attachments = fileMapper.selectAttachmentFileByTableNameAndTablePk(queryParam);
		if (CollectionUtils.isEmpty(attachments)) {
			return;
		}
		for (FileDTO file : attachments) {
			if (file == null || file.getFileOid() == null) {
				continue;
			}
			if (!"Y".equalsIgnoreCase(file.getThmbYn())) {
				continue; // 일반 첨부는 건드리지 않는다.
			}
			EgovMap deleteParam = new EgovMap();
			deleteParam.put("fileOid", file.getFileOid());
			deleteParam.put("mdfcnId", userId);
			fileMapper.deleteFileByFileNo(deleteParam); // use_yn='N' 처리
		}
	}
}
