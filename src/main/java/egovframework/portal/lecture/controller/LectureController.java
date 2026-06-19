package egovframework.portal.lecture.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.github.pagehelper.PageInfo;

import egovframework.common.auth.domain.BaseUser;
import egovframework.common.component.EgovMapComponent;
import egovframework.common.dto.ApiResponse;
import egovframework.common.file.service.FileUploadService;
import egovframework.portal.lecture.domain.CourseApplyRequestDto;
import egovframework.portal.lecture.service.LectureService;
import egovframework.portal.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LectureController {
    private final LectureService lectureService;
    private final EgovMapComponent egovMapComponent;
    private final FileUploadService fileService;
    private final UserService userService;


    /**
     * 전체 수강 목록 조회
     */
    @GetMapping("/common/lecture/list")
    public ResponseEntity<ApiResponse<PageInfo<EgovMap>>> getLectureList(
            @RequestParam Map<String, Object> params,
            Authentication authentication
    ) {
        EgovMap p = egovMapComponent.convertToEgovMap(params);

        PageInfo<EgovMap> page = lectureService.selectLecturePage(p);
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    /**
     * 본인 수강 목록 조회
     */
    @GetMapping("/user/lecture/my-lecture/list")
    public ResponseEntity<ApiResponse<PageInfo<EgovMap>>> getMyLectureList(
            @RequestParam Map<String, Object> params,
            @AuthenticationPrincipal BaseUser user
    ) {
        Long userOid = user.getUserOid();

        EgovMap p = egovMapComponent.convertToEgovMap(params);
        p.put("userOid", userOid);

        PageInfo<EgovMap> page = lectureService.selectMyLecturePage(p);
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    /**
     * 수강 목록 상세 조회
     */
    @GetMapping("/common/lecture/detail")
    //@CheckMenuPermission(permission = egovframework.common.enums.PermissionType.READ)
    public ResponseEntity<ApiResponse<EgovMap>> selectLectureDetail(
            @RequestParam("crclmOid") Long crclmOid) {
        if (crclmOid == null || crclmOid <= 0)
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST, "교육정보를 찾을 수 없습니다."));

        EgovMap param = new EgovMap();
        param.put("crclmOid", crclmOid);

        EgovMap result = lectureService.selectLectureDetail(param);
        if (result == null)
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(HttpStatus.NOT_FOUND, "교육정보를 찾을 수 없습니다."));

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * 본인 수강 목록 상세 조회
     */
    @GetMapping("/user/lecture/my-lecture/detail")
    //@CheckMenuPermission(permission = egovframework.common.enums.PermissionType.READ)
    public ResponseEntity<ApiResponse<EgovMap>> selectMyLectureDetail(
            @RequestParam("crclmOid") Long crclmOid,
            @AuthenticationPrincipal BaseUser user) {
        Long userOid = user.getUserOid();

        if (crclmOid == null || crclmOid <= 0)
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST, "crclmOid is required"));

        EgovMap param = new EgovMap();
        param.put("crclmOid", crclmOid);
        param.put("userOid", userOid);

        EgovMap result = lectureService.selectMyLectureDetail(param);
        if (result == null)
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(HttpStatus.NOT_FOUND, "not found"));

        return ResponseEntity.ok(ApiResponse.success(result));
    }
    
    /**
     * 본인 수료증
     */
    @PostMapping("/user/lecture/report")
    //@CheckMenuPermission(permission = egovframework.common.enums.PermissionType.READ)
    public ResponseEntity<byte[]> selectLectureReport(@RequestBody Map<String, Object> params) {
        EgovMap egovMap = egovMapComponent.convertToEgovMap(params);
        return lectureService.selectCertificationReport(egovMap);
    }

    /**
     * 교육 신청
     */
    @PostMapping(value = "/user/lecture/apply", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public ResponseEntity<ApiResponse<Void>> applyLecture(
    		@RequestPart("dto") @Valid CourseApplyRequestDto dto,
            @RequestPart(value = "certificateFile", required = false) MultipartFile file,
            @AuthenticationPrincipal BaseUser user
    ) throws Exception {
        Long userOid = user.getUserOid();

        lectureService.applyLecture(dto, userOid, file);
        return ResponseEntity.ok(ApiResponse.success());
    }

    /**
     * 회원가입시 등록된 수료증 유무 확인 
     */
    @GetMapping("/user/lecture/certificate/check")
    public ResponseEntity<ApiResponse<Boolean>> existsCertificateByUserOid(@AuthenticationPrincipal BaseUser user) {
        Long userOid = user.getUserOid();
        boolean exists = userService.existsCertificateByUserOid(userOid);
        return ResponseEntity.ok(ApiResponse.success(exists));
    }

    /**
     * 수료증 업로드
     */
    @PostMapping("/user/lecture/certificate/upload")
    public ResponseEntity<ApiResponse<?>> uploadCertificate(@RequestParam("certificateFile") MultipartFile file,
                                                                 @AuthenticationPrincipal BaseUser user) throws IOException {
        if (file == null || file.isEmpty()) {
            return ResponseEntity
                    .badRequest()
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST, "파일이 존재하지 않습니다."));
        }

        EgovMap result = userService.saveUserCertificate(user.getUserOid(), file);

        return ResponseEntity.ok(ApiResponse.success());
    }

    /**
     * 수강신청 취소
     */
    @PostMapping("/user/lecture/my-lecture/cancel")
    public ResponseEntity<ApiResponse<Boolean>> cancelMyLecture(
            @AuthenticationPrincipal BaseUser user,
            @RequestBody CourseApplyRequestDto dto
    ) {
        Long userOid = user.getUserOid();
        String userId = user.getUserId();

        lectureService.cancelMyLecture(dto.getCrclmAplyOid(), userOid, userId);

        // true = 취소 성공
        return ResponseEntity.ok(ApiResponse.success(true));
    }

    /**
     * 출석 정보 조회
     */
    @GetMapping("/user/lecture/my-lecture/attendance")
    public ResponseEntity<ApiResponse<List<EgovMap>>> getMyAttendance(
            @RequestParam("crclmOid") Long crclmOid,
            @AuthenticationPrincipal BaseUser user
    ) {
        Long userOid = user.getUserOid();

        List<EgovMap> attendanceList = lectureService.getAttendanceList(crclmOid, userOid);
        return ResponseEntity.ok(ApiResponse.success(attendanceList));
    }
    
    /**
     * 수강 신청 여부 확인
     * */
    @PostMapping("/user/lecture/my-lecture/check")
    public ResponseEntity<ApiResponse<Void>> selectExistApplyUser(
            @RequestBody @Valid CourseApplyRequestDto dto,
            @AuthenticationPrincipal BaseUser user
    ) {
        Long userOid = user.getUserOid();

        lectureService.selectExistApplyUser(dto, userOid);
        return ResponseEntity.ok(ApiResponse.success());
    }
}
