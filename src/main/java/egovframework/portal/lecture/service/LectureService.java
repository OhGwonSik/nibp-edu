package egovframework.portal.lecture.service;

import java.util.List;

import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.github.pagehelper.PageInfo;

import egovframework.portal.lecture.domain.CourseApplyRequestDto;

public interface LectureService {

    PageInfo<EgovMap> selectMyLecturePage(EgovMap param);

    PageInfo<EgovMap> selectLecturePage(EgovMap param);

    EgovMap selectLectureDetail(EgovMap param);

    EgovMap selectMyLectureDetail(EgovMap param);
    ResponseEntity<byte[]> selectCertificationReport(EgovMap egovMap);
    
    void selectExistApplyUser(CourseApplyRequestDto dto, Long userOid);

    void applyLecture(CourseApplyRequestDto dto, Long userOid, MultipartFile file) throws Exception;

    void cancelMyLecture(Long crclmAplyOid, Long userOid, String userId);

    List<EgovMap> getAttendanceList(Long crclmOid, Long userOid);
}
