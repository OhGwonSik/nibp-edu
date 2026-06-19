package egovframework.admin.admin900.controller;

import com.github.pagehelper.PageInfo;
import egovframework.admin.admin900.domain.*;
import egovframework.admin.admin900.service.Admin901Service;
import egovframework.common.annotation.CheckMenuPermission;
import egovframework.common.annotation.LogParam;
import egovframework.common.auth.domain.BaseUser;
import egovframework.common.component.EgovMapComponent;
import egovframework.common.dto.ApiResponse;
import egovframework.common.enums.PermissionType;
import egovframework.common.excel.domain.ExcelExportResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * @ClassName : Admin901Controller.java
 * @Description : 이메일 템플릿 관리 controller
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
@RequestMapping("/api/admin/admin901")
@PreAuthorize("hasRole('ADMIN')")
public class Admin901Controller {
    private final Admin901Service admin901Service;
    private final EgovMapComponent egovMapComponent;

    /**
     * 이메일 템플릿 목록 조회
     *
     * @param filter Admin901FilterDTO
     * @return ResponseEntity<ApiResponse<PageInfo<Admin901VO>>>
     */
    @PostMapping("/list/filter")
    @CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<ApiResponse<PageInfo<Admin901VO>>> selectAdmin901List(@LogParam @Valid @RequestBody Admin901FilterDTO filter) {
        PageInfo<Admin901VO> response = admin901Service.selectAdmin901List(filter);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * 이메일 템플릿 단건 조회
     *
     * @param emlTmpltOid       이메일 템플릿번호
     * @return ResponseEntity<ApiResponse<admin901List>>
     */
    @GetMapping("/select")
    @CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<ApiResponse<Admin901VO>> selectAdmin901(@LogParam @RequestParam("emlTmpltOid") Long emlTmpltOid) {
        Admin901VO admin901 = admin901Service.selectAdmin901(emlTmpltOid);

        if (admin901 == null) {
            return new ResponseEntity<>(ApiResponse.error(HttpStatus.NOT_FOUND, "이메일 템플릿 정보를 찾을 수 없습니다."), HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(ApiResponse.success(admin901), HttpStatus.OK);
    }

    /**
     * 이메일 템플릿 저장
     *
     * @param admin901dto       Admin901DTO
     * @return ResponseEntity<ApiResponse<Void>>
     */
    @PostMapping("/upsert")
    @CheckMenuPermission(permission = PermissionType.WRITE)
    public ResponseEntity<ApiResponse<T>> insertAdmin901(@LogParam @RequestPart("data") @Valid Admin901DTO admin901dto,
                                                         @RequestPart(value = "files", required = false) List<MultipartFile> files,
                                                         @AuthenticationPrincipal BaseUser user ) throws IOException {
        // 사용자 ID를 등록자,수정자 ID로 설정
        if (user != null) {
            admin901dto.setRegId(user.getUserId());
            admin901dto.setMdfcnId(user.getUserId());
        }
        admin901Service.upsertAdmin901(admin901dto, files);
        return new ResponseEntity<>(ApiResponse.success(), HttpStatus.OK);
    }

    /**
     * 이메일 템플릿 삭제
     *
     * @param admin901DeleteDTO    Admin901DeleteDTO
     * @return ResponseEntity<ApiResponse<Void>>
     */
    @PatchMapping("/delete")
    @CheckMenuPermission(permission = PermissionType.DELETE)
    public ResponseEntity<ApiResponse<T>> deleteAdmin901(@LogParam @RequestBody Admin901DeleteDTO admin901DeleteDTO,
                                                         @AuthenticationPrincipal BaseUser user) {
        // 사용자 ID를 수정자 ID로 설정
        if (user != null) {
            admin901DeleteDTO.setMdfcnId(user.getUserId());
        }
        admin901Service.deleteAdmin901(admin901DeleteDTO);
        return new ResponseEntity<>(ApiResponse.success(), HttpStatus.OK);
    }

    /**
     * 이메일 템플릿 엑셀 다운로드
     *
     * @param params EgovMap
     * @return ResponseEntity<byte[]>
     */
    @PostMapping("/list/excel/export")
    @CheckMenuPermission(permission = PermissionType.EXCEL)
    public ResponseEntity<byte[]> admin901ExportExcel(@LogParam @RequestBody EgovMap params) throws IOException {
        EgovMap cond = egovMapComponent.convertToEgovMap(params);
        if(cond.get("reason") == null || cond.get("reason").toString().trim().length() < 2) {
            throw new IllegalArgumentException("사유는 2자 이상 입력해주세요.");
        }
        ExcelExportResult result = admin901Service.admin901ExportExcel(cond);

        String fileName = result.getFileName();
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        String contentDisposition = "attachment; filename*=UTF-8''" + encodedFileName;

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(result.getBytes());
    }

    /**
     * 이메일 비동기로 발송
     *
     * @param admin901EmailDTO       이메일 발송 정보
     * @return ResponseEntity<ApiResponse<>>
     */
    @PreAuthorize("authentication.principal.prvcUseYn == 'Y'")
    @PostMapping("/send-email")
    public ResponseEntity<ApiResponse<T>> sendEmail(@LogParam @RequestBody Admin901EmailDTO admin901EmailDTO) {
        admin901Service.sendEmail(admin901EmailDTO);
        return new ResponseEntity<>(ApiResponse.success(), HttpStatus.OK);
    }
}
