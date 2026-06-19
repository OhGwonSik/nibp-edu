package egovframework.admin.admin200.controller;

import com.github.pagehelper.PageInfo;
import egovframework.admin.admin200.domain.Admin202DTO;
import egovframework.admin.admin200.domain.Admin202VO;
import egovframework.admin.admin200.domain.Admin202_2DTO;
import egovframework.admin.admin200.domain.Admin202_3DTO;
import egovframework.admin.admin200.dto.AttendanceDTO;
import egovframework.admin.admin200.service.Admin202Service;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Slf4j // log
@RestController // json api
@RequiredArgsConstructor
@RequestMapping("/api/admin/admin202")
public class Admin202Controller {
	private final Admin202Service admin202Service;
	private final EgovMapComponent egovMapComponent;
	
	// 나중에 스웨거 추가할 수 도 있음.
	@GetMapping("/course/list")
	@CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<ApiResponse<PageInfo<Admin202DTO>>> selectAdmin202List(@LogParam @RequestParam Map<String, Object> params) throws RuntimeException { 
		EgovMap egovMap = egovMapComponent.convertToEgovMap(params);
		PageInfo<Admin202DTO> admin202List = admin202Service.selectAdmin202List(egovMap); 
		return new ResponseEntity<>(ApiResponse.success(admin202List), HttpStatus.OK);
    }
	
	@GetMapping("/course/detail")
	@CheckMenuPermission(permission = PermissionType.READ)
	public ResponseEntity<ApiResponse<Admin202DTO>> selectAdmin202Detail(@LogParam @RequestParam Map<String, Object> params) throws RuntimeException {
		EgovMap egovMap = egovMapComponent.convertToEgovMap(params);
		Admin202DTO courseDetail = admin202Service.selectAdmin202Detail(egovMap); 
		return new ResponseEntity<>(ApiResponse.success(courseDetail), HttpStatus.OK);
	}
	
	@GetMapping("/course/user/list")
	@CheckMenuPermission(permission = PermissionType.READ)
	public ResponseEntity<ApiResponse<PageInfo<Admin202VO>>>selectAdmin202UserDetailList(@LogParam @RequestParam Map<String, Object> params) throws RuntimeException {
		EgovMap egovMap = egovMapComponent.convertToEgovMap(params);
		PageInfo<Admin202VO> applyUserList = admin202Service.selectAdmin202UserDetailList(egovMap); 
		return new ResponseEntity<>(ApiResponse.success(applyUserList), HttpStatus.OK);
	}
	
	@GetMapping("/course/user/detail")
	@CheckMenuPermission(permission = PermissionType.READ)
	public ResponseEntity<ApiResponse<Admin202DTO>>selectApplyUserDetailData(@LogParam@RequestParam Map<String, Object> params) throws RuntimeException {
		EgovMap egovMap = egovMapComponent.convertToEgovMap(params);
		Admin202DTO applyUserDetailList = admin202Service.selectApplyUserDetailData(egovMap);
		return new ResponseEntity<>(ApiResponse.success(applyUserDetailList), HttpStatus.OK);
	}
	
	@GetMapping("/course/user/available")
	@CheckMenuPermission(permission = PermissionType.READ)
	public ResponseEntity<ApiResponse<PageInfo<Admin202DTO>>> selectAvailableUserList(@LogParam @RequestParam Map<String, Object> params) {
	        EgovMap egovMap = egovMapComponent.convertToEgovMap(params);
	        PageInfo<Admin202DTO> availableUserListt = admin202Service.selectAvailableUserList(egovMap); // 상황에 따라 map 등 다른 형식 사용 가능
	        return new ResponseEntity<>(ApiResponse.success(availableUserListt), HttpStatus.OK);
	}	
	
	@PatchMapping("/course/user/apply-status")
	@CheckMenuPermission(permission = PermissionType.WRITE)
	public ResponseEntity<ApiResponse<Integer>>updateUserAplyStts(@LogParam @RequestBody @Valid List<Admin202_2DTO> admin202_2DTO){
		int result = admin202Service.updateUserAplyStts(admin202_2DTO); // 상황에 따라 map 등 다른 형식 사용 가능
		return new ResponseEntity<>(ApiResponse.success(result), HttpStatus.OK);
	}

// 1차 범위에서 현장등록 미사용
//	@PutMapping("/course/user/register")
//	@CheckMenuPermission(permission = PermissionType.WRITE)
//	public ResponseEntity<ApiResponse<Integer>>insertUserCourseRegist(@RequestBody @Valid List<Admin202_3DTO> admin202_3DTO) throws RuntimeException{
//		try {
//	        int result = admin202Service.insertUserCourseRegist(admin202_3DTO); // 상황에 따라 map 등 다른 형식 사용 가능
//	        return new ResponseEntity<>(ApiResponse.success(result), HttpStatus.OK);
//
//		} catch(BusinessException e) {
//	        return new ResponseEntity<>(ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR, e.getDetails()), HttpStatus.INTERNAL_SERVER_ERROR);
//		}
//	};


