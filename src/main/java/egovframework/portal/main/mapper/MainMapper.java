package egovframework.portal.main.mapper;

import egovframework.portal.main.domain.*;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import java.util.List;

@Mapper
public interface MainMapper {
	List<CourseResponseDTO> selectMainCourseList();
	List<CourseResponseDTO> selectUserCourseList(Long userOid);
	List<NoticeResponseDTO> selectNoticePostList();
	List<CardResponseDTO> selectCardNewsPostList();
	List<VideoResponseDTO> selectVideoPostList();
	List<EduResponseDTO> selectEduPostList();
}
