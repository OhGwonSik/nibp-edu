package egovframework.admin.admin600.service;

import java.io.IOException;

import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.stereotype.Service;

import com.github.pagehelper.PageInfo;

import egovframework.admin.admin600.domain.Admin618DTO;
import egovframework.admin.admin600.domain.Admin618DeleteDTO;
import egovframework.admin.admin600.domain.Admin618FilterDTO;
import egovframework.admin.admin600.domain.Admin618VO;
import egovframework.common.excel.domain.ExcelExportResult;

/**
 * @ClassName : Admin618Service.java
 * @Description : 비디오 관리 서비스 인터페이스
 *
 * @author : balee
 * @since  : 2025. 11. 27
 * @version : 1.0
 */
@Service
public interface Admin618Service {

    /**
     * 비디오 목록 조회
     * @param filter 검색 및 페이징 조건
     * @return PageInfo<Admin618VO> 페이징된 비디오 목록
     * @throws RuntimeException 목록 조회 중 오류 발생 시
     */
    PageInfo<Admin618VO> selectAdmin618List(Admin618FilterDTO filter);

    /**
     * 비디오 단건 조회
     * @param vdoOid 검색 조건 (비디오번호)
     * @throws RuntimeException 조회 중 오류 발생 시
     */
    Admin618VO selectAdmin618(Long vdoOid);

    /**
     * 비디오 등록
     *
     * @param admin618DTO 비디오 정보
     * @throws RuntimeException 비디오 등록 중 오류 발생 시
     */
    void insertAdmin618(Admin618DTO admin618DTO);

    /**
     * 비디오 수정
     *
     * @param admin618DTO 비디오 정보
     * @throws RuntimeException 비디오 수정 중 오류 발생 시
     */
    void updateAdmin618(Admin618DTO admin618DTO);

    /**
     * 비디오 삭제
     *
     * @param admin618DeleteDTO 비디오 정보
     * @throws RuntimeException 비디오 삭제 중 오류 발생 시
     */
    void deleteAdmin618(Admin618DeleteDTO admin618DeleteDTO);

    /**
     * 비디오 엑셀 다운로드
     *
     * @param cond 비디오 정보
     */
    ExcelExportResult admin618ExportExcel(EgovMap cond) throws IOException;
}