    @PatchMapping("/course/user/completion")
    @CheckMenuPermission(permission = PermissionType.WRITE)
    public ResponseEntity<ApiResponse<Integer>> updateCompletionUser(@LogParam @RequestBody @Valid Admin202_3DTO admin202_3DTO) {
        int result;
        if ("N".equals(admin202_3DTO.getFnshYn())) {
            result = admin202Service.cancelCompletion(admin202_3DTO); // 수료취소처리
        } else {
            result = admin202Service.updateCompletionUser(admin202_3DTO); // 수료처리
        }
		return new ResponseEntity<>(ApiResponse.success(result), HttpStatus.OK);
    }

    @PatchMapping("/course/user/completion-all")
    @CheckMenuPermission(permission = PermissionType.WRITE)
    public ResponseEntity<ApiResponse<Integer>> updateCompletionAll(@LogParam @RequestBody Admin202_3DTO admin202_3DTO) {
		int result = admin202Service.updateCompletionAll(admin202_3DTO); // 상황에 따라 map 등 다른 형식 사용 가능
		return new ResponseEntity<>(ApiResponse.success(result), HttpStatus.OK);
    }	
	
	@PostMapping("/course/excel/export")
    @CheckMenuPermission(permission = PermissionType.EXCEL)
	public ResponseEntity<byte[]> admin202ExportExcel(@LogParam @RequestBody EgovMap params) throws IOException {
		EgovMap cond = egovMapComponent.convertToEgovMap(params);

		ExcelExportResult result = admin202Service.admin202ExportExcel(cond);

		String strgFileNm = result.getFileName();
		String encodedStrgFileNm = URLEncoder.encode(strgFileNm, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
		String contentDisposition = "attachment; filename*=UTF-8''" + encodedStrgFileNm;

		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION,
						contentDisposition)
				.contentType(MediaType.APPLICATION_OCTET_STREAM)
				.body(result.getBytes());
	}

    /**
     * 출석부 엑셀 다운로드
     * */
    @PostMapping("/course/attendance/excel/export")
    @CheckMenuPermission(permission = PermissionType.EXCEL)
    public ResponseEntity<byte[]> admin201ExportExcel(@LogParam @RequestBody EgovMap params) throws IOException {

        EgovMap cond = egovMapComponent.convertToEgovMap(params);
        if(cond.get("reason") == null || cond.get("reason").toString().trim().length() < 2) {
            throw new IllegalArgumentException("사유는 2자 이상 입력해주세요.");
        }

        ExcelExportResult result = admin202Service.admin201ExportExcel(cond);

        String strgFileNm = result.getFileName();
        String encodedStrgFileNm = URLEncoder.encode(strgFileNm, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        String contentDisposition = "attachment; filename*=UTF-8''" + encodedStrgFileNm;

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        contentDisposition)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(result.getBytes());

    }

    /**
     * 출석부 엑셀 업로드
     */
    @PostMapping("/course/attendance/excel/upload")
    @CheckMenuPermission(permission = PermissionType.WRITE)
    public ResponseEntity<ApiResponse<Void>> admin201ImportExcel(
            @RequestParam("file") MultipartFile file,
            @LogParam @RequestParam("crclmOid") Long crclmOid) {
        try {
            admin202Service.admin201ImportExcel(file, crclmOid);
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (Exception e) {
            log.error("출석부 엑셀 업로드 실패", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage()));
        }
    }

    /**
     * 교육생별 출결 정보 조회
     */
    @GetMapping("/course/attendance/map")
    @CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<List<AttendanceDTO>> getAttendanceMap(
            @LogParam @RequestParam("crclmOid") int crclmOid
    ) {
        return ResponseEntity.ok(admin202Service.getAttendanceMapByCrclmOid(crclmOid));
    }

    /**
     * 출석부 엑셀 업로드 가능 여부 확인
     */
    @GetMapping("/course/attendance/excel/uploadable/{crclmOid}")
    @CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<ApiResponse<Boolean>> checkAttendanceUploadable(@LogParam @PathVariable("crclmOid") Long crclmOid) {
        try {
            boolean uploadable = admin202Service.isAttendanceUploadable(crclmOid);
            return ResponseEntity.ok(ApiResponse.success(uploadable));
        } catch (Exception e) {
            log.error("업로드 가능 여부 확인 실패", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage()));
        }
    }
}
