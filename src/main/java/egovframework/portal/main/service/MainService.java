package egovframework.portal.main.service;

import egovframework.portal.main.domain.*;

import java.util.List;

public interface MainService {
	List<CourseResponseDTO> selectMainCourseList();
	List<CourseResponseDTO> selectUserCourseList(Long userOid);
	List<NoticeResponseDTO> selectNoticePostList();
	List<CardResponseDTO> selectCardNewsPostList();
	List<VideoResponseDTO> selectVideoPostList();
	List<EduResponseDTO> selectEduPostList();

	/** 교육과정 캐시 무효화 */
	void evictCourseCache();
	/** 공지사항 캐시 무효화 */
	void evictNoticeCache();
	/** 카드뉴스 캐시 무효화 */
	void evictCardNewsCache();
	/** 영상 캐시 무효화 */
	void evictVideoCache();
	/** 교육자료 캐시 무효화 */
	void evictEduCache();
}
