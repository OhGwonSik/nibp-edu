package egovframework.admin.admin200.mapper;

import egovframework.admin.admin200.domain.*;
import egovframework.admin.admin200.dto.Admin201DTO;
import egovframework.admin.admin200.dto.Admin201EmailDTO;
import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import java.util.List;
import java.util.Map;

@Mapper
public interface Admin201Mapper {
    /**
     * 부모 crclm
     */
    public List<EgovMap> selectAdmin201List(EgovMap egovMap);
    public int insertAdmin201(Admin201SaveDTO admin201SaveDTO);
    public int updateAdmin201(Admin201UpsertDTO admin201UpsertDTO);
    public Admin201DTO selectAdmin201Detail(EgovMap egovMap);
    public int deleteAdmin201(Admin201DTO admin201DTO);

    int updateAdmin201SurveyDt(Admin201UpsertDTO admin201UpsertDTO);
    /**
     * 만족도 조사 설문 리스트
     */
    public List<EgovMap> selectAdmin201SatisfactionSurveyList(EgovMap egovMap);

    /**
     * 자식 테이블 전체삭제(옵션용)
     */
    public int deleteProgramsByCrclmOid(Long crclmOid);
    public int deleteMaterialsByCrclmOid(Long crclmOid);
    public int deleteRefDataByCrclmOid(Long crclmOid);

    /**
     * 자식 테이블 - 프로그램
     */
    public List<CourseProgramDTO> selectProgramListByCrclmOid(Long crclmOid);
    public int insertProgram(CourseProgramDTO courseProgramDTO);
    public int updateProgram(CourseProgramDTO courseProgramDTO);
    public int deleteProgramsByIds(@Param("ids") List<Long> ids);
    
    /**
     * 자식 테이블 - 추천강의
     */    
    public List<CourseRecommendDTO> selectRecommendByCrclmOid(Long crclmOid);
    public int insertCourseRecommend(CourseRecommendDTO courseRecommendDTO);
    public int deleteCourseRecommendByIds(@Param("trgtCrclmOid") Long trgtCrclmOid, @Param("recommendCourseNos") List<Long> recommendCourseNos);
    public int deleteCourseRecommendById(@Param("trgtCrclmOid") Long trgtCrclmOid);

    /**
     * 자식 테이블 - 관련자료
     */
    public List<EgovMap> selectRefDataListByCrclmOid(Long crclmOid);
    public int insertRefData(Map<String, Object> p);
    public int updateRefData(Map<String, Object> p);
    public int deleteRefDatasByIds(@Param("ids") List<Long> ids);

    /**
     * 자식 테이블 - 교육교재
     */
    public List<EgovMap> selectMaterialListByCrclmOid(Long crclmOid);
    public int insertMaterial(Map<String, Object> p);
    public int updateMaterial(Map<String, Object> p);
    public int deleteMaterialsByIds(@Param("ids") List<Long> ids);

    /**
     * 자식 테이블 - 썸네일
     */
    public int insertAdmin201Thumb(Admin201ThumbVO admin201ThumbVO);
    public int updateAdmin201Thumb(Admin201ThumbVO admin201ThumbVO);
    public int deleteAdmin201Thumb(@Param("crclmOid") Long crclmOid);
    public Admin201ThumbVO selectAdmin201ThumbByCourseThumbNo(@Param("courseThumbNo") Long courseThumbNo);

    /**
     * 메일 발송
     */
    public List<Admin201EmailDTO> selectUserListForAlarm(@Param("crclmOid") Long crclmOid, @Param("aesKey") String aesKey);
}