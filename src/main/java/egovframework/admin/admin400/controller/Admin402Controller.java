package egovframework.admin.admin400.controller;

import com.github.pagehelper.PageInfo;
import egovframework.admin.admin400.domain.Admin402DTO;
import egovframework.admin.admin400.domain.Admin402EmailDTO;
import egovframework.admin.admin400.service.Admin402Service;
import egovframework.common.annotation.CheckMenuPermission;
import egovframework.common.annotation.LogParam;
import egovframework.common.component.EgovMapComponent;
import egovframework.common.dto.ApiResponse;
import egovframework.common.enums.PermissionType;
import egovframework.common.excel.domain.ExcelExportResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.JRException;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Slf4j // log
@RestController // json api
@RequiredArgsConstructor
@RequestMapping("/api/admin/admin402/certificate")
public class Admin402Controller {
	private final Admin402Service admin402Service;
	private final EgovMapComponent egovMapComponent;
	
	@GetMapping("/list")
	@CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<ApiResponse<PageInfo<Admin402DTO>>> selectAdmin402List(@LogParam @RequestParam Map<String, Object> params) {
		EgovMap egovMap = egovMapComponent.convertToEgovMap(params);
		PageInfo<Admin402DTO> admin402List = admin402Service.selectAdmin402List(egovMap);
		return new ResponseEntity<>(ApiResponse.success(admin402List), HttpStatus.OK);
	}

	@PostMapping("/report")
	@CheckMenuPermission(permission = PermissionType.READ)
	public ResponseEntity<byte[]> selectAdmin402Report(@LogParam @RequestBody Map<String, Object> params) throws JRException {
		EgovMap egovMap = egovMapComponent.convertToEgovMap(params);
		egovMap.put("type", "certification");
		return admin402Service.selectAdmin402Report(egovMap);
	}

	@PostMapping("/excel/export")
    @CheckMenuPermission(permission = PermissionType.EXCEL)
	public ResponseEntity<byte[]> admin402ExportExcel(@LogParam @RequestBody EgovMap params) throws IOException {
		EgovMap cond = egovMapComponent.convertToEgovMap(params);
		if(cond.get("reason") == null || cond.get("reason").toString().trim().length() < 2) {
			throw new IllegalArgumentException("사유는 2자 이상 입력해주세요.");
		}


		ExcelExportResult result = admin402Service.admin402ExportExcel(cond);

		String fileName = result.getFileName();
		String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
		String contentDisposition = "attachment; filename*=UTF-8''" + encodedFileName;

		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION,
						contentDisposition)
				.contentType(MediaType.APPLICATION_OCTET_STREAM)
				.body(result.getBytes());
	}

	@PostMapping("/excel-kdca/export")
    @CheckMenuPermission(permission = PermissionType.EXCEL)
	public ResponseEntity<byte[]> admin402ExportKdcaExcel(@LogParam @RequestBody EgovMap params) throws IOException {
		EgovMap cond = egovMapComponent.convertToEgovMap(params);
		if(cond.get("reason") == null || cond.get("reason").toString().trim().length() < 2) {
			throw new IllegalArgumentException("사유는 2자 이상 입력해주세요.");
		}

		ExcelExportResult result = admin402Service.admin402ExportKdcaExcel(cond);

		String fileName = result.getFileName();
		String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
		String contentDisposition = "attachment; filename*=UTF-8''" + encodedFileName;

		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION,
						contentDisposition)
				.contentType(MediaType.APPLICATION_OCTET_STREAM)
				.body(result.getBytes());
	}

	@PostMapping("/attendance-excel/upload")
    @CheckMenuPermission(permission = PermissionType.EXCEL)
	public ResponseEntity<ApiResponse<?>> uploadAttendanceToExcel(@RequestParam MultipartFile file) {
		if (file.isEmpty()) {
			return ResponseEntity.ok(ApiResponse.error(HttpStatus.BAD_REQUEST, "파일을 올려주세요."));
		}		
		return ResponseEntity.ok(null);
	}

    /**
     * 이메일 수신자 정보 조회
     * @param applyNos
     * @return
     */
    @PostMapping("/select-user-info")
    @CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<ApiResponse<List<Admin402EmailDTO>>> selectUserListForAlarm(@LogParam @RequestBody List<Long> applyNos) {
        List<Admin402EmailDTO> emailList = admin402Service.selectUserListForAlarm(applyNos);
        return new ResponseEntity<>(ApiResponse.success(emailList), HttpStatus.OK);
    }
}
