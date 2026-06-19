package egovframework.portal.lecture.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import egovframework.portal.lecture.domain.CertificationReportDTO;
import egovframework.portal.lecture.domain.CourseApplyRequestDto;
import egovframework.portal.lecture.domain.LectureDto;
import egovframework.portal.lecture.domain.UserCertificateDto;


@Mapper
public interface LectureMapper {

    List<EgovMap> selectLectureList(EgovMap param);

    List<EgovMap> selectMyLectureList(EgovMap param);

    int selectLectureListCount(EgovMap param);

    EgovMap selectLectureDetail(EgovMap param);

    EgovMap selectMyLectureDetail(EgovMap param);

    List<CertificationReportDTO> selectCertificationReport(EgovMap param);
    
    int insertUserCourseCompletion(EgovMap param);

    int selectExistApplyUser(
            @Param("crclmOid") Long crclmOid,
            @Param("userOid") Long userOid
    );

    void insertCourseApply(EgovMap param);
    
    LectureDto selectCourSercptApprovalYn(CourseApplyRequestDto dto);

    int selectCourseApplyOverYn(CourseApplyRequestDto dto);

    void cancelMyLecture(@Param("crclmAplyOid") Long crclmAplyOid, @Param("userId") String userId);
    
    void cancelDeleteMyLecture(@Param("crclmAplyOid") Long crclmAplyOid);
    
    void deleteMyLectureCrclmCmcrsMng(@Param("crclmAplyOid") Long crclmAplyOid);

    EgovMap selectCanceledApply(@Param("crclmOid") Long crclmOid, @Param("userOid") Long userOid);

    void updateCourseApplyReapply(EgovMap param);

    EgovMap selectLectureApplyByNo(@Param("crclmAplyOid") Long crclmAplyOid);
    
    UserCertificateDto selectUserCourseApplyCertificate(@Param("crclmAplyOid") Long crclmAplyOid, @Param("userOid") Long userOid);
    
    void deleteCertificateFiles(EgovMap param);

    List<EgovMap> selectAttendanceList(@Param("crclmOid") Long crclmOid, @Param("userOid") Long userOid);
}
