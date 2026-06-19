package egovframework.admin.admin900.service;

import com.github.pagehelper.PageInfo;
import egovframework.admin.admin900.domain.*;
import egovframework.common.excel.domain.ExcelExportResult;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * @ClassName : Admin901Service.java
 * @Description : 이메일 템플릿 관리 서비스 인터페이스
 *
 * @author : balee
 * @since  : 2026. 01. 05
 * @version : 1.0
 */
@Service
public interface Admin901Service {

    /**
     * 이메일 템플릿 목록 조회
     * @param filter 검색 및 페이징 조건
     * @return PageInfo<Admin901VO> 페이징된 이메일 템플릿 목록
     * @throws RuntimeException 목록 조회 중 오류 발생 시
     */
    PageInfo<Admin901VO> selectAdmin901List(Admin901FilterDTO filter);

    /**
     * 이메일 템플릿 단건 조회
     * @param emlTmpltOid 검색 조건 (이메일 템플릿번호)
     * @throws RuntimeException 조회 중 오류 발생 시
     */
    Admin901VO selectAdmin901(Long emlTmpltOid);

    /**
     * 이메일 템플릿 저장
     *
     * @param admin901DTO 이메일 템플릿 정보
     * @throws RuntimeException 이메일 템플릿 등록 중 오류 발생 시
     */
    void upsertAdmin901(Admin901DTO admin901DTO, List<MultipartFile> files) throws IOException;

    /**
     * 이메일 템플릿 삭제
     *
     * @param admin901DeleteDTO 이메일 템플릿 정보
     * @throws RuntimeException 이메일 템플릿 삭제 중 오류 발생 시
     */
    void deleteAdmin901(Admin901DeleteDTO admin901DeleteDTO);

    /**
     * 이메일 템플릿 엑셀 다운로드
     *
     * @param cond 이메일 템플릿 정보
     */
    ExcelExportResult admin901ExportExcel(EgovMap cond) throws IOException;

    /**
     * 이메일 발송
     *
     * @param admin901EmailDTO 이메일 발송 정보
     */
    void sendEmail(Admin901EmailDTO admin901EmailDTO);
}
