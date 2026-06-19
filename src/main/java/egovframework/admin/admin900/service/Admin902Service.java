package egovframework.admin.admin900.service;

import com.github.pagehelper.PageInfo;
import egovframework.admin.admin900.domain.Admin902FilterDTO;
import egovframework.admin.admin900.domain.Admin902VO;
import egovframework.common.excel.domain.ExcelExportResult;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import java.io.IOException;

/**
 * @ClassName : Admin902Service.java
 * @Description : 이메일 발송이력 관리 서비스 인터페이스
 *
 * @author : balee
 * @since  : 2026. 01. 05
 * @version : 1.0
 */
public interface Admin902Service {
    /**
     * 이메일 발송이력 목록 조회
     * @param filter 검색 및 페이징 조건
     * @return PageInfo<Admin902VO> 페이징된 이메일 발송이력 목록
     * @throws RuntimeException 목록 조회 중 오류 발생 시
     */
    PageInfo<Admin902VO> selectAdmin902List(Admin902FilterDTO filter);

    /**
     * 이메일 발송이력 단건 조회
     * @param emllSndngHstryOid 검색 조건 (이메일 발송이력번호)
     * @throws RuntimeException 조회 중 오류 발생 시
     */
    Admin902VO selectAdmin902(Long emllSndngHstryOid);

    /**
     * 이메일 발송이력 엑셀 다운로드
     *
     * @param cond 이메일 발송이력 정보
     */
    ExcelExportResult admin902ExportExcel(EgovMap cond) throws IOException;
}
