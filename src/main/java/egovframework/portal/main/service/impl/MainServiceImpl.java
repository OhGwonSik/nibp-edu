package egovframework.portal.main.service.impl;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import egovframework.common.file.domain.FileDTO;
import egovframework.common.file.mapper.FileMapper;
import egovframework.portal.main.domain.*;
import egovframework.portal.main.mapper.MainMapper;
import egovframework.portal.main.service.MainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class MainServiceImpl extends EgovAbstractServiceImpl implements MainService {
	private final MainMapper mainMapper;
	private final FileMapper fileMapper;

	private static final String COURSE_CACHE_KEY = "mainCourseList";
	private static final String NOTICE_CACHE_KEY = "mainNoticeList";
	private static final String CARDNEWS_CACHE_KEY = "mainCardNewsList";
	private static final String VIDEO_CACHE_KEY = "mainVideoList";
	private static final String EDU_CACHE_KEY = "mainEduList";

	@Value("${app.cache.main.expire-seconds:30}")
	private int mainCacheExpireSeconds;

	private Cache<String, List<?>> mainCache;

	@PostConstruct
	public void init() {
		mainCache = Caffeine.newBuilder()
			.expireAfterWrite(mainCacheExpireSeconds, TimeUnit.SECONDS)
			.build();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<CourseResponseDTO> selectMainCourseList() {
		List<CourseResponseDTO> cachedList = (List<CourseResponseDTO>) mainCache.getIfPresent(COURSE_CACHE_KEY);
		if (cachedList != null) {
			log.debug("Serving course list from cache");
			return cachedList;
		}

		log.debug("Fetching course list from database");
		List<CourseResponseDTO> courseList = mainMapper.selectMainCourseList();
		mainCache.put(COURSE_CACHE_KEY, courseList);
		return courseList;
	}

	@Override
	public List<CourseResponseDTO> selectUserCourseList(Long userOid) {
		List<CourseResponseDTO> userCourseList = mainMapper.selectUserCourseList(userOid);
		return userCourseList;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<NoticeResponseDTO> selectNoticePostList() {
		List<NoticeResponseDTO> cachedList = (List<NoticeResponseDTO>) mainCache.getIfPresent(NOTICE_CACHE_KEY);
		if (cachedList != null) {
			log.debug("Serving notice list from cache");
			return cachedList;
		}

		log.debug("Fetching notice list from database");
		List<NoticeResponseDTO> noticePostList = mainMapper.selectNoticePostList();

		for (NoticeResponseDTO noticeResponseDTO : noticePostList) {
			EgovMap egovMap = new EgovMap();
			egovMap.put("tblNm", "ntc");
			egovMap.put("tblOid", noticeResponseDTO.getNtcOid());
			List<FileDTO> attachFileList = fileMapper.selectAttachmentFileByTableNameAndTablePk(egovMap);
			noticeResponseDTO.setAttachments(attachFileList);
		}

		mainCache.put(NOTICE_CACHE_KEY, noticePostList);
		return noticePostList;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<CardResponseDTO> selectCardNewsPostList() {
		List<CardResponseDTO> cachedList = (List<CardResponseDTO>) mainCache.getIfPresent(CARDNEWS_CACHE_KEY);
		if (cachedList != null) {
			log.debug("Serving card news list from cache");
			return cachedList;
		}

		log.debug("Fetching card news list from database");
		List<CardResponseDTO> cardNewsPostList = mainMapper.selectCardNewsPostList();
		mainCache.put(CARDNEWS_CACHE_KEY, cardNewsPostList);
		return cardNewsPostList;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<VideoResponseDTO> selectVideoPostList() {
		List<VideoResponseDTO> cachedList = (List<VideoResponseDTO>) mainCache.getIfPresent(VIDEO_CACHE_KEY);
		if (cachedList != null) {
			log.debug("Serving video list from cache");
			return cachedList;
		}

		log.debug("Fetching video list from database");
		List<VideoResponseDTO> videoPostList = mainMapper.selectVideoPostList();
		mainCache.put(VIDEO_CACHE_KEY, videoPostList);
		return videoPostList;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<EduResponseDTO> selectEduPostList() {
		List<EduResponseDTO> cachedList = (List<EduResponseDTO>) mainCache.getIfPresent(EDU_CACHE_KEY);
		if (cachedList != null) {
			log.debug("Serving edu list from cache");
			return cachedList;
		}

		log.debug("Fetching edu list from database");
		List<EduResponseDTO> eduPostList = mainMapper.selectEduPostList();
		mainCache.put(EDU_CACHE_KEY, eduPostList);
		return eduPostList;
	}

	@Override
	public void evictCourseCache() {
		mainCache.invalidate(COURSE_CACHE_KEY);
		log.info("Course cache evicted");
	}

	@Override
	public void evictNoticeCache() {
		mainCache.invalidate(NOTICE_CACHE_KEY);
		log.info("Notice cache evicted");
	}

	@Override
	public void evictCardNewsCache() {
		mainCache.invalidate(CARDNEWS_CACHE_KEY);
		log.info("Card news cache evicted");
	}

	@Override
	public void evictVideoCache() {
		mainCache.invalidate(VIDEO_CACHE_KEY);
		log.info("Video cache evicted");
	}

	@Override
	public void evictEduCache() {
		mainCache.invalidate(EDU_CACHE_KEY);
		log.info("Edu cache evicted");
	}
}
