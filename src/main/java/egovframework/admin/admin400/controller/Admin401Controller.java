package egovframework.admin.admin400.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.github.pagehelper.PageInfo;

import egovframework.admin.admin400.domain.Admin401DTO;
import egovframework.admin.admin400.domain.Admin401DetailDTO;
import egovframework.admin.admin400.service.Admin401Service;
import egovframework.common.annotation.CheckMenuPermission;
import egovframework.common.annotation.LogParam;
import egovframework.common.component.EgovMapComponent;
import egovframework.common.dto.ApiResponse;
import egovframework.common.enums.PermissionType;
import egovframework.common.excel.domain.ExcelExportResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j // log
@RestController // json api
@RequiredArgsConstructor
@RequestMapping("/api/admin/admin401/course")
public class Admin401Controller {
	private final Admin401Service admin401Service;
	private final EgovMapComponent egovMapComponent;

    /** 수강자 목록 (페이징) */
    @GetMapping("/list")
    @CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<ApiResponse<PageInfo<Admin401DTO>>> selectAdmin401List(
            @LogParam @RequestParam Map<String, Object> params
    ) {
        EgovMap cond = egovMapComponent.convertToEgovMap(params);

        // page, size 파싱 (pageNum/pageSize 넘어와도 대응)
        int page = parseInt(params.getOrDefault("page", params.getOrDefault("pageNum", 1)));
        int size = parseInt(params.getOrDefault("size", params.getOrDefault("pageSize", 10)));

        PageInfo<Admin401DTO> pageInfo = admin401Service.selectAdmin401List(cond, page, size);
        return ResponseEntity.ok(ApiResponse.success(pageInfo));
    }

    /** 상세 상단 프로필 (단건) */
    @GetMapping("/profile")
    @CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<ApiResponse<Admin401DTO>> selectAdmin401Profile(
            @LogParam @RequestParam("userOid") Long userOid
    ) {
        Admin401DTO profile = admin401Service.selectAdmin401Profile(userOid);
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    /** 상세 하단 이력 (페이징) */
    @GetMapping("/detail")
    @CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<ApiResponse<PageInfo<Admin401DetailDTO>>> selectAdmin401DetailList(
            @LogParam @RequestParam Map<String, Object> params
    ) {
        EgovMap cond = egovMapComponent.convertToEgovMap(params);

        // 필수: userOid
        if (cond.get("userOid") == null) {
            return new ResponseEntity<>(
                    ApiResponse.error(HttpStatus.BAD_REQUEST, "userOid is required"),
                    HttpStatus.BAD_REQUEST
            );
        }

        int page = parseInt(params.getOrDefault("page", params.getOrDefault("pageNum", 1)));
        int size = parseInt(params.getOrDefault("size", params.getOrDefault("pageSize", 10)));

        PageInfo<Admin401DetailDTO> pageInfo = admin401Service.selectAdmin401DetailList(cond, page, size);
        return ResponseEntity.ok(ApiResponse.success(pageInfo));
    }
    
    /**
     * admin401 엑셀 다운로드 
     * 조회 리스트는 List<EgovMap>, List<DTO> 형식으로 해야함. (화면 조회하는 리스트형식)
     * */
    @PostMapping("/excel/export")
    @CheckMenuPermission(permission = PermissionType.EXCEL)
    public ResponseEntity<byte[]> admin401ExportExcel(@LogParam @RequestBody EgovMap params) throws IOException {
        EgovMap cond = egovMapComponent.convertToEgovMap(params);
        if(cond.get("reason") == null || cond.get("reason").toString().trim().length() < 2) {
            throw new IllegalArgumentException("사유는 2자 이상 입력해주세요.");
        }

        ExcelExportResult result = admin401Service.admin401ExportExcel(cond);
        
        String fileName = result.getFileName();
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        String contentDisposition = "attachment; filename*=UTF-8''" + encodedFileName;
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        contentDisposition)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(result.getBytes());
    }

    private int parseInt(Object v) {
        try { return Integer.parseInt(String.valueOf(v)); } catch (Exception e) { return 1; }
    }
}
