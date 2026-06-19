package egovframework.admin.admin900.controller;

import com.github.pagehelper.PageInfo;
import egovframework.admin.admin900.domain.Admin902FilterDTO;
import egovframework.admin.admin900.domain.Admin902VO;
import egovframework.admin.admin900.service.Admin902Service;
import egovframework.common.annotation.CheckMenuPermission;
import egovframework.common.annotation.LogParam;
import egovframework.common.component.EgovMapComponent;
import egovframework.common.dto.ApiResponse;
import egovframework.common.enums.PermissionType;
import egovframework.common.excel.domain.ExcelExportResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * @ClassName : Admin902Controller.java
 * @Description : 이메일 발송이력 관리 controller
 *
 * @author : balee
 * @since : 2026. 01. 05
 * @version : 1.0
 *
 * << 개정이력(Modification Information) >>
 *
 *      수정일         수정자              수정내용
 *  -------------  ------------   ---------------------
 *   2026. 01. 05     balee             최초 생성
 *
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/admin902")
@PreAuthorize("hasRole('ADMIN')")

public class Admin902Controller {
    private final Admin902Service admin902Service;
    private final EgovMapComponent egovMapComponent;

    /**
     * 이메일 발송이력 목록 조회
     *
     * @param filter Admin902FilterDTO
     * @return ResponseEntity<ApiResponse<PageInfo<Admin902VO>>>
     */
    @PostMapping("/list/filter")
    @CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<ApiResponse<PageInfo<Admin902VO>>> selectAdmin902List(@LogParam @Valid @RequestBody Admin902FilterDTO filter) {
        PageInfo<Admin902VO> response = admin902Service.selectAdmin902List(filter);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * 이메일 발송이력 단건 조회
     *
     * @param emllSndngHstryOid       이메일 발송이력번호
     * @return ResponseEntity<ApiResponse<admin902List>>
     */
    @GetMapping("/select")
    @CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<ApiResponse<Admin902VO>> selectAdmin902(@LogParam @RequestParam("emllSndngHstryOid") Long emllSndngHstryOid) {
        Admin902VO admin902 = admin902Service.selectAdmin902(emllSndngHstryOid);

        if (admin902 == null) {
            return new ResponseEntity<>(ApiResponse.error(HttpStatus.NOT_FOUND, "이메일 발송이력 정보를 찾을 수 없습니다."), HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(ApiResponse.success(admin902), HttpStatus.OK);
    }

    /**
     * 이메일 발송이력 엑셀 다운로드
     *
     * @param params EgovMap
     * @return ResponseEntity<byte[]>
     */
    @PostMapping("/list/excel/export")
    @CheckMenuPermission(permission = PermissionType.EXCEL)
    public ResponseEntity<byte[]> admin902ExportExcel(@LogParam @RequestBody EgovMap params) throws IOException {
        EgovMap cond = egovMapComponent.convertToEgovMap(params);
        if(cond.get("reason") == null || cond.get("reason").toString().trim().length() < 2) {
            throw new IllegalArgumentException("사유는 2자 이상 입력해주세요.");
        }
        ExcelExportResult result = admin902Service.admin902ExportExcel(cond);

        String fileName = result.getFileName();
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        String contentDisposition = "attachment; filename*=UTF-8''" + encodedFileName;

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(result.getBytes());
    }
}
