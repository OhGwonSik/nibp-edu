package egovframework.admin.admin600.service.impl;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.jsoup.internal.StringUtil;
import org.springframework.stereotype.Service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import egovframework.admin.admin600.domain.Admin618DTO;
import egovframework.admin.admin600.domain.Admin618DeleteDTO;
import egovframework.admin.admin600.domain.Admin618ExcelDTO;
import egovframework.admin.admin600.domain.Admin618FilterDTO;
import egovframework.admin.admin600.domain.Admin618VO;
import egovframework.admin.admin600.mapper.Admin618Mapper;
import egovframework.admin.admin600.service.Admin618Service;
import egovframework.common.excel.component.ExcelComponent;
import egovframework.common.excel.domain.ExcelConfig;
import egovframework.common.excel.domain.ExcelExportResult;
import egovframework.common.excel.domain.ExcelPageConfigDTO;
import egovframework.common.exception.BusinessException;
import egovframework.common.exception.ErrorCode;
import egovframework.portal.main.service.MainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * @ClassName : Admin618ServiceImpl.java
 * @Description : 비디오 관리 서비스 구현체
 *
 * @author : balee
 * @since  : 2025. 11. 27
 * @version : 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class Admin618ServiceImpl extends EgovAbstractServiceImpl implements Admin618Service {
	private final Admin618Mapper admin618Mapper;
	private final ExcelComponent excelComponent;
	private final ExcelConfig excelConfig;
	private final MainService mainService;

	@Override
	public PageInfo<Admin618VO> selectAdmin618List(Admin618FilterDTO filter) {
		PageHelper.startPage(filter.getPage(), filter.getSize(), filter.getSortBy());

		List<Admin618VO> admin618List = admin618Mapper.selectAdmin618List(filter);

		return new PageInfo<>(admin618List);
	}

	@Override
	public Admin618VO selectAdmin618(Long vdoOid) {
		// 조회수 증가
		admin618Mapper.updateAdmin618HitCnt(vdoOid);
		return admin618Mapper.selectAdmin618(vdoOid);
	}

	private String convertAndValidateYoutubeUrl(String youtubeUrl) {
		if (StringUtil.isBlank(youtubeUrl)) {
			throw new BusinessException(ErrorCode.VALIDATION_FAILED, "유효한 YouTube URL을 입력해주세요.");
		}

		String videoId = "";
		// 이미 embed URL인 경우
		if (youtubeUrl.contains("youtube.com/embed/")) {
			videoId = youtubeUrl.substring(youtubeUrl.lastIndexOf("/") + 1);
			if (videoId.contains("?")) {
				videoId = videoId.substring(0, videoId.indexOf("?"));
			}
		}
		// 공유용 URL인 경우 (youtu.be/ 형식)
		else if (youtubeUrl.contains("youtu.be/")) {
			videoId = youtubeUrl.substring(youtubeUrl.lastIndexOf("/") + 1);
		}
		// YouTube Shorts URL인 경우
		else if (youtubeUrl.contains("youtube.com/shorts/")) {
			videoId = youtubeUrl.substring(youtubeUrl.lastIndexOf("/") + 1);
		}
		// 일반 URL인 경우 (v= 파라미터 사용)
		else if (youtubeUrl.contains("v=")) {
			videoId = youtubeUrl.substring(youtubeUrl.indexOf("v=") + 2);
			if (videoId.contains("&")) {
				videoId = videoId.substring(0, videoId.indexOf("&"));
			}
		}
		// 유효하지 않은 URL 형식인 경우
		else {
			throw new BusinessException(ErrorCode.VALIDATION_FAILED, "유효한 YouTube URL 형식이 아닙니다.");
		}

		return "https://www.youtube.com/embed/" + videoId;
	}

	@Override
	public void insertAdmin618(Admin618DTO admin618DTO) {
		try {
			log.debug("insert video: {}", admin618DTO.getVdoOid());

			// YouTube URL 변환 및 유효성 검사
			if (!StringUtil.isBlank(admin618DTO.getVdoUrl())) {
//				admin618DTO.setVdoUrl(convertAndValidateYoutubeUrl(admin618DTO.getVdoUrl()));
				if (StringUtil.isBlank(admin618DTO.getThmbPath())) {
					admin618DTO.setThmbPath(this.generateYoutubeThumbnail(admin618DTO.getVdoUrl()));
				}
			} else {
				throw new BusinessException(ErrorCode.VALIDATION_FAILED, "유효한 YouTube 동영상 ID가 아닙니다.");
			}

			int result = admin618Mapper.insertAdmin618(admin618DTO);

			if (result == 0) {
				throw new BusinessException(ErrorCode.DATABASE_ERROR, "비디오 등록에 실패했습니다.");
			}

			// 영상 캐시 무효화
			mainService.evictVideoCache();

		} catch (BusinessException e) {
			throw e;
		} catch (Exception e) {
			log.error("insert video error", e);
			throw new BusinessException(ErrorCode.DATABASE_ERROR, "비디오 등록 중 오류 발생");
		}
	}

	@Override
	public void updateAdmin618(Admin618DTO admin618DTO) {
		try {
			log.debug("update video: {}", admin618DTO.getVdoOid());

			admin618DTO.setUseYn("Y");

			// YouTube URL 변환 및 유효성 검사
			if (!StringUtil.isBlank(admin618DTO.getVdoUrl())) {
//				admin618DTO.setVdoUrl(convertAndValidateYoutubeUrl(admin618DTO.getVdoUrl()));
				if (StringUtil.isBlank(admin618DTO.getThmbPath())) {
					admin618DTO.setThmbPath(this.generateYoutubeThumbnail(admin618DTO.getVdoUrl()));
				}
			} else {
				throw new BusinessException(ErrorCode.VALIDATION_FAILED, "유효한 YouTube 동영상 ID가 아닙니다.");
			}
			int result = admin618Mapper.updateAdmin618(admin618DTO);
			if(result == 0) {
				throw new BusinessException(ErrorCode.DATABASE_ERROR, "비디오 수정에 실패했습니다.");
			}

			// 영상 캐시 무효화
			mainService.evictVideoCache();
		} catch(BusinessException e) {
			throw e;
		} catch(Exception e) {
			throw new BusinessException(ErrorCode.DATABASE_ERROR, "비디오 수정 중 오류 발생");
		}
	}

	@Override
	public void deleteAdmin618(Admin618DeleteDTO admin618DeleteDTO) {
		log.debug("delete videos: {}", admin618DeleteDTO.getVideoNos());
		try {
			int result = admin618Mapper.deleteAdmin618(admin618DeleteDTO);
			if(result == 0) {
				throw new BusinessException(ErrorCode.DATABASE_ERROR, "비디오 삭제에 실패했습니다.");
			}

			// 영상 캐시 무효화
			mainService.evictVideoCache();
		} catch(BusinessException e) {
			throw e;
		} catch(Exception e) {
			throw new BusinessException(ErrorCode.DATABASE_ERROR, "비디오 삭제 중 오류 발생");
		}
	}

	@Override
	public ExcelExportResult admin618ExportExcel(EgovMap cond) throws IOException {
		List<Admin618ExcelDTO> admin618List = admin618Mapper.selectAdmin618ExcelList(cond);
		if(admin618List == null || admin618List.isEmpty()) {
			throw new BusinessException(ErrorCode.EXCEL_DOWNLOAD_NO_DATA, "엑셀 데이터가 존재하지 않습니다.");
		}

		String pageId = (String) cond.get("pageId");
		byte[] bytes = excelComponent.excelExportByPage(pageId, admin618List);

		ExcelPageConfigDTO pageInfo = excelConfig.getPages().get(pageId);

		String title = pageInfo.getTitle();
		String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
		String fileName = title + "_" + date + ".xlsx";

		return new ExcelExportResult(fileName, bytes);
	}

	private String generateYoutubeThumbnail(String youtubeUrl) {
		final String thumbnailPrefix = "https://img.youtube.com/vi/";
		final String thumbnailSuffix = "/0.jpg";

		String videoId = "";
		if (!StringUtil.isBlank(youtubeUrl)) {
			if (youtubeUrl.contains("youtube.com/embed/")) {
				videoId = youtubeUrl.substring(youtubeUrl.lastIndexOf("/") + 1);
				if (videoId.contains("?")) {
					videoId = videoId.substring(0, videoId.indexOf("?"));
				}
			} else if (youtubeUrl.contains("v=")) { // 
				videoId = youtubeUrl.substring(youtubeUrl.indexOf("v=") + 2);
				if (videoId.contains("&")) {
					videoId = videoId.substring(0, videoId.indexOf("&"));
				}
			} else if (youtubeUrl.contains("youtu.be/")) { // 단축 url 케이스
				videoId = youtubeUrl.substring(youtubeUrl.lastIndexOf("/") + 1);
				if (videoId.contains("?")) {
					videoId = videoId.substring(0, videoId.indexOf("?"));
				}
			} else if (youtubeUrl.contains("youtube.com/shorts/")) { // 쇼츠 케이스
				videoId = youtubeUrl.substring(youtubeUrl.lastIndexOf("/") + 1);
				if (videoId.contains("?")) {
					videoId = videoId.substring(0, videoId.indexOf("?"));
				}
			}
		}

		return !videoId.isEmpty() ? thumbnailPrefix + videoId + thumbnailSuffix : "";
	}
}