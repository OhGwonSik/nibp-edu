package egovframework.admin.admin600.controller;


import java.io.IOException;
import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import org.apache.poi.ss.formula.functions.T;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.github.pagehelper.PageInfo;

import egovframework.admin.admin600.domain.Admin602DetailDTO;
import egovframework.admin.admin600.domain.Admin602SaveDTO;
import egovframework.admin.admin600.domain.Admin602VO;
import egovframework.admin.admin600.service.Admin602Service;
import egovframework.common.annotation.CheckMenuPermission;
import egovframework.common.annotation.LogParam;
import egovframework.common.component.EgovMapComponent;
import egovframework.common.dto.ApiResponse;
import egovframework.common.enums.PermissionType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/admin602/edu-datas")
@PreAuthorize("hasRole('ADMIN')")
public class Admin602Controller {
    private final Admin602Service admin602Service;
    private final EgovMapComponent egovMapComponent;

    @GetMapping("")
    @CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<ApiResponse<PageInfo<Admin602VO>>> selectNoticeList(
        @LogParam @RequestParam Map<String, Object> params) {
            EgovMap egovMap = egovMapComponent.convertToEgovMap(params);
            PageInfo<Admin602VO> eduDataList = admin602Service.selectEduDataList(egovMap);
            return new ResponseEntity<>(ApiResponse.success(eduDataList), HttpStatus.OK);
    }

    @GetMapping("/{eduDataOid}")
    @CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<ApiResponse<Admin602DetailDTO>> selectEduData(
        @LogParam @PathVariable("eduDataOid") Long eduDataOid) { 
        Admin602DetailDTO eduData = admin602Service.selectEduData(eduDataOid);
        return new ResponseEntity<>(ApiResponse.success(eduData), HttpStatus.OK);
    }

    @GetMapping("/categories")
    @CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<ApiResponse<List<String>>> selectEduDataCategoryList() {
        List<String> categoryList = admin602Service.selectEduDataCategoryList();
        return new ResponseEntity<>(ApiResponse.success(categoryList), HttpStatus.OK);
    }


    /**
     * 교육 자료 등록
     * - DTO와 첨부파일을 그대로 서비스로 넘겨 후처리하도록 합니다.
     */
    @PostMapping("/save")
    @CheckMenuPermission(permission = PermissionType.WRITE)
    public ResponseEntity<ApiResponse<T>> saveEduData(
        @LogParam @RequestPart("data") @Valid Admin602SaveDTO admin602SaveDTO,
        @RequestPart(value = "files", required = false) List<MultipartFile> files) throws IOException {

        EgovMap egovMap = new EgovMap();
        egovMap.put("admin602SaveDTO", admin602SaveDTO);
        egovMap.put("uploadFiles", files);

        admin602Service.insertEduData(egovMap);

        return new ResponseEntity<>(ApiResponse.success(), HttpStatus.OK);

    }

    /**
     * 교육 자료 수정
     * - 등록과 동일하게 DTO/파일을 서비스로 전달해 후처리합니다.
     */
    @PatchMapping("/update")
    @CheckMenuPermission(permission = PermissionType.WRITE)
    public ResponseEntity<ApiResponse<Integer>> updateEduData(
        @LogParam @RequestPart("data") @Valid Admin602SaveDTO admin602SaveDTO,
        @RequestPart(value = "files", required = false) List<MultipartFile> files) throws IOException { // DTO로 받을 시 @ModelAttribute 및 해당 객체에 bean validation 적용할 것.
        // 수정 역시 등록과 동일하게 DTO/파일을 그대로 전달
        EgovMap egovMap = new EgovMap();
        egovMap.put("admin602SaveDTO", admin602SaveDTO);
        egovMap.put("uploadFiles", files);

        log.info("egovMap =================== {}", egovMap);

        int result = admin602Service.updateEduData(egovMap);
        return new ResponseEntity<>(ApiResponse.success(result), HttpStatus.OK);
    }

    @PatchMapping("/inq-cnt/{eduDataOid}")
    @CheckMenuPermission(permission = PermissionType.READ)
    public ResponseEntity<ApiResponse<T>> updateEduDataInqCnt(
        @LogParam @PathVariable("eduDataOid") Long eduDataOid) {
        admin602Service.updateEduDataInqCnt(eduDataOid);
        return new ResponseEntity<>(ApiResponse.success(), HttpStatus.OK);

    }

    @DeleteMapping("/{eduDataOid}")
    @CheckMenuPermission(permission = PermissionType.DELETE)
    public ResponseEntity<ApiResponse<Integer>> deleteEduData(
        @LogParam @PathVariable("eduDataOid") Long eduDataOid) { // DTO로 받을 시 @ModelAttribute 및 해당 객체에 bean validation 적용할 것.

        int result = admin602Service.deleteEduData(eduDataOid);
        return new ResponseEntity<>(ApiResponse.success(result), HttpStatus.OK);

    }
}
