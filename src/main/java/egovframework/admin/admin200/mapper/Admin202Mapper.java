package egovframework.admin.admin200.mapper;

import egovframework.admin.admin200.domain.*;
import egovframework.admin.admin200.dto.AttendanceDTO;
import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import java.util.List;

@Mapper
public interface Admin202Mapper {
    public List<Admin202DTO> selectAdmin202List(EgovMap egovMap);
    
    public List<Admin202VO> selectAdmin202UserDetailList(@Param("egovMap") EgovMap egovMap, @Param("secretKey") String secretKey);
    
    public Admin202DTO selectApplyUserDetailData(@Param("egovMap") EgovMap egovMap, @Param("secretKey") String secretKey);

    public List<Admin202DTO> selectAvailableUserList(EgovMap egovMap);
    
    public int selectExistApplyUser(Admin202_3DTO admin202_3DTO);
    
    public int selectCourseApplyOverYn(Admin202_3DTO admin202_3DTO);
    
    public int insertUserCourseRegist(Admin202_3DTO admin202_3DTO);
    
    public Admin202_3DTO selectUserInfoForCourseRegist(@Param("userId") String userId, @Param("secretKey") String secretKey);
    
    public String selectUserAplyStts(Admin202_2DTO admin202_2DTO);
    
    public int updateUserAplyStts(Admin202_2DTO admin202_2DTO);

    Admin202CompletionMngDTO selectCompletionByAply(@Param("crclmOid") Long crclmOid, @Param("crclmAplyOid") Long crclmAplyOid);

    int deleteCompletionByAply(@Param("crclmOid") Long crclmOid, @Param("crclmAplyOid") Long crclmAplyOid);

    public Admin202CompletionDTO selectCompletionInfo(EgovMap egovMap);
    
    public int updateCompletionUser(Admin202_3DTO admin202_3DTO);
    
    public int updateCompletionAll(Admin202_3DTO admin202_3DTO);
    
    public List<Admin202ExcelDTO> selectAdmin202ExcelList(@Param("egovMap") EgovMap egovMap, @Param("secretKey") String secretKey);

    List<String> selectApprovedUserIdsByCrclmOid(@Param("crclmOid") Long crclmOid);

    /**
     * 출석 데이터 저장/삭제
     */
    int insertAttendance(EgovMap param);
    int deleteAttendance(EgovMap param);
    int countAttendanceByCrclmOid(Long crclmOid);

    /**
     * 수료 처리 관련
     */

    List<AttendanceDTO> selectAttendanceMapByCrclmOid(@Param("crclmOid") int crclmOid);

    EgovMap selectCourseInfoForCompletion(@Param("crclmOid") Long crclmOid);

    // 사용자별 출석률 100% 여부 조회
    List<String> selectFullAttendanceUserIds(@Param("crclmOid") Long crclmOid);

    // crclm_cmcrs_mng 수료 처리
    int updateCourseCompletion(EgovMap completionParam);

    // crclm_aply 수료 정보 업데이트
    int updateCourseApplyCompletion(@Param("crclmOid") Long crclmOid, @Param("userId") String userId);

    // crclm_prdoc 이수증 정보 저장
    int insertCourseCertificate(EgovMap param);

    // 해당 년도-카테고리의 최대 cert_no 조회
    Integer selectMaxCertNoByYearAndCategory(@Param("year") int year, @Param("categoryCode") String categoryCode);

    // 수료 취소 - crclm_aply
    int cancelCourseApplyCompletion(@Param("crclmOid") Long crclmOid, @Param("userId") String userId, @Param("mdfcnId") String mdfcnId);

    // 수료 취소 - crclm_prdoc (use_yn = 'N')
    int cancelCourseCertificate(@Param("crclmOid") Long crclmOid, @Param("userId") String userId, @Param("mdfcnId") String mdfcnId);

    // 사용자별 만족도 조사 완료 여부 조회
    List<String> selectSurveyCompletedUserIds(@Param("crclmOid") Long crclmOid, @Param("surveyNo") Long surveyNo);

    // 전체 미이수 처리
    void updateCourseCompletionAllToNotCompleted(@Param("crclmOid") Long crclmOid, @Param("userId") String userId);

    int insertCourseCompletion(Admin202_2DTO admin202_2DTO);

    int updateCourseImcompletion(@Param("crclmOid") Long crclmOid, @Param("userId") String userId, @Param("mdfcnId") String mdfcnId);

    List<EgovMap> selectAdmin201AttendanceExcel(EgovMap cond);

    int deleteCourseCertificate(@Param("crclmOid") Long crclmOid, @Param("userId") String userId);

    String selectCourseProgressCdVal(@Param("crclmOid") Long crclmOid);

    EgovMap selectCapacityAndApprovedCountForUpdate(@Param("crclmOid") Long crclmOid);

    int countWillApprove(@Param("crclmOid") Long crclmOid,
                         @Param("applyNos") List<Long> applyNos);

    int countAlreadyApproved(@Param("crclmOid") Long crclmOid, @Param("applyNos") List<Long> applyNos);

    int countApprovedApplyNos(@Param("crclmOid") Long crclmOid, @Param("applyNos") List<Long> applyNos);

}
