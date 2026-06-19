package egovframework.admin.admin700.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.github.pagehelper.PageInfo;

import egovframework.admin.admin700.domain.Admin702DTO;
import egovframework.admin.admin700.domain.Admin702VO;
import egovframework.admin.admin700.service.Admin702Service;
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
@RequestMapping("/api/admin/admin702/course/statistics")
@PreAuthorize("hasRole('ADMIN')")
public class Admin702Controller {
	private final Admin702Service admin702Service;
	private final EgovMapComponent egovMapComponent;
	
	@GetMapping("/list") 
	@CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<ApiResponse<PageInfo<Admin702VO>>> selectAdmin702List(@LogParam @RequestParam Map<String, Object> params) { 
		EgovMap egovMap = egovMapComponent.convertToEgovMap(params);
		PageInfo<Admin702VO> admin702List = admin702Service.selectAdmin702List(egovMap); 
		return new ResponseEntity<>(ApiResponse.success(admin702List), HttpStatus.OK);
    }
	
	@GetMapping("/user/list")
	@CheckMenuPermission(permission = PermissionType.READ)
	public ResponseEntity<ApiResponse<PageInfo<Admin702DTO>>> selectAdmin702DetailList(@LogParam @RequestParam Map<String, Object> params) {
		EgovMap egovMap = egovMapComponent.convertToEgovMap(params);
		PageInfo<Admin702DTO> admin702DetailList = admin702Service.selectAdmin702DetailList(egovMap); 
		return new ResponseEntity<>(ApiResponse.success(admin702DetailList), HttpStatus.OK);
	}

	
	@PostMapping("/excel/export")
    @CheckMenuPermission(permission = PermissionType.EXCEL)
    public ResponseEntity<byte[]> admin702ExportExcel(@LogParam @RequestBody EgovMap params) throws IOException {
		EgovMap cond = egovMapComponent.convertToEgovMap(params);
        if(cond.get("reason") == null || cond.get("reason").toString().trim().length() < 2) {
            throw new IllegalArgumentException("사유는 2자 이상 입력해주세요.");
        }

		ExcelExportResult result = admin702Service.admin702ExportExcel(cond);
		
		String fileName = result.getFileName();
		String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
		String contentDisposition = "attachment; filename*=UTF-8''" + encodedFileName;
		
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION,
						contentDisposition)
				.contentType(MediaType.APPLICATION_OCTET_STREAM)
				.body(result.getBytes());
    }
}
