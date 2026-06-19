package egovframework.admin.admin900.mapper;

import egovframework.admin.admin900.domain.*;

import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import java.util.List;

/**
 * @ClassName : Admin901Mapper.java
 * @Description : 이메일 템플릿 관리 관련 Mapper
 *
 * @author : balee
 * @since  : 2026. 01. 05
 * @version : 1.0
 */
@Mapper
public interface Admin901Mapper {
    
    /**
     * 이메일 템플릿 목록 조회
     * @param filter 검색 및 페이징 조건
     * @return List<Admin901VO> 이메일 템플릿 목록
     */
    List<Admin901VO> selectAdmin901List(Admin901FilterDTO filter);

    /**
     * 이메일 템플릿 단건 조회
     * @param emlTmpltOid 검색조건(이메일 템플릿번호)
     * @return Admin901VO 이메일 템플릿
     */
    Admin901VO selectAdmin901(Long emlTmpltOid);

    /**
     * 이메일 템플릿 등록
     * @param admin901DTO 이메일 템플릿 정보
     */
    int insertAdmin901(Admin901DTO admin901DTO);

    /**
     * 이메일 템플릿 수정
     * @param admin901DTO 이메일 템플릿 정보
     */
    int updateAdmin901(Admin901DTO admin901DTO);

    /**
     * 이메일 템플릿 삭제
     * @param admin901DeleteDTO 이메일 템플릿 정보
     */
    int deleteAdmin901(Admin901DeleteDTO admin901DeleteDTO);

    /**
     * 이메일 템플릿 엑셀 다운로드용 목록 조회
     * @param cond 검색 조건
     * @return List<Admin901ExcelDTO> 이메일 템플릿 목록
     */
    List<Admin901ExcelDTO> selectAdmin901ExcelList(EgovMap cond);

    /**
     * 메일 수신 거부 이메일 목록 조회
     * user에 존재하면서 send_email_yn = 'N'인 이메일 목록 반환
     * @param emails 이메일 목록
     * @param aesKey AES 암호화 키
     * @return List<String> 수신 거부 이메일 목록
     */
    List<String> selectExcludedEmails(@Param("emails") List<String> emails, @Param("aesKey") String aesKey);
}
