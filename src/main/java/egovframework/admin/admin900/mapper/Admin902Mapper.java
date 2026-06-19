package egovframework.admin.admin900.mapper;

import egovframework.admin.admin900.domain.Admin902ExcelDTO;
import egovframework.admin.admin900.domain.Admin902FilterDTO;
import egovframework.admin.admin900.domain.Admin902VO;
import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import java.util.List;

/**
 * @ClassName : Admin902Mapper.java
 * @Description : 이메일 발송이력 관리 관련 Mapper
 *
 * @author : balee
 * @since  : 2026. 01. 05
 * @version : 1.0
 */
@Mapper
public interface Admin902Mapper {

    /**
     * 이메일 발송이력 목록 조회
     * @param filter 검색 및 페이징 조건
     * @param aesKey AES 암호화 키
     * @return List<Admin902VO> 이메일 발송이력 목록
     */
    List<Admin902VO> selectAdmin902List(@Param("filter") Admin902FilterDTO filter, @Param("aesKey") String aesKey);

    /**
     * 이메일 발송이력 단건 조회
     * @param emllSndngHstryOid 검색조건(이메일 발송이력번호)
     * @param aesKey AES 암호화 키
     * @return Admin902VO 이메일 발송이력
     */
    Admin902VO selectAdmin902(@Param("emllSndngHstryOid") Long emllSndngHstryOid, @Param("aesKey") String aesKey);

    /**
     * 이메일 발송이력 엑셀 다운로드용 목록 조회
     * @param cond 검색 조건
     * @param aesKey AES 암호화 키
     * @return List<Admin902ExcelDTO> 이메일 발송이력 목록
     */
    List<Admin902ExcelDTO> selectAdmin902ExcelList(@Param("cond") EgovMap cond, @Param("aesKey") String aesKey);
}
