package egovframework.admin.admin200.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageInfo;

import egovframework.admin.admin200.domain.Admin201SaveDTO;
import egovframework.admin.admin200.domain.Admin201UpsertDTO;
import egovframework.admin.admin200.domain.Admin202VO;
import egovframework.admin.admin200.domain.Admin202_3DTO;
import egovframework.admin.admin200.dto.Admin201DTO;
import egovframework.admin.admin200.dto.Admin201EmailDTO;
import egovframework.admin.admin200.dto.AttendanceDTO;
import egovframework.admin.admin200.service.Admin201Service;
import egovframework.admin.admin200.service.Admin202Service;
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
@RequestMapping("/api/admin/admin201/course")
@PreAuthorize("hasRole('ADMIN')")
public class Admin201Controller {
	private final Admin201Service admin201Service;
	private final Admin202Service admin202Service;
	private final EgovMapComponent egovMapComponent;
    private final ObjectMapper objectMapper;
	
	// 나중에 스웨거 추가할 수 도 있음.
	@GetMapping("/list") // 간단한 조회
	@CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<ApiResponse<PageInfo<EgovMap>>> selectAdmin201List(@LogParam @RequestParam Map<String,Object> params) {
        EgovMap p = egovMapComponent.convertToEgovMap(params);
        PageInfo<EgovMap> page = admin201Service.selectAdmin201Page(p);
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    @GetMapping("/detail")
	@CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<ApiResponse<Admin201DTO>> selectAdmin201Detail(
            @LogParam @RequestParam("crclmOid") Long crclmOid) {
        if (crclmOid == null || crclmOid <= 0)
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST, "교육 정보를 찾을 수 없습니다."));

        EgovMap param = new EgovMap();
        param.put("crclmOid", crclmOid);

