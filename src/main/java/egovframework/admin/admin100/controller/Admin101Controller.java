package egovframework.admin.admin100.controller;

import java.util.List;

import javax.validation.Valid;

import egovframework.admin.admin800.domain.Admin810FilterDTO;
import egovframework.admin.admin800.domain.Admin810VO;
import egovframework.admin.admin800.service.Admin810Service;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.github.pagehelper.PageInfo;

import egovframework.admin.admin100.domain.Admin101ResponseDto;
import egovframework.admin.admin100.domain.Admin101_1ReqeustUserDetailDto;
import egovframework.admin.admin100.domain.Admin101_1ResponseUserDetailDto;
import egovframework.admin.admin100.domain.Admin101_1UpdateUserDetailDto;
import egovframework.admin.admin100.domain.Admin101filterDto;
import egovframework.admin.admin100.service.Admin101Service;
import egovframework.common.annotation.CheckMenuPermission;
import egovframework.common.annotation.LogParam;
import egovframework.common.auth.domain.BaseUser;
import egovframework.common.auth.domain.CheckUserEmailRequestDto;
import egovframework.common.dto.ApiResponse;
import egovframework.common.enums.PermissionType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/admin101")
@PreAuthorize("hasRole('ADMIN')")
public class Admin101Controller {
	private final Admin101Service admin101Service;
    private final Admin810Service admin810Service;
	
	// 유저리스트 필터링 조회
	@PostMapping("/user/list/filter") // 민감정보 있어서 post로
	@CheckMenuPermission(permission = PermissionType.READ)
	public ResponseEntity<ApiResponse<PageInfo<Admin101ResponseDto>>> selectUserWithFilter(@LogParam @Valid @RequestBody Admin101filterDto filter) {
		PageInfo<Admin101ResponseDto> response = admin101Service.selectUserWithFilter(filter);
		return ResponseEntity.ok(ApiResponse.success(response));
	}
	
	// 유저정보 조회
	@PostMapping("/user/detail")
	@CheckMenuPermission(permission = PermissionType.READ)
	public ResponseEntity<ApiResponse<Admin101_1ResponseUserDetailDto>> selectAdmin101_1UserDetail(@LogParam @Valid @RequestBody Admin101_1ReqeustUserDetailDto admin101_1RequestUserDetailDto) {
		Admin101_1ResponseUserDetailDto response = admin101Service.selectAdmin101_1UserDetail(admin101_1RequestUserDetailDto);
		return ResponseEntity.ok(ApiResponse.success(response));
	}
	
	// 이메일 체크
	@PostMapping("/user/checkEmail")
	@CheckMenuPermission(permission = PermissionType.READ)
	@PreAuthorize("authentication.principal.prvcUseYn == 'Y'")
    public ResponseEntity<ApiResponse<Boolean>> checkUserEmail(@LogParam @Valid @RequestBody CheckUserEmailRequestDto checkEmailRequestDto, @AuthenticationPrincipal BaseUser principal) {
		if (principal == null || !"ADMIN".equals(principal.getUserAuthrt())) {
			return new ResponseEntity<>(ApiResponse.error(HttpStatus.UNAUTHORIZED, "관리자만 접근 가능합니다."), HttpStatus.UNAUTHORIZED);
		}
		boolean result = admin101Service.checkUserEmail(checkEmailRequestDto);
		return ResponseEntity.ok(ApiResponse.success(result));
	}
	// 유저정보 업데이트
	@PostMapping(value = "/user/update", consumes = "multipart/form-data")
	@CheckMenuPermission(permission = PermissionType.WRITE)
	@PreAuthorize("authentication.principal.prvcUseYn == 'Y'")
	public ResponseEntity<ApiResponse<Admin101_1ResponseUserDetailDto>> updateAdmin101UserDetail(
		@LogParam @Valid @RequestPart("data") Admin101_1UpdateUserDetailDto admin101_1RequestUserDetailDto,
		@RequestPart(value = "files", required = false) List<MultipartFile> uploadFiles) {
		Admin101_1ResponseUserDetailDto response = admin101Service.updateAdmin101UserDetail(admin101_1RequestUserDetailDto, uploadFiles);
		return ResponseEntity.ok(ApiResponse.success(response));
	}
	
	// // 비밀번호 초기화
	// @PostMapping("/user/init-pswd")
	// @CheckMenuPermission(permission = PermissionType.WRITE)
	// public ResponseEntity<ApiResponse<Boolean>> updateAdmin101UserInitPswd(@Valid @RequestBody Admin101_1InitPwdDto admin101_1InitPwdDto) {
	// 	try {
	// 		Admin101_1ResponseUserDetailDto response = admin101Service.updateAdmin101UserDetail(admin101_1InitPwdDto);
	// 		return ResponseEntity.ok(ApiResponse.success(response));
	// 	} catch(Exception e) {
	// 		log.debug(e.getStackTrace().toString());
	// 		return new ResponseEntity<>(ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR, "수정 오류 발생"), HttpStatus.INTERNAL_SERVER_ERROR);
	// 	}
	// }

    /**
     * 기관 목록 조회
     *
     * @param filter       Admin810FilterDTO
     * @return ResponseEntity<ApiResponse<PageInfo<Admin810VO>>>
     */
    @GetMapping("/org/list")
    @CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<ApiResponse<PageInfo<Admin810VO>>> selectAdmin810List(@LogParam @Valid @ModelAttribute Admin810FilterDTO filter) {
        PageInfo<Admin810VO> response = admin810Service.selectAdmin810List(filter);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