        Admin201DTO result = admin201Service.selectAdmin201Detail(param);
        if (result == null){
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(HttpStatus.NOT_FOUND, "교육 정보를 찾을 수 없습니다."));
        }
        return ResponseEntity.ok(ApiResponse.success(result));

    }
    
    @GetMapping("/satisfaction-survey/list")
    @CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<ApiResponse<List<EgovMap>>> selectAdmin202SatisfactionSurveyList(@LogParam @RequestParam Map<String,Object> params) {
        EgovMap param = egovMapComponent.convertToEgovMap(params);
        List<EgovMap> result = admin201Service.selectAdmin201SatisfactionSurveyList(param); // 상황에 따라 map 등 다른 형식 사용 가능
        return new ResponseEntity<>(ApiResponse.success(result), HttpStatus.OK);
    }
    
    @PutMapping("/save")
    @CheckMenuPermission(permission = PermissionType.WRITE)
	public ResponseEntity<ApiResponse<Integer>> insertAdmin201Survey(@LogParam @RequestPart("data") @Valid Admin201SaveDTO admin201SaveDTO,
														@RequestPart(value = "file", required = false) MultipartFile file) throws IOException {
        int result = admin201Service.insertAdmin201Survey(admin201SaveDTO, file);
        return new ResponseEntity<>(ApiResponse.success(result), HttpStatus.OK);		
	}
    
    @PostMapping("/upsert")
    @CheckMenuPermission(permission = PermissionType.WRITE)
    public ResponseEntity<ApiResponse<Integer>> upsertAdmin201Survey(@LogParam@RequestPart("data") @Valid Admin201UpsertDTO Admin201UpsertDTO,
														@RequestPart(value = "file", required = false) MultipartFile file) throws IOException {

        int result = admin201Service.upsertAdmin201Survey(Admin201UpsertDTO, file);
        return new ResponseEntity<>(ApiResponse.success(result), HttpStatus.OK);
    }

    @PostMapping("/upsertAdmin201List")
	@CheckMenuPermission(permission = PermissionType.WRITE)
    public ResponseEntity<ApiResponse<Void>> upsertAdmin201List(@LogParam@RequestBody @Valid Admin201DTO dto) {
        @SuppressWarnings("unchecked")
        Map<String, Object> paramMap = objectMapper.convertValue(dto, Map.class);
        EgovMap egovMap = egovMapComponent.convertToEgovMap(paramMap);

        admin201Service.upsertAdmin201(egovMap);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PatchMapping("/delete/{crclmOid}")
	@CheckMenuPermission(permission = PermissionType.DELETE)
    public ResponseEntity<ApiResponse<Integer>> deleteAdmin201(@LogParam@PathVariable("crclmOid") Long crclmOid) {
        log.info("===> deleteAdmin201 called crclmOid=" + crclmOid);
        log.info("[DEL] controller in, crclmOid={}", crclmOid);
        int affected = admin201Service.deleteAdmin201(crclmOid);
        log.info("[DEL] service affected={}", affected);
        if (affected <= 0) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(HttpStatus.NOT_FOUND, "not found"));
        }
        return ResponseEntity.ok(ApiResponse.success(affected));
    }
    


    /**
     * 썸네일 다운로드
     * @param courseThumbNo
     * @return
     */
    @GetMapping("/thumb/{courseThumbNo}/download")
    @CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<Resource> downloadAdmin201Thumbnail(@LogParam @PathVariable("courseThumbNo") Long courseThumbNo) {
        return admin201Service.downloadAdmin201Thumbnail(courseThumbNo);
    }

    /**
     * 이메일 수신자 정보 조회
     * @param crclmOid
     * @return
     */
    @PostMapping("/select-user-info")
    @CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<ApiResponse<List<Admin201EmailDTO>>> selectUserListForAlarm(@LogParam @RequestBody Long crclmOid) {
        List<Admin201EmailDTO> emailList = admin201Service.selectUserListForAlarm(crclmOid);
        return new ResponseEntity<>(ApiResponse.success(emailList), HttpStatus.OK);
    }
    
    /**
     * 출석부 엑셀 업로드 가능 여부 확인
     */
    @GetMapping("/attendance/excel/uploadable/{crclmOid}")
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
    
    /**
     * 출석부 엑셀 업로드
     */
    @PostMapping("/attendance/excel/upload")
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
    
    @PatchMapping("/user/completion-all")
    @CheckMenuPermission(permission = PermissionType.WRITE)
    public ResponseEntity<ApiResponse<Integer>> updateCompletionAll(@LogParam @RequestBody Admin202_3DTO admin202_3DTO) {
		int result = admin202Service.updateCompletionAll(admin202_3DTO); // 상황에 따라 map 등 다른 형식 사용 가능
		return new ResponseEntity<>(ApiResponse.success(result), HttpStatus.OK);
    }	   
    
    @PatchMapping("/user/completion")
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
    
	@GetMapping("/user/list")
	@CheckMenuPermission(permission = PermissionType.READ)
	public ResponseEntity<ApiResponse<PageInfo<Admin202VO>>>selectAdmin202UserDetailList(@LogParam @RequestParam Map<String, Object> params) throws RuntimeException {
		EgovMap egovMap = egovMapComponent.convertToEgovMap(params);
		PageInfo<Admin202VO> applyUserList = admin202Service.selectAdmin202UserDetailList(egovMap); 
		return new ResponseEntity<>(ApiResponse.success(applyUserList), HttpStatus.OK);
	}    
	
    /**
     * 교육생별 출결 정보 조회
     */
    @GetMapping("/attendance/map")
    @CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<List<AttendanceDTO>> getAttendanceMap(
            @LogParam @RequestParam("crclmOid") int crclmOid
    ) {
        return ResponseEntity.ok(admin202Service.getAttendanceMapByCrclmOid(crclmOid));
    }
    
    /**
     * 출석부 엑셀 다운로드
     * */
    @PostMapping("/attendance/excel/export")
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
}
